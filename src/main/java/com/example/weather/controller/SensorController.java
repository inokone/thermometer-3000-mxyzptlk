package com.example.weather.controller;

import java.util.List;

import com.example.weather.model.SensorSummary;
import com.example.weather.repository.SensorRepository;
import com.example.weather.repository.UnknownStoredMetricException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/sensors")
public class SensorController {

	private static final Logger log = LoggerFactory.getLogger(SensorController.class);

	private final SensorRepository sensors;

	public SensorController(SensorRepository sensors) {
		this.sensors = sensors;
	}

	@GetMapping
	public List<SensorSummary> list() {
		try {
			return sensors.list();
		} catch (UnknownStoredMetricException ex) {
			log.error("Stored metric type is not in the catalog", ex);
			throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
}
