package com.tinyurl.controller;

import com.tinyurl.exception.GlobalExceptionHandler;
import com.tinyurl.exception.ShortUrlNotFoundException;
import com.tinyurl.service.UrlService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest
@Import(GlobalExceptionHandler.class)
public class UrlRedirectControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private UrlService urlService;

	@Test
	void shouldRedirectToOriginalUrl() throws Exception {

		when(urlService.getOriginalUrl("AnSa01"))
				.thenReturn("https://www.linkedin.com/in/ankithcr");

		mockMvc.perform(get("/AnSa01"))
				.andExpect(status().isFound())
				.andExpect(header().string(
						"Location",
						"https://www.linkedin.com/in/ankithcr"
				));
	}


	@Test
	void shouldReturn404WhenShortCodeDoesntExist() throws Exception {

		when(urlService.getOriginalUrl("fo0k12"))
				.thenThrow(
						new ShortUrlNotFoundException(
								"Short URL not found: fo0k12"
						)
				);

		mockMvc.perform(get("/fo0k12"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.error").value("Not Found"))
				.andExpect(jsonPath("$.message").value("Short URL not found: fo0k12"));
	}
}
