# Weather metrics service

A service that receives weather data from various sensors that report metrics such as temperature, humidity, wind speed and makes it ava

## Goals

Build a cloud-ready Java REST backend that ingests weather sensor telemetry, stores it in a relational database, and exposes a self-describing API for querying metrics and statistics.

### Dictionary

Sensor - a device with a unique ID sending data through REST endpoints to the service.

Metric type - the type of the data a sensor collects (e.g. humidity, rainfall, wind speed)

Reading - a single collected data point from a Sensor

## Key decisions made during development

Listing here the key decisions that drove the design of the application.

### Time limit

The exercise is time limited on purpose, keeping the goal in mind being a working application with documenting the list of limitations and extension points.

### Main extensibility of the architecture

The main extensibility should be adding new sensors with the least effort.
The second point is adding new metric type.

### Bad data is dropped on validation

Although bad data should be useful for troubleshooting sensor devices and as a monitoring tool, it could ruin aggregations (sum, avg, etc.) and data retrieval.
The exercise time limit does not allow a fully fledged medallion data architecture - separating the collected data from the cleaned and pre-aggregated data - so I focused on data correctness, dropping bad data on ingestion.

### UTC time

All data is collected with timezones and stored in UTC time, as standardization.

### Package hierarchy

For a project this size - working on a single domain - I package by layer.
I prefer package by feature usually, as it makes easier to split services or just see the dependencies between various features and decide not to.

## How-to

### Local run

```bash
docker compose up -d
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/weather_metrics
export SPRING_DATASOURCE_USERNAME=weather_metrics
export SPRING_DATASOURCE_PASSWORD=weather_metrics
./gradlew bootRun
```

### Local test

```bash
./gradlew test
```

### Docker build and run

```bash
docker build -t weather-metrics .
docker run --rm -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/weather_metrics \
  -e SPRING_DATASOURCE_USERNAME=weather_metrics \
  -e SPRING_DATASOURCE_PASSWORD=weather_metrics \
  weather-metrics
```

### API examples

Ingesting readings:

- supports ingesting up to 1000 readings per call
- metric types can be mixed in a single call
- for the same metric type for the same timestamp a single value is allowed
- allowed metric types: `TEMPERATURE`, `HUMIDITY`, `RAINFALL`, `WIND_SPEED`

Example (ingesting a single temperature reading):

```bash
curl -X POST http://localhost:8080/api/v1/readings \
  -H 'Content-Type: application/json' \
  -d '{
    "sensorId": "thermometer-3000",
    "readings": [
      {"recordedAt": "2026-11-24T00:00:00Z", "metric": "TEMPERATURE", "value": 21.5}
    ]
  }'
```

Querying:

- multiple sensors can be queried at a time (up to 100)
- multiple metrics can be queried at a time using multiple statistics
- available metrics: `AVG`, `MIN`, `MAX`, `SUM`
- time range must be between 24 hours and 31 days

Example (the average temperature for a sensor over a week):

```bash
curl -X POST http://localhost:8080/api/v1/queries \
  -H 'Content-Type: application/json' \
  -d '{
    "sensors": ["thermometer-3000"],
    "metrics": [{"metric": "TEMPERATURE", "statistic": "AVG"}],
    "from": "2026-11-23T00:00:00Z",
    "to": "2026-11-30T00:00:00Z"
  }'
```

## Limitations

- No registration endpoint for new sensor devices, key details are stored on first occurence and validated on subseqent data sends.
- No auth and security measurements on the application.
  - Adding authentication and authorization on the read endpoints. Setting up security credential on device registration (e.g. symmetryc key for an HMAC).
  - Adding security measurements on data ingestion endpoints for sensors.
  - Using security vaults (e.g. AWS secrets manager) for retrieving database credentials - that already handles secret rotations.
- No measurement units
- Adding new metric type still needs code change.
- Bursty traffic handling
  - The exercise description mentioned "application can receive new metric values as the weather changes". That means bursty traffic can happen in an area of weather change.
  - Handling this is outside of the scope of this application. Splitting the application to add SQS based load leveling between data collection and data persistence would handle bursty traffic at the cost of latency for the queried data.
- No specialized timestreaming database or Postgres plugin is used.
- CI builds the artifact, runs unit tests and static code analyzer. It should also do versioning, build docker image and deploy to Artifactory or ECR, time restrictions did not afford this.
- OpenAPI spec (swagger is already included, just not used) + Postman collection - both would be great exercise for an AI coding agent.
- I usually add the top 2 levels of C4 digrams as mermaid in the README - also great exercise for an AI coding agent.

## Notes

Ramblings from someone who did not use Java since '19

1. Installing Java and setting up a gradle project on Mac became so easy. A couple of lines and you get a project with spring, JDBC, Flyway and health check. Real QoL improvement.

```bash
brew install --cask temurin@21
brew install spring-io/tap/spring-boot
brew install --cask docker

curl -G https://start.spring.io/starter.tgz \
  -d type=gradle-project \
  -d language=java \
  -d javaVersion=21 \
  -d groupId=com.example.weather \
  -d artifactId=weather-metrics \
  -d name=WeatherMetrics \
  -d packageName=com.example.weather \
  -d dependencies=web,validation,data-jdbc,flyway,postgresql,actuator,testcontainers \
  | tar -xzf -
```

Then you realize data-jdbc adds JPA and not just JDBC. Still it is great.

2. Interfaces gone for good? Last time I worked with Java we went test first. Since we needed mocking we had to create interfaces for everything. An small interfaces if you did not want pain for mocking. Now it seems the best practice is to rely on CGLIB to generate interim intefaces and classes and let Spring beans solve this. Just have to remember not using final on methods and classes.

3. Modules. Forgot that each class, enum needs its separate module. Python made this much easier.

4. record. This is a great data type. I remember the hell of writing hashcode, equals, getters and setters just to have a class for immutable data.

5. The new types for time seem much more explicit and usable. Instant and OffsetDateTime makes handling timezones a charm.

6. Checked exceptions became a burden? Now we should only keep them, where recovery is part of normal control flow. That sounds good on one hand (less clutter), on the other hand it breaks quite some visiblity giving chance to "forgot to handle the exception, now it shows internal on the UI".

7. Test pyramid also does not hold, and honestly honeycomb makes sense - services tend to spin up faster now, and with a limited spring contexts it can work. Limited underlined a couple of times.

8. ServiceConnection, ConnectionDetails, Testcontainers - spinning up docker from JVM.

9. Adding async by just spring.threads.virtual.enabled=true? Well done!
