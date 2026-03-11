package com.ecomm.notification;

//import java.util.Map;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import com.ecomm.notification.payload.OrderCreatedEvent;

@Service
public class OrderEventConsumer {
	
	@RabbitListener(queues="${rabbitmq.queue.name}")
	public void handleOrderEvent(OrderCreatedEvent orderEvent) {
		//System.out.println("Received Order Event: " + orderEvent);
		
		//OR you can
//		Long orderId = Long.valueOf(orderEvent.get("orderId").toString());
//		String orderStatus = orderEvent.get("status").toString();
		
		System.out.println("--------------------------------------------------------");
		System.out.println("Order ID: "+orderEvent.getOrderId());
		System.out.println("User ID: "+orderEvent.getUserId());
		System.out.println("Status: "+orderEvent.getStatus());
		System.out.println("Total Amount: "+orderEvent.getTotalAmount());
		System.out.println("Items: "+orderEvent.getItems());
		System.out.println("Order created at: "+orderEvent.getCreatedAt());
		
		
		
		//I can:
		//Update the order details in the DB
		//Send order confirmation notifications/email
		//Generate invoice and publish it back to a separate queue from which Invoice service will consume and send the invoice via email to the respected user.
		//Send seller notification, update seller dashboard to list the order items and quantity of each order item.
	}
}
