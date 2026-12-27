package com.tinyurl.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
		info = @Info (
				title = "Tiny URL",
				description = "REST API documentation for TinyURL URL Shortener",
				version = "1.0.0",
				contact = @Contact(
						name = "Ankith C R",
						email = "ankithcr13@gmail.com",
						url = "https://ankith-cr.vercel.app"
				)
		),
		servers = {
			@Server (url = "http://localhost:8081/", description = "Local Development")
		}
)
public class OpenApiConfig {
}
