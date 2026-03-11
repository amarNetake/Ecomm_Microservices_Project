package com.ecomm.gateway;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
//import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;

import reactor.core.publisher.Mono;

//@Component
public class JwtAuthFilter implements WebFilter{

	@Override
	public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
		String authHeader = exchange.getRequest()
									.getHeaders()
									.getFirst(HttpHeaders.AUTHORIZATION);
		
		if(authHeader == null || !authHeader.startsWith("Bearer ")) {
			exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED); //Mark the response as un-authorized
			return exchange.getResponse().setComplete(); //We are marking the response as complete and not processing further
		}
		
		//TODO: Validate JWT token
		
		return chain.filter(exchange); //If everything is okay simply pass control to the next filter
	}

}
