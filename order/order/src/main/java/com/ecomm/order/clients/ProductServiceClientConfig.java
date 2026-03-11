package com.ecomm.order.clients;

import java.util.Optional;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Configuration
public class ProductServiceClientConfig {

	
	@Bean
	public ProductServiceClient restClientInterfaceProductService(RestClient.Builder restClientBuilder) {
		RestClient restClient = restClientBuilder
									.baseUrl("http://product-service")
									.defaultStatusHandler(HttpStatusCode::is4xxClientError, (request, response)->Optional.empty()) //when a 4xx error (like 404, 400) was returned from the product-service, RestClient tried to parse the error response body but if no body was present, so it will throw an exception → converting it to to a 500 in your service. Now this will skip the error gracefully and return Optional.empty() to the client.
									.build();
		RestClientAdapter adapter = RestClientAdapter.create(restClient);
		HttpServiceProxyFactory factory = HttpServiceProxyFactory.builderFor(adapter).build();
		
		ProductServiceClient service = factory.createClient(ProductServiceClient.class);
	
		return service;
	}
}
