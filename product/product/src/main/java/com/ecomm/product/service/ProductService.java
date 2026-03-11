package com.ecomm.product.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ecomm.product.dto.ProductRequest;
import com.ecomm.product.dto.ProductResponse;
import com.ecomm.product.model.Product;
import com.ecomm.product.repository.ProductRepository;

@Service
public class ProductService {
	
	private final ProductRepository productRepository;
	
	@Autowired
	public ProductService(ProductRepository productRepository) {
		this.productRepository = productRepository;
	}
	
	private void updateProductFromRequest(Product product, ProductRequest productRequest) {
		product.setName(productRequest.getName());
		product.setDescription(productRequest.getDescription());
		product.setCategory(productRequest.getCategory());
		product.setImageUrl(productRequest.getImageUrl());
		product.setPrice(productRequest.getPrice());
		product.setStockQuantity(productRequest.getStockQuantity());
	}
	
	private ProductResponse mapToProductResponse(Product savedProduct) {
		ProductResponse response = new ProductResponse();
		response.setId(savedProduct.getId());
		response.setName(savedProduct.getName());
		response.setDescription(savedProduct.getDescription());
		response.setPrice(savedProduct.getPrice());
		response.setImageUrl(savedProduct.getImageUrl());
		response.setCategory(savedProduct.getCategory());
		response.setActive(savedProduct.getActive());
		response.setStockQuantity(savedProduct.getStockQuantity());
		return response;
	}

	public ProductResponse createProduct(ProductRequest productRequest) {
		Product product = new Product();
		updateProductFromRequest(product, productRequest);
		Product savedProduct = productRepository.save(product);
		
		return mapToProductResponse(savedProduct);
	}

	public Optional<ProductResponse> updateProduct(Long id, ProductRequest productRequest){
		Optional<Product> product = productRepository.findById(id); 
		return product.map(existingProduct -> {
			updateProductFromRequest(existingProduct, productRequest);
			Product updatedProduct = productRepository.save(existingProduct);
			return mapToProductResponse(updatedProduct);
		});
	}

	public List<ProductResponse> getAllProducts() {
		List<Product> products = productRepository.findByActiveTrue();  //Get all products that have active field set as true(open for sale)
		return products.stream().map(product->mapToProductResponse(product)).collect(Collectors.toList());
	}

	public boolean deleteProduct(Long id) {
		//We will simply mark the product as inactive and won't delete the product data from DB
		Optional<Product> product = productRepository.findById(id);
		if(product.isEmpty()) return false;
		product.ifPresent((item)->{
			item.setActive(false);
			productRepository.save(item);
		});
		return true;
	}

	public List<ProductResponse> searchProducts(String keyword) {
		return productRepository.searchProducts(keyword).stream().map(product->{
			return mapToProductResponse(product);
		}).collect(Collectors.toList());
	}

	public Optional<ProductResponse> getProductById(String id) {
		return productRepository.findByIdAndActiveTrue(Long.valueOf(id)).map(this::mapToProductResponse);
	}
}
