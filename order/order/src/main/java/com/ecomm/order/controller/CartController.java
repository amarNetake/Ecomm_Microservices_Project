package com.ecomm.order.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecomm.order.dto.CartItemRequest;
import com.ecomm.order.model.CartItem;
import com.ecomm.order.service.CartService;

@RestController
@RequestMapping("/api/cart")
public class CartController {
	
	private final CartService cartService;
	
	@Autowired
	public CartController(CartService cartService) {
		this.cartService = cartService;
	}

	@PostMapping
	public ResponseEntity<String> addToCart(
				@RequestHeader("X-User-ID") String userId,
				@RequestBody CartItemRequest request
			){
		try {
			if(!cartService.addToCart(userId, request)) {
				return ResponseEntity.badRequest().body("Product Out of Stock or User Not Found or Product Not Found");
			}
		}
		catch(RuntimeException ex) {
			return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(ex.getMessage());
		}
		
		return ResponseEntity.status(HttpStatus.CREATED).build();
	}
	
	@DeleteMapping("/items/{productId}")
	public ResponseEntity<Void> removeFromCart(
			@RequestHeader("X-User-ID") String userId,
			@PathVariable Long productId
			){
		boolean deleted = cartService.deleteItemFromCart(productId, userId);
		if(deleted == false) return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		return  ResponseEntity.noContent().build();
	}
	
	@GetMapping
	public ResponseEntity<List<CartItem>> getCart(@RequestHeader("X-User-ID") String userId){
		return ResponseEntity.status(HttpStatus.OK).body(cartService.getCart(userId));
	}

}

