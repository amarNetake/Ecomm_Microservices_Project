package com.ecomm.product.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductResponse {

	private Long id;

	private String name;

	private String description;

	private BigDecimal price;

	private Integer stockQuantity;

	private String category;

	private String imageUrl;

	private Boolean active;
}
