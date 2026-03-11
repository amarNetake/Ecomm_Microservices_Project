package com.ecomm.order.clients;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

import com.ecomm.order.dto.UserResponse;

@HttpExchange
public interface UserServiceClient {

	@GetExchange("/api/users/{id}")
	UserResponse getUserDetails(@PathVariable String id);
	
}
