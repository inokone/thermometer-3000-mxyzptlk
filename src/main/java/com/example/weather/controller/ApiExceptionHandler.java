package com.example.weather.controller;

import com.example.weather.repository.SensorMetricConflictException;
import com.example.weather.repository.UnknownStoredMetricException;
import com.example.weather.service.InvalidReadingException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

	@ExceptionHandler(InvalidReadingException.class)
	public ProblemDetail handleInvalidReading(InvalidReadingException ex) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
	}

	@ExceptionHandler(SensorMetricConflictException.class)
	public ProblemDetail handleConflict(SensorMetricConflictException ex) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "metric does not match the sensor.");
	}

	@ExceptionHandler(UnknownStoredMetricException.class)
	public ProblemDetail handleUnknownStoredMetric(UnknownStoredMetricException ex) {
		log.error("Stored metric type is not in the catalog", ex);
		return ProblemDetail.forStatus(HttpStatus.INTERNAL_SERVER_ERROR);
	}
}
