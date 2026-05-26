FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
RUN mvn -q -DskipTests dependency:go-offline
COPY src ./src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/* \
    && addgroup --system pulsewatch \
    && adduser --system --ingroup pulsewatch pulsewatch
COPY --from=build /workspace/target/pulsewatch-api-0.1.0.jar app.jar
COPY docker-entrypoint.sh /app/docker-entrypoint.sh
USER root
RUN chmod +x /app/docker-entrypoint.sh && chown pulsewatch:pulsewatch /app/docker-entrypoint.sh
USER pulsewatch
EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=5s --start-period=45s --retries=5 CMD ["curl", "-fsS", "http://localhost:8080/api/actuator/health/readiness"]
ENTRYPOINT ["/app/docker-entrypoint.sh"]
