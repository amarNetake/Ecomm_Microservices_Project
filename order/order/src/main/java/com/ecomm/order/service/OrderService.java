package com.ecomm.order.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.ecomm.order.dto.OrderCreatedEvent;
import com.ecomm.order.dto.OrderItemDto;
import com.ecomm.order.dto.OrderResponse;
import com.ecomm.order.model.CartItem;
import com.ecomm.order.model.Order;
import com.ecomm.order.model.OrderItem;
import com.ecomm.order.model.OrderStatus;
import com.ecomm.order.repository.OrderRepository;

@Service
public class OrderService {
	
	private final CartService cartService;
	private final OrderRepository orderRepository;
	
	private final RabbitTemplate rabbitTemplate;
	
	@Value("${rabbitmq.exchange.name}")
	private String exchangeName;

	@Value("${rabbitmq.routing.key}")
	private String routingKey;
	
	@Autowired
	public OrderService(CartService cartService, OrderRepository orderRepository, RabbitTemplate rabbitTemplate) {
		super();
		this.cartService = cartService;
		this.orderRepository = orderRepository;
		this.rabbitTemplate = rabbitTemplate;
	}


	public Optional<OrderResponse> createOrder(String userId) {
		//Validate for cart items
		//Validate for user
		//Calculate total price
		//Create Order
		//Clear the cart
		List<CartItem> cartItems = cartService.getCart(userId);
		if(cartItems.isEmpty()) {
			return Optional.empty();
		}
		
//		Optional<User> userOptional = userRepository.findById(Long.valueOf(userId));
//		if(userOptional.isEmpty()) {
//			return Optional.empty();
//		}
//		User user = userOptional.get();
		
		BigDecimal totalPrice = cartItems.stream()
				.map(cartItem -> cartItem.getPrice().multiply(new BigDecimal(cartItem.getQuantity())))
				.reduce(BigDecimal.ZERO, BigDecimal::add);
		
		
		Order order = new Order();
		order.setUserId(userId);
		order.setStatus(OrderStatus.CONFIRMED);
		order.setTotalAmount(totalPrice);
		
		
		List<OrderItem> orderItems = cartItems.stream()
			    .map(item -> new OrderItem(
			        null, item.getProductId(), item.getQuantity(), item.getPrice(), order))
			    .collect(Collectors.toList());
		
		order.setItems(orderItems);
		
		Order savedOrder = orderRepository.save(order);
		
		//Clear the cart
		cartService.clearCart(userId);
		
		//Publish order created event
		OrderCreatedEvent event = new OrderCreatedEvent(
				savedOrder.getId(),
				savedOrder.getUserId(),
				savedOrder.getStatus(),
				savedOrder.getTotalAmount(),
				mapToOrderItemDtos(savedOrder.getItems()),
				savedOrder.getCreatedAt()
				);
//		rabbitTemplate.convertAndSend(exchangeName, 
//									  routingKey,
//									  Map.of("orderId", savedOrder.getId(), "status", "CREATED"));
		
		rabbitTemplate.convertAndSend(exchangeName, 
				  routingKey,
				  event);
	
		return Optional.of(mapToOrderResponse(savedOrder));
	}
	
	private List<OrderItemDto> mapToOrderItemDtos(List<OrderItem> items){
		return items.stream()
					.map(item -> new OrderItemDto(
							item.getId(),
							item.getProductId(),
							item.getQuantity(),
							item.getPrice(),
							item.getPrice().multiply(new BigDecimal(item.getQuantity()))
							)).collect(Collectors.toList());
	}

	private OrderResponse mapToOrderResponse(Order order) {
		OrderResponse orderResponse = new OrderResponse();
		orderResponse.setId(order.getId());
		orderResponse.setStatus(order.getStatus());
		orderResponse.setTotalAmount(order.getTotalAmount());
		orderResponse.setItems(order.getItems().stream()
				.map(orderItem -> new OrderItemDto(
						orderItem.getId(),
						orderItem.getProductId(),
						orderItem.getQuantity(),
						orderItem.getPrice(),
						orderItem.getPrice().multiply(
							BigDecimal.valueOf(orderItem.getQuantity())
						)
					))
					.collect(Collectors.toList()));
		orderResponse.setCreatedAt(order.getCreatedAt());
		return orderResponse;
	}

}