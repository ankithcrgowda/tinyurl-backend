package com.tinyurl.service;

import com.tinyurl.entity.Url;
import com.tinyurl.exception.ShortUrlNotFoundException;
import com.tinyurl.repository.UrlRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UrlService {

	private final UrlRepository urlRepository;

	private static final String BASE62_CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

	private static final int SHORT_CODE_LENGTH = 6;

	private static final int MAX_ATTEMPTS = 10;

	private final SecureRandom random = new SecureRandom();

	public Url createShortUrl(String originalUrl, String tag) {
		for(int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
			String shortCode = generateShortCode();

			if(!urlRepository.existsByShortCode(shortCode)) {
				Url url = new Url();

				url.setOriginalUrl(originalUrl);
				url.setShortCode(shortCode);
				url.setTag(tag);

				return urlRepository.save(url);
			}
		}

		throw new IllegalStateException("Unable to generate an URL. Please try again.");
	}

	private String generateShortCode() {
		StringBuilder shortCode = new StringBuilder(SHORT_CODE_LENGTH);

		for(int i = 0; i < SHORT_CODE_LENGTH; i++) {
			int index = random.nextInt(BASE62_CHARACTERS.length());
			shortCode.append(BASE62_CHARACTERS.charAt(index));
		}

		return shortCode.toString();
	}

	public String getOriginalUrl(String shortCode) {

		return urlRepository.findByShortCode(shortCode)
				.map(url -> url.getOriginalUrl())
				.orElseThrow(() -> new ShortUrlNotFoundException(
						"Short URL not found: " + shortCode
				));
	}
}
