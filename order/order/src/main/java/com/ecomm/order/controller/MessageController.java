package com.ecomm.order.controller;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import io.github.resilience4j.ratelimiter.annotation.RateLimiter;

@RestController
@RefreshScope
public class MessageController {

	@Value("${app.message}")
	private String message;

	@RateLimiter(name="greetLimiter", fallbackMethod="getMessageFallback")
	@GetMapping("/greet")
	public ResponseEntity<Map<String,String>> getMessage() {
		Map<String, String> response = new HashMap<>();
	    response.put("message", message);
	    return ResponseEntity.ok(response);
	}

	public ResponseEntity<Map<String,String>> getMessageFallback(Exception e) {
		Map<String, String> fallback = new HashMap<>();
		
		fallback.put("message", "Request limit reached... Try after some time...");
		
		LocalDateTime now = LocalDateTime.now();

	    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

	    String formattedDateTime = now.format(formatter);
	    
	    fallback.put("errorOccurredAt", formattedDateTime);

		return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(fallback);
	}
}
