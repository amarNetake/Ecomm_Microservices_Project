package com.ecomm.order.config;

import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.ExchangeBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfiguration {

	@Value("${rabbitmq.queue.name}")
	private String queueName;

	@Value("${rabbitmq.exchange.name}")
	private String exchangeName;

	@Value("${rabbitmq.routing.key}")
	private String routingKey;

	// Import Queue and QueueBuilder from amqp.core package
	@Bean
	public Queue queue() {
		return QueueBuilder.durable(queueName) // Durable is a type of queue that survives server re-starts.
				.build();
	}

	// Import TopicExchange and ExchangeBuilder from amqp.core package
	@Bean
	public TopicExchange exchange() {
		 // Topic exchange → routes messages based on pattern matching of routing keys
		return	ExchangeBuilder.topicExchange(exchangeName) // Other options are directExchange, fanoutExchange, HeadersExchange
				.durable(true) // Durable exchange is a type of exchange that survives server re-starts.
				.build();
	}

	// Import Binding and BindingBuilder from amqp.core package
	@Bean
	public Binding binding() {
		return BindingBuilder
				.bind(queue())          // Bind the declared queue
				.to(exchange())         // To the declared exchange
				.with(routingKey);      // Using the provided routing key
// Binding defines the rule that decides which messages go to this queue
	}

	// Admin related configurations

	// ConnectionFactory comes from
	// org.springframework.amqp.rabbit.connection.ConnectionFactory
	@Bean
	public AmqpAdmin amqpAdmin(ConnectionFactory connectionFactory) {

		RabbitAdmin admin = new RabbitAdmin(connectionFactory);
		// AmqpAdmin ensures queues, exchanges, and bindings are automatically created/declared at application startup
		admin.setAutoStartup(true);

		return admin;
	}

	// Message convertor as we need to convert java objects to json when sending
	// messages and vice versa when receiving
	// MessageConverter and Jackson2JsonMessageConverter comes from
	// org.springframework.amqp.support.converter package
	@Bean
	public MessageConverter messageConverter() {
		// Converts Java objects to JSON and JSON back to Java objects
		// Needed because microservices usually exchange data in JSON format
		return new Jackson2JsonMessageConverter();
	}

	@Bean
	public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
		RabbitTemplate template = new RabbitTemplate(connectionFactory);

		template.setMessageConverter(messageConverter());
		// Ensures all messages automatically get converted to/from JSON

		template.setExchange(exchangeName);
		// Sets a default exchange for the template so producers know where to send
		// messages

		// RabbitTemplate is the main class used by producers to send messages to
		// RabbitMQ
		return template;
	}
}
