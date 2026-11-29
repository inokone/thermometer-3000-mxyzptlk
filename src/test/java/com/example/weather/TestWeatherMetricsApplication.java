package com.example.weather;

import org.springframework.boot.SpringApplication;

public class TestWeatherMetricsApplication {

	public static void main(String[] args) {
		SpringApplication.from(WeatherMetricsApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
