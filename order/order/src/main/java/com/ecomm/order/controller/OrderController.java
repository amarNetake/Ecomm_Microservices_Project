package com.ecomm.order.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecomm.order.dto.OrderResponse;
import com.ecomm.order.service.OrderService;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

	private final OrderService orderService;

	@Autowired
	public OrderController(OrderService orderService) {
		super();
		this.orderService = orderService;
	}
	
	@PostMapping
	public ResponseEntity<OrderResponse> createOrder(
			@RequestHeader("X-User-ID") String userId){
		return orderService.createOrder(userId)
				.map(orderResponse -> ResponseEntity.status(HttpStatus.CREATED).body(orderResponse))
				.orElseGet(()->ResponseEntity.badRequest().build());

	}
}
