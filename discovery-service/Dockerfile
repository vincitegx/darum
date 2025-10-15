# eureka-server/Dockerfile
FROM eclipse-temurin:17.0.5_8-jdk-alpine AS builder

WORKDIR /workspace
ARG JAR_FILE=target/*.jar
COPY ${JAR_FILE} app.jar
RUN java -Djarmode=layertools -jar app.jar extract

FROM eclipse-temurin:17.0.5_8-jre-alpine

RUN addgroup -S app && adduser -S app -G app

WORKDIR /app
COPY --from=builder --chown=app:app /workspace/dependencies/ ./
COPY --from=builder --chown=app:app /workspace/spring-boot-loader/ ./
COPY --from=builder --chown=app:app /workspace/snapshot-dependencies/ ./
COPY --from=builder --chown=app:app /workspace/application/ ./

USER app

EXPOSE 8761

ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"
ENV SPRING_PROFILES_ACTIVE=docker
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
    CMD curl -f http://config-service:8761/actuator/health || exit 1
ENTRYPOINT exec java $JAVA_OPTS org.springframework.boot.loader.launch.JarLauncher