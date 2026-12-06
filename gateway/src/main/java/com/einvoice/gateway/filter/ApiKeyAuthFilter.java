package com.einvoice.gateway.filter;

import com.einvoice.gateway.config.GatewayProperties;

import java.util.Map;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

@Component
public class ApiKeyAuthFilter implements GlobalFilter, Ordered
{

	public static final String API_KEY_HEADER = "X-API-Key";
	public static final String CLIENT_ID_HEADER = "X-Client-Id";

	private final Map<String, String> clientsByKey;

	public ApiKeyAuthFilter(GatewayProperties props)
	{
		this.clientsByKey = props.apiKeys();
	}

	@Override
	public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain)
	{
		String key = exchange.getRequest().getHeaders().getFirst(API_KEY_HEADER);
		String clientId = key == null ? null : clientsByKey.get(key);
		if(clientId == null)
		{
			return GatewayErrors.write(exchange, HttpStatus.UNAUTHORIZED, "Missing or invalid API key");
		}

		// Never forward the secret. Overwrite any client-supplied X-Client-Id so it cannot be spoofed.
		ServerHttpRequest request = exchange.getRequest().mutate()
			.headers(h -> {
				h.remove(API_KEY_HEADER);
				h.set(CLIENT_ID_HEADER, clientId);
			})
			.build();
		return chain.filter(exchange.mutate().request(request).build());
	}

	@Override
	public int getOrder()
	{
		return -2; // runs before the rate limiter
	}
}