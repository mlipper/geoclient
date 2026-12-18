# syntax=docker/dockerfile:1

FROM gradle:jdk21 AS base

# Default for JARFILE assumes Docker context is the root project directory.
ARG JARFILE
ENV JARFILE="${JARFILE:-./geoclient-service/build/libs/geoclient.jar}"

ENV GEOSUPPORT_BASEDIR=/opt/geosupport

RUN set -ex \
  && apt-get update \
  && apt-get install --yes --no-install-recommends \
     gcc \
     g++ \
     libc6-dev \
  && rm -rf /var/lib/apt/lists/*

COPY --from=mlipper/geosupport-docker:latest-dist "/dist/geosupport.tgz" "${GEOSUPPORT_BASEDIR}/geosupport.tgz"

RUN set -eux \
  && tar xzvf "${GEOSUPPORT_BASEDIR}/geosupport.tgz" -C "${GEOSUPPORT_BASEDIR}" \
  && rm "${GEOSUPPORT_BASEDIR}/geosupport.tgz"

RUN set -eux \
  && SCRIPT=$(find ${GEOSUPPORT_BASEDIR}/version-*/bin/geosupport) \
  && [ -f "${SCRIPT}" ] || exit 1 \
  && /bin/bash -c set -eux \
  && "${SCRIPT}" install

WORKDIR /app
COPY . .

ENV GEOSUPPORT_HOME="${GEOSUPPORT_BASEDIR}/current"
ENV GEOFILES="${GEOSUPPORT_BASEDIR}/current/fls/"
ENV GS_BIN_PATH="${GEOSUPPORT_BASEDIR}/current/bin"
ENV GS_LIBRARY_PATH="${GEOSUPPORT_BASEDIR}/current/lib"
ENV GS_INCLUDE_PATH="${GEOSUPPORT_BASEDIR}/current/include"

### Build, test and coverage
# verifySamples logs a warning (it does not fail the build) if the committed documentation samples
# no longer match the structure of the service's responses. It starts the service, so it needs Geosupport.
FROM base AS builder

RUN set -ex \
  && gradle clean build testCodeCoverageReport integrationTestCodeCoverageReport :documentation:verifySamples --continue \
  && mkdir -p ./dist/ci/test-results ./dist/ci/coverage \
  # Differences found by verifySamples are reported by the CI workflow; the file is empty if there are none.
  && cp -v ./documentation/build/reports/samples/verifySamples.txt ./dist/ci/samples-warnings.txt \
  && [ -f "${JARFILE}" ] || exit 1 \
  && cp -v "${JARFILE}" /app/dist/geoclient.jar \
  # JUnit XML is copied directly from each module's build/test-results tree with
  # parent paths preserved, so same-named TEST-*.xml files do not overwrite one
  # another and separate JUnit aggregate report tasks are unnecessary.
  && find . -type f -path './*/build/test-results/*/TEST-*.xml' -exec cp --parents {} /app/dist/ci/test-results/ \; \
  && cp -R ./build/reports/jacoco/testCodeCoverageReport /app/dist/ci/coverage/test \
  && cp -R ./build/reports/jacoco/integrationTestCodeCoverageReport /app/dist/ci/coverage/integrationTest

### Documentation (user guide + aggregate Javadoc); build with: --target docs-dist
# The user guide is built from the sample responses committed to the repository. verifySamples
# regenerates them by starting the service (which requires Geosupport) and logs a warning if their
# structure differs from the committed samples. The site task assembles build/site and
# verifies that the expected pages exist.
FROM base AS docs

RUN set -ex \
  && gradle :documentation:verifySamples :documentation:site

# Exports only the site; use with: --output type=local,dest=<dir>
FROM scratch AS docs-dist

COPY --from=docs /app/documentation/build/site/ /

### Run
FROM eclipse-temurin:21-jre AS runner

RUN set -ex \
  && apt-get update \
  && apt-get install --yes --no-install-recommends jq \
  && rm -rf /var/lib/apt/lists/*

ENV GEOSUPPORT_BASEDIR=/opt/geosupport
ENV GEOSUPPORT_HOME="${GEOSUPPORT_BASEDIR}/current"
ENV GEOFILES="${GEOSUPPORT_BASEDIR}/current/fls/"

COPY --from=builder "${GEOSUPPORT_BASEDIR}" "${GEOSUPPORT_BASEDIR}"

RUN set -eux \
  && "${GEOSUPPORT_HOME}/bin/geosupport" install

WORKDIR /app

ENV CI_DIR=/app/ci
ENV JARFILE=/app/geoclient.jar

COPY --from=builder /app/dist/geoclient.jar ${JARFILE}
COPY --from=builder /app/dist/ci ${CI_DIR}

RUN set -ex \
  && [ -f ${JARFILE} ] || (echo "ERROR: ${JARFILE} does not exist."; exit 1) \
  && [ -d ${CI_DIR} ] || (echo "ERROR: ${CI_DIR} does not exist."; exit 1) \
  && [ -d ${CI_DIR}/coverage ] || (echo "ERROR: ${CI_DIR}/coverage does not exist."; exit 1) \
  && [ -d ${CI_DIR}/test-results ] || (echo "ERROR: ${CI_DIR}/test-results does not exist."; exit 1)

ENTRYPOINT ["java", "-Dgc.jni.version=geoclient-jni-2", "-Dspring.profiles.active=default", "-Xmx2048m", "-jar", "/app/geoclient.jar"]
EXPOSE 8080
