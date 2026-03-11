package com.ecomm.order.clients;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

import com.ecomm.order.dto.ProductResponse;

@HttpExchange
public interface ProductServiceClient {

	@GetExchange("/api/products/{id}")
	ProductResponse getProductDetails(@PathVariable String id);
}
