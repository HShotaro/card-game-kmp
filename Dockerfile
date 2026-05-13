# Stage 1: Build fat JAR
FROM gradle:9-jdk21 AS builder

WORKDIR /app

COPY gradle/ gradle/
COPY gradlew gradlew.bat ./
COPY gradle.properties settings.docker.gradle.kts build.gradle.kts ./
COPY server/ server/
COPY shared/ shared/

# settings.gradle.kts をサーバー専用の設定で上書き（composeApp/webApp を除外）
RUN cp settings.docker.gradle.kts settings.gradle.kts && \
    ./gradlew :server:buildFatJar --no-daemon

# Stage 2: Runtime
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

COPY --from=builder /app/server/build/libs/*-all.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
