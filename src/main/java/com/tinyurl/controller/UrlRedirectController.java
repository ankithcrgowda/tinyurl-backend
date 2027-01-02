package com.tinyurl.controller;

import com.tinyurl.service.UrlService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequiredArgsConstructor
public class UrlRedirectController {

	private final UrlService urlService;

	@GetMapping("/{shortCode}")
	public ResponseEntity<Void> redirectToOriginalUrl(
			@PathVariable String shortCode
	) {
		return urlService.getOriginalUrl(shortCode)
				.map(originalUrl -> ResponseEntity
						.status(HttpStatus.FOUND)
						.location(URI.create(originalUrl))
						.<Void>build())
				.orElseGet(() -> ResponseEntity.notFound().build());
	}
}
