# syntax=docker/dockerfile:1

# ---------------------------------------------------------------------------
# Stage 1 — build the Spring Boot fat jar.
# Pinned to the same Maven (3.9.9) + JDK (21) the wrapper and CI use, so an
# image build is byte-for-byte equivalent to `./mvnw verify` locally.
# ---------------------------------------------------------------------------
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app

# Resolve dependencies first, in their own layer. As long as pom.xml is
# unchanged this layer is cached, so source-only edits skip the re-download.
COPY pom.xml ./
RUN mvn -B -q dependency:go-offline

# Now the sources. Tests run in CI (`mvn verify`), not in the image build —
# the image stays a pure artifact step and doesn't need a Docker-in-Docker
# daemon for Testcontainers.
COPY src ./src
RUN mvn -B -q clean package -DskipTests

# ---------------------------------------------------------------------------
# Stage 2 — minimal runtime. JRE-only Alpine, no build toolchain, non-root.
# ---------------------------------------------------------------------------
FROM eclipse-temurin:21-jre-alpine AS runtime
WORKDIR /app

# wget (busybox, already in Alpine) backs the container HEALTHCHECK below.
# Run as an unprivileged user — never as root inside the container.
RUN addgroup -S app && adduser -S app -G app
USER app

# The Spring Boot repackage plugin emits exactly one executable jar; the
# `*.jar.original` it also writes does not match this glob.
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

# Hits the app's own /health probe (which also checks DB connectivity).
HEALTHCHECK --interval=15s --timeout=5s --start-period=40s --retries=5 \
  CMD wget -qO- http://localhost:8080/health || exit 1

# Container-aware JVM defaults; override JAVA_OPTS at runtime if needed.
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75.0"
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
