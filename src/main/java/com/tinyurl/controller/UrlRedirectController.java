package com.tinyurl.controller;

import com.tinyurl.service.UrlService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@Tag(
		name = "Url Controller",
		description = "APIs for managing urls"
)
@RestController
@RequiredArgsConstructor
public class UrlRedirectController {

	private final UrlService urlService;

	@Operation (
			summary = "redirectToOriginalUrl",
			description = "Fetches short code and redirects to original URL"
	)
	@ApiResponses ( value = {

			@ApiResponse (
					responseCode = "302",
					description = "Short code found and redirected to original URL"
			),
			@ApiResponse (
					responseCode = "404",
					description = "Short code not found"
			),
			@ApiResponse (
					responseCode = "500",
					description = "Internal Server Error"
			)
		}
	)
	@GetMapping("/{shortCode}")
	public ResponseEntity<Void> redirectToOriginalUrl(

			@Parameter(
					description = "unique short code of the origina URL",
					example = "http://localhost:8081/S01A13"
			)

			@PathVariable String shortCode
	) {
		String originalUrl = urlService.getOriginalUrl(shortCode);

		return ResponseEntity
				.status(HttpStatus.FOUND)
				.location(URI.create(originalUrl))
				.build();
	}
}
