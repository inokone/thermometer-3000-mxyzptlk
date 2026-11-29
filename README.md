# Weather metrics service

A service that receives weather data from various sensors that report metrics such as temperature, humidity, wind speed and makes it ava

## Goals

This section lists the goals and non-goals of the project.

### Dictionary

Sensor - a device with a unique ID sending data through REST endpoints to the service.

Metric type - the type of the metric a sensor collects (e.g. humidity, rainfall, wind speed)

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

## Limitations

- No registration endpoint for new sensor devices, key details are stored on first occurence and validated on subseqent data sends.
- No auth and security measurements on the application.
  - Adding authentication and authorization on the read endpoints. Setting up security credential on device registration (e.g. symmetryc key for an HMAC).
  - Adding security measurements on data ingestion endpoints for sensors.
  - Using security vaults (e.g. AWS secrets manager) for retrieving database credentials - that already handles secret rotations.
- Measurement units
- Adding new metric type still needs code change.
- Bursty traffic handling
  - The exercise description mentioned "application can receive new metric values as the weather changes". That means bursty traffic can happen in an area of weather change.
  - Handling this is outside of the scope of this application. Splitting the application to add SQS based load leveling between data collection and data persistence would handle bursty traffic at the cost of latency for querying data.
- No specialize timestreaming database or Postgres plugin is used.

## Next steps

### Handling bursty traffic

### Security
