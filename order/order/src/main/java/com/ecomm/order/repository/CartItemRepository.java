package com.ecomm.order.repository;


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.ecomm.order.model.CartItem;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long>{

//	CartItem findByUserAndProduct(User user, Product product);
	CartItem findByUserIdAndProductId(String userId, Long productId);

//	void deleteByUserAndProduct(User user, Product product);
	void deleteByUserIdAndProductId(String userId, Long productId);

//	List<CartItem> findByUser(User user);
	List<CartItem> findByUserId(String userId);

//	void deleteByUser(User user);
	void deleteByUserId(String userId);

}
