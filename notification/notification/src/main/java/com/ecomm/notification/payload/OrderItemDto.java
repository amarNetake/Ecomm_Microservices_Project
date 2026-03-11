package com.ecomm.notification.payload;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderItemDto {
	
	private Long id;
	
	private Long productId;
	
	private Integer quantity;
	
	private BigDecimal price;
	
	private BigDecimal subTotal;
	

}