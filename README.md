# Weather metrics service

A service that receives weather data from various sensors that report metrics such as temperature, humidity, wind speed and makes it ava

## Goals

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

## Next steps
