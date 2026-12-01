package com.example.weather.service;

public class InvalidQueryException extends RuntimeException {

	public InvalidQueryException(String message) {
		super(message);
	}
}
