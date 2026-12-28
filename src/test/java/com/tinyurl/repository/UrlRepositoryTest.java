package com.tinyurl.repository;

import com.tinyurl.entity.Url;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(
		replace = AutoConfigureTestDatabase.Replace.NONE
)
public class UrlRepositoryTest {

	@Autowired
	private UrlRepository urlRepository;

	@Test
	void shouldSaveUrlSuccessfully() {

		Url url = new Url();

		url.setOriginalUrl("https://www.linkedin.com/in/ankithcr");
		url.setShortCode("AnSa01");
		url.setTag("MeowMeow");

		Url savedUrl = urlRepository.save(url);

		assertNotNull(savedUrl.getId());
		assertEquals("https://www.linkedin.com/in/ankithcr", savedUrl.getOriginalUrl());
		assertEquals("AnSa01", savedUrl.getShortCode());
		assertEquals("MeowMeow", savedUrl.getTag());
	}

	@Test
	void shouldFindUrlByShortCode() {

		Url url = new Url();
		url.setOriginalUrl("https://www.linkedin.com/in/ankithcr");
		url.setShortCode("AnSa01");

		urlRepository.save(url);

		Optional<Url> result = urlRepository.findByShortCode("AnSa01");

		assertTrue(result.isPresent());
		assertEquals("https://www.linkedin.com/in/ankithcr", result.get().getOriginalUrl());
	}

	@Test
	void shouldReturnEmptyWhenShortCodeDoesntExist() {

		Optional<Url> result = urlRepository.findByShortCode("INVALID");

		assertTrue(result.isEmpty());
	}

	@Test
	void shouldCheckIfShortCodeExists() {
		Url url = new Url();

		url.setOriginalUrl("https://www.linkedin.com/in/ankithcr");
		url.setShortCode("AnSa01");

		urlRepository.save(url);

		assertTrue(urlRepository.existsByShortCode("AnSa01"));
		assertFalse(urlRepository.existsByShortCode("FcUk12"));
	}
}
