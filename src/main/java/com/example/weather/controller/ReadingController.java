package com.example.weather.controller;

import com.example.weather.dto.CreateReadingsRequest;
import com.example.weather.service.ReadingService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/readings")
public class ReadingController {

	private final ReadingService readings;

	public ReadingController(ReadingService readings) {
		this.readings = readings;
	}

	@PostMapping
	public ResponseEntity<Void> create(@Valid @RequestBody CreateReadingsRequest request) {
		readings.create(request.normalizedSensorId(), request.metric(), request.toReadings());
		return ResponseEntity.status(HttpStatus.CREATED).build();
	}
}
