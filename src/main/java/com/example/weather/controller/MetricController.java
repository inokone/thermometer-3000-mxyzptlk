package com.example.weather.controller;

import java.util.Arrays;
import java.util.List;

import com.example.weather.model.MetricDescription;
import com.example.weather.model.MetricType;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/metrics")
public class MetricController {

	@GetMapping
	public List<MetricDescription> list() {
		return Arrays.stream(MetricType.values()).map(MetricDescription::from).toList();
	}
}
