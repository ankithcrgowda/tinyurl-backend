package com.tinyurl.integration;


import com.tinyurl.entity.Url;
import com.tinyurl.repository.UrlRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.client.EntityExchangeResult;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
public class UrlIntegrationTest {

	@LocalServerPort
	private int port;

	@Autowired
	private RestTestClient restTemplate;

	@Autowired
	private UrlRepository urlRepository;

	@Test
	void shouldRedirectToOriginalUrlInCompleteApp() {

		String shortCode = UUID.randomUUID()
				.toString()
				.replace("-", "")
				.substring(0, 6);

		String originalUrl = "https://www.linkedin.com/in/ankithcr";

		Url url = new Url();
		url.setOriginalUrl(originalUrl);
		url.setShortCode(shortCode);

		urlRepository.saveAndFlush(url);

		String requestUrl = "http://localhost:" + port + "/" + shortCode;

		EntityExchangeResult<String> response = restTemplate.get()
				.uri(requestUrl)
				.exchange()
				.expectBody(String.class)
				.returnResult();

		assertEquals(HttpStatus.FOUND, response.getStatus());

		HttpHeaders headers = response.getResponseHeaders();

		assertEquals(
				originalUrl,
				headers.getFirst(HttpHeaders.LOCATION)
		);
	}

	@Test
	void shouldReturn404ForNonExistingShortCode() {

		String shortCode = "tuspus";

		String requestUrl = "http://localhost:" + port + "/" + shortCode;

		EntityExchangeResult<String> response = restTemplate.get()
				.uri(requestUrl)
				.exchange()
				.expectBody(String.class)
				.returnResult();

		assertEquals(HttpStatus.NOT_FOUND, response.getStatus());

		assertTrue(response.getResponseBody().contains("Short URL not found"));
	}
}
