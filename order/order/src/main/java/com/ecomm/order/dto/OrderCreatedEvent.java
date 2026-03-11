package com.ecomm.order.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.ecomm.order.model.OrderStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderCreatedEvent {

	private long orderId;
	
	private String userId;
	
	private OrderStatus status;
	
	private BigDecimal totalAmount;
	
	private List<OrderItemDto> items;
	
	private LocalDateTime createdAt;
}
