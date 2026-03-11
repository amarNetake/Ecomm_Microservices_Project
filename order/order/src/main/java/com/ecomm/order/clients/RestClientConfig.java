package com.ecomm.order.clients;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.web.client.RestClient;

import io.micrometer.observation.ObservationRegistry;
import io.micrometer.tracing.TraceContext;
import io.micrometer.tracing.Tracer;
import io.micrometer.tracing.propagation.Propagator;

@Configuration
public class RestClientConfig {

    // These dependencies are optional. Application won't fail if tracing isn't configured.
    @Autowired(required = false)
    private ObservationRegistry observationRegistry;

    @Autowired(required = false)
    private Tracer tracer;

    @Autowired(required = false)
    private Propagator propagator;

    @Bean
    @LoadBalanced // Enables service discovery for RestClient (like Ribbon/LoadBalancer)
    public RestClient.Builder restClientBuilder() {
        RestClient.Builder builder = RestClient.builder();

        // If observationRegistry is present, we assume tracing is configured
        if (observationRegistry != null) {
            // Adds custom interceptor to propagate trace headers
            builder.requestInterceptor(createTracingInterceptor());
        }

        return builder;
    }
    
    /**
     * Creates an interceptor that adds trace context headers (traceId, spanId etc.)
     * to all outgoing HTTP requests made using RestClient.
     */
    private ClientHttpRequestInterceptor createTracingInterceptor() {
        return (request, body, execution) -> {
        	// Ensure tracing context and current span are present
            if (tracer != null && propagator != null && tracer.currentSpan() != null) {
                TraceContext context = tracer.currentSpan().context(); // ✅ Correct trace context here
                propagator.inject(
                    context,
                    request.getHeaders(),  // carrier
                    HttpHeaders::add // this method adds key/value to HTTP headers (like trace ID)
                );
            }

            return execution.execute(request, body);
        };
    }
}
