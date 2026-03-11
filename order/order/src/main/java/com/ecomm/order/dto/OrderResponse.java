package com.ecomm.order.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.ecomm.order.model.OrderStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderResponse {

	private Long id;

	private BigDecimal totalAmount;
	
	private OrderStatus status;
	
	private List<OrderItemDto> items;
	
	private LocalDateTime createdAt;
}
