FROM eclipse-temurin:21-jdk AS build

WORKDIR /src

COPY gradlew settings.gradle build.gradle ./
COPY gradle gradle
COPY src/main src/main

RUN ./gradlew --no-daemon bootJar -x test

FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

RUN addgroup -S app && adduser -S app -G app
COPY --from=build /src/build/libs/weather-metrics-*.jar /app/app.jar
USER app

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
