package com.tinyurl.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(ShortUrlNotFoundException.class)
	public ResponseEntity<Map<String, Object>> handleShortUrlNotFound(
			ShortUrlNotFoundException exception
	) {
		Map<String, Object> errorResponse = Map.of(
				"timestamp", LocalDateTime.now(),
				"status", HttpStatus.NOT_FOUND.value(),
				"error", "Not Found",
				"message", exception.getMessage()
		);

		return ResponseEntity
				.status(HttpStatus.NOT_FOUND)
				.body(errorResponse);
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<Map<String, Object>> handleGeneralException (
			Exception exception
	) {
		Map<String, Object> errorResponse = Map.of(
				"timestamp", LocalDateTime.now(),
				"status", HttpStatus.INTERNAL_SERVER_ERROR.value(),
				"error", "Internal Server Error",
				"message", exception.getMessage()
		);

		return ResponseEntity
				.status(HttpStatus.INTERNAL_SERVER_ERROR)
				.body(errorResponse);
	}
}
