package com.einvoice.gateway.config;

import com.einvoice.gateway.filter.ApiKeyAuthFilter;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import reactor.core.publisher.Mono;

@Configuration
public class RateLimitConfig
{

	/**
	 * One bucket per client, using the id our auth filter has already verified.
	 */
	@Bean
	KeyResolver clientKeyResolver()
	{
		return exchange -> {
			String clientId = exchange.getRequest().getHeaders().getFirst(ApiKeyAuthFilter.CLIENT_ID_HEADER);
			return Mono.just(clientId == null ? "anonymous" : clientId);
		};
	}
}