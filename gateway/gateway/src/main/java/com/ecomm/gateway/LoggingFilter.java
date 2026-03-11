package com.ecomm.gateway;

// SLF4J is a logging abstraction. This lets you log messages using any logging framework.
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Spring Cloud Gateway's filter chain components
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;

//import org.springframework.stereotype.Component; // Marks this class as a Spring-managed bean

import org.springframework.web.server.ServerWebExchange; // Contains details about the incoming HTTP request and response

import reactor.core.publisher.Mono; // Reactor Mono is used for reactive (non-blocking) programming


//It will intercept every HTTP request coming through the API Gateway.
//@Component
public class LoggingFilter implements GlobalFilter{
	
	private static final Logger logger = LoggerFactory.getLogger(LoggingFilter.class);
	
	/**
     * This method is called for every request passing through the gateway.
     *
     * @param exchange: The current HTTP request/response pair, including headers, path, query params, etc.
     * @param chain: The sequence of filters (your custom filter + built-in filters).
     * @return Mono<Void>: Represents the async completion signal. Must return this to continue the filter chain.
     */
	@Override
	public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        // Logs the request path of every incoming HTTP request.
		logger.info("Incoming request to: {}", exchange.getRequest().getPath());
		
		// Pass control to the next filter in the chain.
		return chain.filter(exchange);
	}
}
