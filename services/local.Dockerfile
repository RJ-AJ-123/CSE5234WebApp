# Local (non-Lambda) image for one Spring Boot service, used by the root compose.yaml.
# Build context is services/; pick the service with --build-arg SERVICE=... MAIN_CLASS=...
FROM maven:3.9-eclipse-temurin-21 AS build
ARG SERVICE
WORKDIR /build
COPY ${SERVICE}/pom.xml .
RUN mvn -B -q --no-transfer-progress dependency:go-offline
COPY ${SERVICE}/src ./src
# Compile and collect the runtime classpath. The Lambda shade JAR leaves out Tomcat,
# so the local image runs the classes directly instead.
RUN mvn -B -q --no-transfer-progress -DskipTests compile dependency:copy-dependencies \
        -DincludeScope=runtime -DoutputDirectory=target/libs

FROM eclipse-temurin:21-jre
ARG MAIN_CLASS
ENV MAIN_CLASS=${MAIN_CLASS}
WORKDIR /app
COPY --from=build /build/target/classes ./classes
COPY --from=build /build/target/libs ./libs
CMD ["sh", "-c", "exec java -cp '/app/classes:/app/libs/*' \"$MAIN_CLASS\""]
