package com.eddiecwh.url_shortner;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
public class UrlShortnerApplication {
	public static void main(String[] args) {
		SpringApplication.run(UrlShortnerApplication.class, args);
	}
}
