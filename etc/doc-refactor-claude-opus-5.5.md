TODO item 8 asks for one thing: produce the GitHub Pages site (user guide plus aggregate Javadoc) from a single place using the new 5.x "model5" Asciidoctor plugin, instead of spreading the logic across the root build, `buildSrc` and the `documentation` project. I haven't changed anything yet; below is what I found and how I'd approach it.

## Why it's complicated now

The documentation logic is spread over five places:

| Where | What it does |
|---|---|
| Root [build.gradle](../build.gradle) | Applies `geoclientbuild.aggregate-javadoc`, defines Javadoc header values in `ext`, defines `docsPrereqs` (runs `build` on every subproject, including tests), and makes every task in every subproject `mustRunAfter clean`. |
| [AggregateJavadocPlugin.java](../buildSrc/src/main/java/geoclientbuild/docs/AggregateJavadocPlugin.java) | Walks through every subproject and uses `afterEvaluate`/`projectsEvaluated`, which doesn't work with configuration cache or project isolation. |
| [DocumentationPlugin.java](../buildSrc/src/main/java/geoclientbuild/docs/DocumentationPlugin.java) | `generateSamples` depends on `startServer` and is finalized by `stopServer`. The `syncGeneratedSource` path is dead code because `syncSamples = false`. |
| [documentation/build.gradle](../documentation/build.gradle) | Two staging `Sync` tasks, `asciidoctor dependsOn build + docsPrereqs`, a `finalizedBy` check, and workarounds for upstream issues #564, #597 and #599. |
| [ci/Dockerfile](../ci/Dockerfile) and [docs.yml](../.github/workflows/docs.yml) | Hard-code `build/docs/asciidoc` and repeat the `index.html` checks. |

A few smaller problems:
- `documentation` applies `geoclient.library-conventions`, so it gets java-library, Maven publishing and Checkstyle for no reason.
- `startServer` depends on `:geoclient-service:dockerJar`, but the jar it actually runs comes from the `apiServer` configuration, which is `bootJar`.
- The catalog entries `asciidoctor-jvm-convert` and `asciidoctor-jvm-pdf` aren't used by any build script.

## Ideas

**1. `documentation` becomes the only owner of the site.**
Remove all documentation logic from the root build (`aggregate-javadoc`, `docsPrereqs`, the Javadoc `ext` values). The project should apply only `base`, plus a small `geoclient.documentation-conventions` script plugin if you want one.

**2. Switch to the 5.x model (`org.asciidoctor.jvm`).**
This removes the separate task configuration, the staging tasks and all three workarounds, and it supports configuration cache. A rough sketch (I haven't run it):

```groovy
plugins {
    id 'base'
    alias(libs.plugins.asciidoctorJvm)   // org.asciidoctor.jvm 5.2.0
    id 'geoclientbuild.apiserver'
}

asciidoc {
    publications {
        main {
            sourceSet {
                sourceDir = 'src/docs/asciidoc'
                sources { include 'index.adoc', 'changes.adoc' }
                externalSource {                       // replaces prepareAsciidocSource
                    builtBy 'generateSamples'
                    from tasks.named('generateSamples').map { it.outputs.files }
                    into 'samples'
                }
                resources {                            // replaces prepareAsciidocAssets
                    from('images') { into 'images' }
                    from('js') { into 'js' }
                    from(tasks.named('aggregateJavadoc')) { into 'api' }
                }
                docInfo { docInfoDir = 'src/docs/asciidoc' }
                attributes { addAll idprefix: '', idseparator: '-', toc: 'left', toclevels: 2,
                                   sectanchors: true, sectlinks: true, sectnums: '',
                                   'source-highlighter': 'rouge', 'rouge-style': 'monokai' }
                missingIncludesAreFatal()              // a missing sample include fails the build
            }
            output 'asciidoctorj', 'html'
        }
    }
}
```

Things to check during the migration:
- The base directory now defaults to the source directory, so `baseDirFollowsSourceDir()` can go.
- `gradle-relative-srcdir` has a different meaning in 5.x.
- The plugin now uses the `gradle-*` attribute prefix. Your custom `{gradle-docs}` and `{gradle-test-logging}` attributes could collide with it, so consider renaming them.
- The generated task names differ from `asciidoctor`. I'd add a stable alias task so CI doesn't depend on them.

**3. Replace `AggregateJavadocPlugin` with variant-aware sharing.**
- In `geoclient.java-conventions`, add an outgoing consumable configuration, for example `javadocSourceElements` with `DocsType = source-folders`, that exposes `sourceSets.main.allJava.srcDirs`.
- In `documentation`, add resolvable `javadocSources` and `javadocClasspath` configurations that list the libraries explicitly, and register one plain `Javadoc` task `aggregateJavadoc` that uses them.

This removes the loop over all subprojects, the lifecycle hooks and `cleanAggregateJavadoc`, and keeps the build compatible with configuration cache and project isolation. Put the shared Javadoc options (header snippet, member level and so on) in one convention so the per-project and aggregate Javadoc can't drift apart.

If you'd rather not maintain the plugin code, the `io.freefair.aggregate-javadoc` plugin does the same job.

**4. Declare real inputs instead of "build everything first".**
Drop `dependsOn build` and `docsPrereqs`. With ideas 2 and 3, the site depends only on the boot jar, the Javadoc sources and classpath, and the generated samples. Right now docs builds run every test suite, so this is the biggest speed improvement. After that, check whether the root `mustRunAfter clean` hack is still needed for anything else.

**5. Simplify sample generation (the part that really needs custom code).**
- Keep `GenerateSamples` and the API server code. Turn the server into a Gradle `BuildService` that starts on first use and stops when the build finishes, instead of using `dependsOn startServer` / `finalizedBy stopServer`.
- Mark `GenerateSamples` as cacheable, with inputs `requests.json` and the boot jar. Samples would then only be regenerated when the service changes.
- Delete `SyncGeneratedSource`, `syncSamples` and the `dockerJar` dependency.

You also need to decide whether CI should generate samples or whether they should be committed. Committing them, with a separate `refreshSamples` task, would let docs build without Geosupport, at the risk of samples going stale.

**6. One task produces the site, one task verifies it.**
- Add `:documentation:site`, a `Sync` from the publication output into `build/site`.
- Add `verifySite`, attached to `check`, that requires `index.html` and `api/index.html` to exist.
- The Dockerfile and `docs.yml` then just run `gradle :documentation:site` and copy `build/site`. The duplicate shell checks can go.

## Suggested migration order
1. Upgrade the catalog to 5.2.0 using the `org.asciidoctor.jvm.convert.classic` id to confirm nothing breaks, then save a copy of the generated site.
2. Move to the 5.x model (idea 2) and compare the new output with the saved copy using `diff -r`.
3. Replace the aggregate Javadoc (idea 3) and remove `docsPrereqs` (idea 4).
4. Rework sample generation (idea 5).
5. Add the site and verification tasks and update CI (idea 6). Then delete the obsolete `buildSrc` classes and update the `documentation` notes in `copilot-instructions.md`.

If you tell me whether you prefer the hand-written Javadoc sharing or freefair, and whether samples should be generated or committed, I can start with steps 1 and 2.
