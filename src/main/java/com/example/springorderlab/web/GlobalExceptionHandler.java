package com.example.springorderlab.web;

import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

/**
 * Translates exceptions into the standardized {@link ApiError} body with a coherent HTTP
 * status, so every failure shares one wire contract.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

	/**
	 * Bean Validation failures (blank name, negative price, ...) map to 400.
	 */
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiError> handleValidation(final MethodArgumentNotValidException ex) {
		final String message = ex.getBindingResult()
			.getFieldErrors()
			.stream()
			.map(error -> error.getField() + " " + error.getDefaultMessage())
			.collect(Collectors.joining("; "));
		return ResponseEntity.badRequest().body(new ApiError("VALIDATION_ERROR", message));
	}

	/**
	 * Malformed or unparseable request bodies (invalid content) map to 400.
	 */
	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ApiError> handleUnreadable(final HttpMessageNotReadableException ex) {
		return ResponseEntity.badRequest()
			.body(new ApiError("MALFORMED_REQUEST", "Request body is missing or malformed"));
	}

	/**
	 * Explicit status exceptions raised by controllers (e.g. unknown id) keep their
	 * status while adopting the standardized body.
	 */
	@ExceptionHandler(ResponseStatusException.class)
	public ResponseEntity<ApiError> handleResponseStatus(final ResponseStatusException ex) {
		final HttpStatus status = HttpStatus.valueOf(ex.getStatusCode().value());
		final String message = (ex.getReason() != null) ? ex.getReason() : status.getReasonPhrase();
		return ResponseEntity.status(status).body(new ApiError(status.name(), message));
	}

}
