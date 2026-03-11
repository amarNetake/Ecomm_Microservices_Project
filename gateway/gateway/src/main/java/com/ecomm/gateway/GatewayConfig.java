package com.ecomm.gateway;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import reactor.core.publisher.Mono;

@Configuration
public class GatewayConfig {

	@Bean
	public RedisRateLimiter redisRateLimiter() {
		//Token Bucket will be filled with 5 tokens per second, and a bucket can hold 
		//at max 10 tokens, and each request will require 1 token to be executed, if got 
		//then execute if not got request is rejected. 
		return new RedisRateLimiter(5,10,1);
	}
	
	@Bean
	public KeyResolver hostNameKeyResolver() {
		return exchange -> Mono.just(exchange.getRequest().getRemoteAddress().getHostName());
	}
	@Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                // ------------------- PRODUCT SERVICE -------------------
                .route("product-service", r -> r
                        .path("/api/products/**")
                        .filters(f -> f
                                // 🔹 Retry for transient failures
                                .retry(retryConfig -> retryConfig
                                        .setRetries(5)
                                        .setMethods(HttpMethod.GET))
                                // 🔹 Rate limiting per hostname
                                .requestRateLimiter(config -> config
                                        .setRateLimiter(redisRateLimiter())
                                        .setKeyResolver(hostNameKeyResolver()))
                                // 🔹 Circuit breaker + fallback
                                .circuitBreaker(config -> config
                                        .setName("productServiceCB")
                                        .setFallbackUri("forward:/fallback/products")))
                        .uri("lb://PRODUCT-SERVICE"))

                // ------------------- USER SERVICE -------------------
                .route("user-service", r -> r
                        .path("/api/users/**")
                        .filters(f -> f
                                .retry(retryConfig -> retryConfig
                                        .setRetries(3)
                                        .setMethods(HttpMethod.GET, HttpMethod.POST))
                                .requestRateLimiter(config -> config
                                        .setRateLimiter(redisRateLimiter())
                                        .setKeyResolver(hostNameKeyResolver()))
                                .circuitBreaker(config -> config
                                        .setName("userServiceCB")
                                        .setFallbackUri("forward:/fallback/users")))
                        .uri("lb://USER-SERVICE"))

                // ------------------- ORDER SERVICE -------------------
                .route("order-service", r -> r
                        .path("/api/orders/**", "/api/cart/**")
                        .filters(f -> f
                                .retry(retryConfig -> retryConfig
                                        .setRetries(4)
                                        .setMethods(HttpMethod.POST, HttpMethod.GET))
                                .requestRateLimiter(config -> config
                                        .setRateLimiter(redisRateLimiter())
                                        .setKeyResolver(hostNameKeyResolver()))
                                .circuitBreaker(config -> config
                                        .setName("orderServiceCB")
                                        .setFallbackUri("forward:/fallback/orders")))
                        .uri("lb://ORDER-SERVICE"))

                // ------------------- EUREKA -------------------
                .route("eureka-server", r -> r
                        .path("/eureka/main")
                        .filters(f -> f.rewritePath("/eureka/main", "/"))
                        .uri("http://localhost:8761"))
                .route("eureka-server-static", r -> r
                        .path("/eureka/**")
                        .uri("http://localhost:8761"))
                .build();
    }
}
