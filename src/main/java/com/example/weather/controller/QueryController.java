package com.example.weather.controller;

import java.util.List;

import com.example.weather.dto.QueryRequest;
import com.example.weather.dto.QueryResult;
import com.example.weather.service.QueryService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/queries")
public class QueryController {

	private final QueryService queries;

	public QueryController(QueryService queries) {
		this.queries = queries;
	}

	@PostMapping
	public List<QueryResult> query(@Valid @RequestBody QueryRequest request) {
		return queries.query(request);
	}
}
