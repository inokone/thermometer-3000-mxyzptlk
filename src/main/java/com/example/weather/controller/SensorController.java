package com.example.weather.controller;

import java.util.List;

import com.example.weather.dto.SensorSummary;
import com.example.weather.repository.SensorRepository;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/sensors")
public class SensorController {

	private final SensorRepository sensors;

	public SensorController(SensorRepository sensors) {
		this.sensors = sensors;
	}

	@GetMapping
	public List<SensorSummary> list() {
		return sensors.list().stream().map(SensorSummary::from).toList();
	}
}
