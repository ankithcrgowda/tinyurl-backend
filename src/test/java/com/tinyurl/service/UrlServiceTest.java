package com.tinyurl.service;

import com.tinyurl.entity.Url;
import com.tinyurl.exception.ShortUrlNotFoundException;
import com.tinyurl.repository.UrlRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UrlServiceTest {

	@Mock
	private UrlRepository urlRepository;

	@InjectMocks
	private UrlService urlService;

	@Test
	void shouldCreateShortUrlSuccessfully() {

		when(urlRepository.existsByShortCode(anyString()))
				.thenReturn(false);

		when(urlRepository.save(any(Url.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));

		Url result = urlService.createShortUrl(
				"http://www.google.com",
				"Learning"
		);

		assertNotNull(result);
		assertEquals("http://www.google.com", result.getOriginalUrl());
		assertEquals("Learning", result.getTag());
		assertNotNull(result.getShortCode());
	}

	@Test
	void shouldGenerateSixCharacterBase62Code() {

		when(urlRepository.existsByShortCode(anyString()))
				.thenReturn(false);

		when(urlRepository.save(any(Url.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));

		Url result = urlService.createShortUrl(
				"https://www.google.com",
				null
		);

		assertEquals(6, result.getShortCode().length());

		assertTrue(result.getShortCode().matches("[A-Za-z0-9]{6}"));
	}

	@Test
	void shouldHandleDuplicateShortCodeCollision() {

		when(urlRepository.existsByShortCode(anyString()))
				.thenReturn(true, false);

		when(urlRepository.save(any(Url.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));

		Url result = urlService.createShortUrl(
				"https://www.google.com",
				"Learning"
		);

		assertNotNull(result);

		verify(urlRepository, times(2))
				.existsByShortCode(anyString());

		verify(urlRepository, times(1))
				.save(any(Url.class));
	}

	@Test
	void shouldThrowExceptionWhenMaximumAttemptsExceeded() {

		when(urlRepository.existsByShortCode(anyString()))
				.thenReturn(true);

		assertThrows(
				IllegalStateException.class,
				() -> urlService.createShortUrl(
						"https://www.google.com",
						null
				)
		);

		verify(urlRepository, times(10))
				.existsByShortCode(anyString());

		verify(urlRepository, never())
				.save(any(Url.class));
	}

	@Test
	void shouldReturnOriginalUrlForExistingShortCode() {

		Url url = new Url();

		url.setOriginalUrl("https://www.google.com");
		url.setShortCode("aB92xZ");

		when(urlRepository.findByShortCode("aB92xZ"))
				.thenReturn(java.util.Optional.of(url));

		String result = urlService.getOriginalUrl("aB92xZ");

		assertEquals("https://www.google.com", result);
	}

	@Test
	void shouldThrowExceptionForNonExistingShortCode() {

		when(urlRepository.findByShortCode("INVALID"))
				.thenReturn(java.util.Optional.empty());

		assertThrows(
				ShortUrlNotFoundException.class,
				() -> urlService.getOriginalUrl("INVALID")
		);
	}
}
