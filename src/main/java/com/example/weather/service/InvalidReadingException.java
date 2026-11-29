package com.example.weather.service;

public class InvalidReadingException extends RuntimeException {

	public InvalidReadingException(String message) {
		super(message);
	}
}
