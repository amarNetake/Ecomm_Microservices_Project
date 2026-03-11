package com.ecomm.gateway;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class FallbackController {

    private ResponseEntity<Map<String, String>> buildFallbackResponse(String serviceName) {
        Map<String, String> fallback = new HashMap<>();
        fallback.put("message", serviceName + " service is down. Try after some time...");

        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");
        String formattedDateTime = now.format(formatter);

        fallback.put("errorOccurredAt", formattedDateTime);

        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(fallback);
    }

    @GetMapping("/fallback/products")
    public ResponseEntity<Map<String, String>> productsFallback() {
        return buildFallbackResponse("Product");
    }

    @GetMapping("/fallback/orders")
    public ResponseEntity<Map<String, String>> ordersFallback() {
        return buildFallbackResponse("Order");
    }

//    @GetMapping("/fallback/payments")
//    public ResponseEntity<Map<String, String>> paymentsFallback() {
//        return buildFallbackResponse("Payment");
//    }

    @GetMapping("/fallback/users")
    public ResponseEntity<Map<String, String>> usersFallback() {
        return buildFallbackResponse("User");
    }
}
