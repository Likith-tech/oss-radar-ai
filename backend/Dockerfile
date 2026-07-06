# syntax=docker/dockerfile:1

# ---- Stage 1: build the jar with Maven (Java 21) ----
FROM eclipse-temurin:21-jdk AS build
WORKDIR /build

# Copy wrapper + POM first so dependency resolution is cached across builds when only
# source files change.
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .
RUN chmod +x mvnw && ./mvnw -q dependency:go-offline

COPY src src
RUN ./mvnw -q clean package -DskipTests && \
    mv target/backend-*.jar target/app.jar

# ---- Stage 2: lightweight JRE runtime ----
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN addgroup -S osra && adduser -S osra -G osra
COPY --from=build /build/target/app.jar app.jar
RUN chown osra:osra app.jar
USER osra

ENV JAVA_TOOL_OPTIONS="-Xms256m -Xmx1024m"
EXPOSE 8080

HEALTHCHECK --interval=10s --timeout=5s --start-period=40s --retries=5 \
    CMD wget -q -O - http://localhost:8080/actuator/health | grep -q '"status":"UP"' || exit 1

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
