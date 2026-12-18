TODO item 8 asks for one thing: produce the GitHub Pages site (user guide plus aggregate Javadoc) from a single place using the new 5.x "model5" Asciidoctor plugin, instead of spreading the logic across the root build, `buildSrc` and the `documentation` project. Aggregate Javadoc will come from the `io.freefair.aggregate-javadoc` plugin rather than custom code. The plan has been implemented on the `adoc` branch; see "Implementation notes" at the end for where the result differs from the original sketch.

Sources used: the [Asciidoctor 5.x model docs](https://docs.asciidoctor.org/gradle-plugin/latest/model5/introduction/), the [upgrade guide](https://docs.asciidoctor.org/gradle-plugin/latest/upgrading/) and the [FreeFair reference](https://docs.freefair.io/gradle-plugins/current/reference/).

## Success criteria

The migration goes straight from the 4.x plugin to the 5.2.x model; there is no intermediate step on the deprecated "classic" plugin.

Look and feel is **not** a goal. Different styling, fonts, highlighting or page chrome in the generated site is acceptable. The migration is done when:
1. **All content is still present.** Every page, section, include, image and sample that is in the current site is in the new one, and the aggregate Javadoc is published under `api/`.
2. **Everything renders without error.** The Asciidoctor run completes with no errors or warnings about missing includes, missing attributes or unresolved references, and no broken links to images, samples or `api/index.html`.

This means the comparison against the old output is a content check (same set of files, same headings and text, nothing missing), not a byte-for-byte `diff -r`. The plugin version change alone will produce noisy differences in generated HTML that don't matter.

## Why it's complicated now

The documentation logic is spread over five places:

| Where | What it does |
|---|---|
| Root [build.gradle](../build.gradle) | Applies `geoclientbuild.aggregate-javadoc`, defines Javadoc header values in `ext` (also read by `geoclient.java-conventions`), defines `docsPrereqs` (runs `build` on every subproject, including tests), and makes every task in every subproject `mustRunAfter clean`. |
| [AggregateJavadocPlugin.java](../buildSrc/src/main/java/geoclientbuild/docs/AggregateJavadocPlugin.java) | Walks through every subproject and uses `afterEvaluate`/`projectsEvaluated`, which doesn't work with configuration cache or project isolation. |
| [DocumentationPlugin.java](../buildSrc/src/main/java/geoclientbuild/docs/DocumentationPlugin.java) | `generateSamples` depends on `startServer` and is finalized by `stopServer`. The `syncGeneratedSource` path is dead code because `syncSamples = false`. |
| [documentation/build.gradle](../documentation/build.gradle) | Two staging `Sync` tasks, `asciidoctor dependsOn build + docsPrereqs`, a `finalizedBy` check, and workarounds for upstream issues #564, #597 and #599. |
| [ci/Dockerfile](../ci/Dockerfile) and [docs.yml](../.github/workflows/docs.yml) | Hard-code `build/docs/asciidoc` and repeat the `index.html` checks. |

A few smaller problems:
- `documentation` applies `geoclient.library-conventions`, so it gets java-library, Maven publishing and Checkstyle for no reason. It also means a `javadoc` task exists in that project, which matters for idea 3.
- `startServer` depends on `:geoclient-service:dockerJar`, but the jar it actually runs comes from the `apiServer` configuration, which is `bootJar`.
- The catalog entries `asciidoctor-jvm-convert` and `asciidoctor-jvm-pdf` aren't referenced by any build script.

## Ideas

**1. `documentation` becomes the only owner of the site.**
Remove all documentation logic from the root build (`aggregate-javadoc`, `docsPrereqs`, the aggregate Javadoc options). The project should apply `base`, the Asciidoctor and FreeFair plugins, and a small `geoclient.documentation-conventions` script plugin if you want one.

The Javadoc header snippet (`javadocStringOptPosition`/`javadocStringOptContent`) is currently defined in root `ext` and also read by [geoclient.java-conventions.gradle](../buildSrc/src/main/groovy/geoclient.java-conventions.gradle) for the per-project Javadoc. It cannot simply be deleted with the rest. Move it into `geoclient.java-conventions` (or a shared file) so the per-project and aggregate Javadoc keep using one definition.

**2. Switch to the 5.x model (`org.asciidoctor.jvm`).**
This removes the separate task configuration, the staging tasks and the three upstream workarounds, and it supports configuration cache. The DSL below matches the 5.x docs; the sketch has not been run.

```groovy
plugins {
    id 'base'
    alias(libs.plugins.asciidoctorJvm)   // org.asciidoctor.jvm 5.2.0
    alias(libs.plugins.freefairAggregateJavadoc)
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
                externalSource {                       // replaces prepareAsciidocAssets
                    builtBy 'javadoc'
                    from tasks.named('javadoc').map { it.outputs.files }
                    into 'api'
                }
                resources {                            // patterns relative to the source dir
                    include 'images/**', 'api/**'
                }
                docInfo { docInfoDir = 'src/docs/asciidoc' }
                attributes {
                    addAll idprefix: '', idseparator: '-', imagesdir: './images',
                           toc: 'left', toclevels: 2, sectanchors: true, sectlinks: true,
                           sectnums: '', 'source-highlighter': 'rouge', 'rouge-style': 'monokai'
                }
                missingIncludesAreFatal()              // a missing sample include fails the build
            }
            output 'asciidoctorj', 'html'
        }
    }
}
```

Things to verify during the migration (each of these differs from the first draft of this document):
- **Resource paths.** The images live in `src/docs/asciidoc/images`, not in `documentation/images`. There is no `js/` directory in the source tree, so the old `'js/**'` include was dead and has been dropped. Contrary to the plugin docs' `from 'images'` example, `resources { }` is a `PatternFilterable`: it only selects which files from the source directory (including external sources, which are copied into it) are copied to the output. Aggregate Javadoc is therefore an `externalSource` into `api`, selected by `include 'api/**'`.
- **Docinfo (low priority).** `docinfo.html` contains only CSS (a font family and the `.geo`, `.support` and `.client` classes), so losing it affects appearance, not content. The `docInfo` block in the sketch may or may not replace the old `docinfo: 'shared'` attribute; the docs don't say. Try it, and if the styles aren't applied, either keep the `docinfo` attribute or drop the file, since look and feel isn't a goal. Check whether any `.adoc` file uses those role names, since an unstyled role is harmless but an unresolved reference is not.
- **Base directory and includes.** The old build calls `baseDirFollowsSourceDir()`. The upgrade guide only says `baseDirFollowSourceFiles` no longer exists; it does not say what the new default is. Confirm that includes in `parts/` and `legacy/` still resolve. Also note that when a publication has external sources, 5.x converts from an intermediate working directory that the sources are copied into, so confirm that the `include::samples/...` paths in [endpoints.adoc](../documentation/src/docs/asciidoc/parts/endpoints.adoc) still resolve.
- **Attributes.** The plugin sets these defaults: `gradle-project-name`, `gradle-project-group`, `gradle-project-version`, `gradle-projectdir`, `gradle-rootdir`, `includedir` and `gradle-relative-srcdir` (which now means "path from the document back to the source directory"). The existing custom attributes `gradle-docs` and `gradle-test-logging` in [attributes.adoc](../documentation/src/docs/asciidoc/attributes.adoc) do not collide with these, so renaming them is optional. Unlike the classic plugin, 5.x does not set `revnumber` from the project version; add it in the `attributes` block if the docs use it.
- **Task names.** The publication tasks are not named `asciidoctor`. Add a stable alias task (see idea 6) and update everything that refers to `:documentation:asciidoctor`: `defaultTasks` in `documentation/build.gradle`, the Dockerfile, `docs.yml` and the documentation notes in `copilot-instructions.md`.

**3. Replace `AggregateJavadocPlugin` with `io.freefair.aggregate-javadoc`.**
Current versions of the plugin (8.0 and later, 9.8.3 at the time of writing, which targets Gradle 9.8.2 and works with the 9.9.4 wrapper) work differently from the old `aggregateJavadoc` task that the legacy plugin provided:
- It adds the `javadoc` task to the project where it is applied, plus a `javadoc` dependency configuration. Projects whose sources should be included are added to that configuration.
- It can be applied to the root project or to a separate subproject. Apply it to `documentation`, so the root build is free of documentation logic.

```groovy
dependencies {
    javadoc project(':geoclient-core')
    javadoc project(':geoclient-jni')
    javadoc project(':geoclient-parser')
    javadoc project(':geoclient-service')
    javadoc project(':geoclient-xml')
    // other modules whose Javadoc belongs in the user guide
}
```

List the projects explicitly rather than using the plugin's "add every `java` subproject" snippet. That snippet reaches into other projects from `documentation`, which is the same cross-project configuration problem the custom plugin has, and it would have to exclude `documentation` and `geoclient-cli` (or whatever shouldn't be published) anyway.

Move the options currently set by the custom plugin and the root build onto `tasks.named('javadoc')` in `documentation` (or into a convention shared with `geoclient.java-conventions` so both can't drift): `encoding = 'UTF-8'`, `memberLevel = PROTECTED`, `author`, `version`, `quiet`, `Xdoclint:none` and the "New to Geoclient?" header snippet. Keep `failOnError = true`.

Things to verify:
- That applying the plugin to `documentation` works once `documentation` no longer applies `geoclient.library-conventions`. If `documentation` still applies `java-library`, the plugin's `javadoc` task will clash with that project's own `javadoc` task.
- That the `javadoc` configuration picks up the dependencies of each module for the classpath, including `geoclient-jni`, without forcing the full `build` (tests) of each module. I haven't confirmed how the plugin resolves each project's classpath, so check which tasks actually run with `--dry-run`.
- That `-Werror` and doclint settings from `geoclient.java-conventions` don't make the aggregate Javadoc stricter than it is today.

Deleted by this change: `AggregateJavadocPlugin`, `AggregateJavadocExtension`, `cleanAggregateJavadoc`, the root `aggregateJavadocOptions` block and the `aggregateJavadocOutputDir` property. Add the FreeFair plugin to `gradle/libs.versions.toml`.

**4. Declare real inputs instead of "build everything first".**
Drop `dependsOn build` and `docsPrereqs`. With ideas 2 and 3, the site depends only on the boot jar, the Javadoc inputs and the generated samples. Right now docs builds run every test suite, so this is the biggest speed improvement.

Leave the root `mustRunAfter clean` hook alone. It applies to every task in every subproject, not just documentation, so it isn't part of this work. Revisit it separately.

**5. Simplify sample generation (the part that really needs custom code).**
- Keep `GenerateSamples` and the API server code. Turn the server into a Gradle `BuildService` that starts on first use and stops when the build finishes, instead of using `dependsOn startServer` / `finalizedBy stopServer`.
- Mark `GenerateSamples` as cacheable only if all of its real inputs are declared: `requests.json`, the boot jar, and something that identifies the Geosupport version/data in use. Without the last one, cached samples would silently go stale when Geosupport data changes. If that can't be declared reliably, leave the task uncacheable.
- Delete `SyncGeneratedSource` and `syncSamples`.
- Remove the `startServer` → `:geoclient-service:dockerJar` dependency, since the jar used comes from the `apiServer` configuration (`bootJar`). Do **not** remove the `dockerJar` task itself: [ci/Dockerfile](../ci/Dockerfile) and the CI workflows use `build/libs/geoclient.jar`.

You also need to decide whether CI should generate samples or whether they should be committed. Committing them, with a separate `refreshSamples` task, would let docs build without Geosupport, at the risk of samples going stale.

**6. One task produces the site, one task verifies it.**
- Add `:documentation:site`, a `Sync` from the publication output into `build/site`, and use it as the stable name for CI.
- Add `verifySite`, attached to `check`, that requires `index.html` and `api/index.html` to exist. Optionally extend it to fail if any expected page or sample is missing, so the "all content is present" criterion is checked on every build.
- The Dockerfile and `docs.yml` then just run `gradle :documentation:site` and copy `build/site`. The duplicate shell checks can go.

## Suggested migration order
0. Build the site with the current setup and save a copy of `documentation/build/docs/asciidoc` as the baseline. Record the list of generated files (and, if useful, page titles and headings) so content can be compared later.
1. Move straight to the 5.2.x model (idea 2). Work in small commits so that a content regression can be traced to one change (for example with `git bisect`):
   1. Catalog entries, plugin id and an empty publication that converts `index.adoc` and `changes.adoc`.
   2. Sources and `missingIncludesAreFatal()`; fix any includes that no longer resolve.
   3. Resources (images, and `api/` once Javadoc is wired in).
   4. Attributes, then docinfo last, since docinfo is only cosmetic.
   5. External source for the generated samples.
   
   After each commit, check the output against the success criteria: nothing missing from the baseline file list, no errors or warnings in the run, no broken links. Don't chase HTML differences that are only styling.
2. Replace the aggregate Javadoc with the FreeFair plugin (idea 3) and remove `docsPrereqs` (idea 4). Check that `api/index.html` exists and that its content covers the same modules as before.
3. Rework sample generation (idea 5). Check that the same set of sample files is generated.
4. Add the site and verification tasks and update CI (idea 6). Then delete the obsolete `buildSrc` classes and update the documentation notes in `copilot-instructions.md`.

## Implementation notes

Done in this order on the `adoc` branch, one commit per step. At every step the generated site had the same 302 files, the same headings and the same text as the baseline (only a timestamp differs), and the build reported no errors or warnings.

1. **Plugin and publication.** Catalog moved to 5.2.0 and `org.asciidoctor.jvm`. The publication task is `asciidoctorHtml` (aggregate: `asciidoctorAll`), with output in `build/docs/asciidoc/html`. The unused `asciidoctor-jvm-*` catalog libraries were removed.
2. **Sources, resources, attributes, docinfo.** As in the sketch above, except for the `resources` change described under "Things to verify". The `docInfo { docInfoDir }` block works together with the existing `docinfo: 'shared'` attribute; both are needed for `docinfo.html` to be applied. Output from a re-run was found to keep stale files from an earlier configuration, so compare against a clean build.
3. **Aggregate Javadoc.**
   - `io.freefair.aggregate-javadoc` 9.8.3 is applied to `documentation`, with `javadoc project(...)` for the eight Java modules.
   - Options moved to the new `geoclient.javadoc-conventions` plugin (applied by `geoclient.java-conventions` and `documentation`). Per-project Javadoc keeps `use = true` in `geoclient.java-conventions`; setting it for the aggregate would add about 225 `class-use` pages that the old output did not have.
   - Compile-only annotations needed by JUnit types in `geoclient-test` (`apiguardian-api`) are added to `javadocClasspath`, not `javadoc`; the `javadoc` configuration only accepts project dependencies. Without it, Javadoc printed 17 `unknown enum constant` warnings.
   - `geoclientbuild.apiserver` applied the `java` plugin through `geoclientbuild.base`, which made the FreeFair plugin warn that it should not be used on a Java project. `BaseGeoclientPlugin` now applies `base`; nothing in `documentation` needs `java` or `geoclient.library-conventions` any more.
   - `docsPrereqs`, `AggregateJavadocPlugin`, `AggregateJavadocExtension` and the root `ext`/`aggregateJavadocOptions` blocks are gone.
4. **Sample generation.**
   - `ApiServerService` (a shared build service) starts the server when `generateSamples` first needs it and stops it when the build ends. Readiness is "the `version` endpoint answers 200" (up to 120 seconds) instead of a fixed 12 second sleep. It refuses to start if something already answers on that port, because otherwise a stale server would satisfy the readiness check.
   - `GenerateSamples` declares `requests.json` and the boot jar as inputs and is `@CacheableTask`. Geosupport data is deliberately not an input: only the structure and field names of the responses matter, and those come from the service code and `geoclient.xml`, which are in the boot jar. Example values in a cached result may therefore differ from what the current Geosupport data would return.
   - `--refresh` (`./gradlew :documentation:generateSamples --refresh`) forces new samples even when the inputs are unchanged or a result is in the build cache, and the result of that run is not cached. Gradle's own `--rerun` also forces execution, but `--refresh` is specific to this task and is documented in its Javadoc. To rebuild the site with fresh samples: `./gradlew :documentation:generateSamples --refresh :documentation:site`.
   - Verified: first run executes and stores the result; after `clean` it is restored `FROM-CACHE` without starting the server; a repeat run is `UP-TO-DATE`; `--refresh` executes in both cases.
   - Because the jar comes from a configuration, `generateSamples` and `startServer` depend on that configuration explicitly instead of on `:geoclient-service:dockerJar` (the task itself stays for CI). `generateSamples` also `mustRunAfter` `javadoc`, to keep the server from starting while the CPU is busy.
   - `startServer`/`stopServer` remain for manual use. Running them together in one invocation fails (`stopServer` is not ordered after `startServer`); this was already the case before the change.
   - `SyncGeneratedSource`, `syncSamples` and the related extension properties were removed.
5. **Site and CI.**
   - `:documentation:site` is a `Sync` of the `asciidoctorHtml` output into `build/site`, and is finalized by `verifySite`, which fails if `index.html`, `changes.html`, `api/index.html` or `images/function-api.png` is missing. `verifySite` is deliberately not attached to `check`: `./gradlew build` in CI would then start the API server and build the whole site as part of the main build stage.
   - `ci/Dockerfile` runs `gradle :documentation:site` and exports `build/site`; the duplicate `index.html` checks were removed from `docs.yml`. The Docker build itself has not been run.

## Committed samples (decision made after the first implementation)

Only the structure and field names of the sample responses matter, not their values, so the samples are now committed instead of being generated by every docs build.

- The 15 `.jsonc` files are in `documentation/src/docs/asciidoc/samples`, so `include::../samples/...` in `parts/endpoints.adoc` resolves as an ordinary source file. The samples `externalSource` was removed from the publication; `:documentation:site` no longer needs Geosupport, the boot jar or the API server. Verified with a clean `:documentation:site`: no server started and the output matches the baseline (302 files, same headings and text).
- `generateSamples` is unchanged (cacheable, `--refresh`) and now writes to `build/generated/samples` as an intermediate step.
- `refreshSamples` (a `Sync`) replaces the committed samples with the freshly generated ones. Run it with Geosupport available, review the diff and commit: `./gradlew :documentation:refreshSamples`.
- `verifySamples` regenerates the samples and compares them with the committed ones by field path only (`SampleStructure`; array elements are merged so the number of rows doesn't matter). It logs a prominent warning listing missing and new fields and telling you to run `refreshSamples`; differences are not errors, so the build does not fail. It is covered by unit tests (`SampleStructureTest`) and was checked by hand with a modified sample.
- `verifySamples` is not attached to `check`, for the same reason as `verifySite`: it starts the service. Instead it runs in the Docker `builder` stage of `ci/Dockerfile` (`gradle clean build ... :documentation:verifySamples --continue`), which is what `_ci-reusable.yml` builds for pull requests (`pr-checks.yml`) and for `ci.yml`, so drift is warned about in the build log. The differences are also written to `documentation/build/reports/samples/verifySamples.txt`, which the Docker `builder` stage copies to `/app/ci/samples-warnings.txt`; the `Report documentation sample differences` step in `_ci-reusable.yml` turns it into a warning annotation and step summary. The `docs` stage (`docs.yml`) does not surface it. The `docs` stage used by `docs.yml` on pushes to `main` runs it again before `site` as a safeguard.
- The earlier cacheability and `--refresh` work still applies to `generateSamples`; the `--refresh` option is mostly useful for `verifySamples` and `refreshSamples` runs that must not reuse a cached result: `./gradlew :documentation:generateSamples --refresh :documentation:refreshSamples`.

## Still open
- Docker is not available in the development container, so the image build and the GitHub workflows have not been run. The Gradle commands of the `builder` stage (`clean build testCodeCoverageReport integrationTestCodeCoverageReport :documentation:verifySamples --continue`) and of the `docs` stage (`:documentation:verifySamples :documentation:site`) were run locally and pass. The first run of the real image build is the remaining check.
- Locally, `generateSamples` can be restored from the build cache, so `verifySamples` may compare against a cached result. This is correct because the cache key includes the service jar and `requests.json`, and CI starts with an empty cache.
- Configuration cache is now used for the documentation tasks; the older `notCompatibleWithConfigurationCache` workaround was removed together with the classic task configuration.
- TODO: update `documentation/src/docs/asciidoc/parts/development.adoc` with a section explaining the behavior and usage of the `documentation` project's Gradle tasks (`site`, `generateSamples`, `refreshSamples`, `verifySamples`, `--refresh`, and when Geosupport is required).
