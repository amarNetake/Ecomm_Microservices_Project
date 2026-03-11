package com.ecomm.order.service;

import java.math.BigDecimal;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecomm.order.clients.ProductServiceClient;
import com.ecomm.order.clients.UserServiceClient;
import com.ecomm.order.dto.CartItemRequest;
import com.ecomm.order.dto.ProductResponse;
import com.ecomm.order.dto.UserResponse;
import com.ecomm.order.model.CartItem;
import com.ecomm.order.repository.CartItemRepository;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;



@Service
public class CartService {
	
	private final CartItemRepository cartItemRepository;
	
//	private final ProductRepository productRepository;
//	
//	private final UserRepository userRepository;
	
	private final ProductServiceClient productServiceClient;
	
	private final UserServiceClient userServiceClient;
	
	Logger logger = LoggerFactory.getLogger(CartService.class);
	
	int attempts = 0;
	
	@Autowired
	public CartService(CartItemRepository cartItemRepository, ProductServiceClient productServiceClient,UserServiceClient userServiceClient) {
		super();
		this.cartItemRepository = cartItemRepository;
		this.productServiceClient = productServiceClient;
		this.userServiceClient = userServiceClient;
	}

	
	@CircuitBreaker(name="addToCartCB", fallbackMethod ="addToCartFallback" )
//	@Retry(name="retryBreaker", fallbackMethod ="addToCartFallback" )
	public boolean addToCart(String userId, CartItemRequest request) {
		//Step 1: Check product if exists by fetching the product
		//Step 2: If such a product exists, check if it's stockQuantity > request.getQuantity()
		//Step 3: If the product already exist in the cart update the quantity of product in the cart by adding incoming request.getQuantity()
		//Step 4: If no, simply add the product to the cart
		
		logger.info("ATTEMPT COUNT: {}",++attempts);
		
		ProductResponse productResponse = productServiceClient.getProductDetails(String.valueOf(request.getProductId()));
		if((productResponse == null) || (productResponse.getStockQuantity() < request.getQuantity())) {
			return false;
		}
		
		UserResponse userResponse = userServiceClient.getUserDetails(userId);
		
		if(userResponse==null) return false;
	
//		Optional<User> userOpt = userRepository.findById(Long.valueOf(userId));
//		
//		if(userOpt.isEmpty()) return false;
//		
//		User user = userOpt.get();
	
		CartItem  existingCartItem = cartItemRepository.findByUserIdAndProductId(userId, request.getProductId());
		
		if(existingCartItem != null) {
			existingCartItem.setQuantity(existingCartItem.getQuantity() + request.getQuantity());
			
//			existingCartItem.setPrice(product.getPrice().multiply(BigDecimal.valueOf(existingCartItem.getQuantity())));
			
			existingCartItem.setPrice(BigDecimal.valueOf(1000)); //For now I am hardcoding, but when we will do inter-service communication we will handle this logic
			cartItemRepository.save(existingCartItem);
		}
		else {
			CartItem cartItem = new CartItem();
			cartItem.setQuantity(request.getQuantity());
			cartItem.setPrice(BigDecimal.valueOf(1000)); //For now I am hardcoding, later fix it in inter-service communication
			cartItem.setProductId(Long.valueOf(request.getProductId()));
			cartItem.setUserId(userId);
			cartItemRepository.save(cartItem);
		}
		return true;
	}
	
	//To handle failures gracefully when circuit breaker is in action as addToCart service was failing repeatedly.
	//Fallback method must have the same list of parameters as the method it is protecting
	//It will have an additional Exception parameter to catch the exceptions.
	public boolean addToCartFallback(String userId, CartItemRequest request, Exception exception) throws RuntimeException{
		
		logger.error("Either user service or product service is down or there is some network error.");
		throw new RuntimeException("User service or product service is down or network error. Try after some time...");
//		exception.getMessage();
//		return false;
	}


	@Transactional
	public boolean deleteItemFromCart(Long productId, String userId) {
//		Optional<Product> productOpt = productRepository.findById(productId);
//		if(productOpt.isEmpty()) return false;
//
//		Optional<User> userOpt = userRepository.findById(Long.valueOf(userId));
//		if(userOpt.isEmpty()) return false;
		
		
//		if(productOpt.isPresent() && userOpt.isPresent()) {
//			cartItemRepository.deleteByUserAndProduct(userOpt.get(), productOpt.get());
//			return true;
//		}
	
		CartItem cartItem = cartItemRepository.findByUserIdAndProductId(userId, productId);

		if(cartItem != null) {
			cartItemRepository.deleteByUserIdAndProductId(userId, productId);
			return true;
		}
		return false;
	}


	public List<CartItem> getCart(String userId) {
		return cartItemRepository.findByUserId(userId);
	}

	@Transactional
	public void clearCart(String userId) {
		cartItemRepository.deleteByUserId(userId);
	}
	
}
