package com.einvoice.gateway.filter;

import java.nio.charset.StandardCharsets;

import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

final class GatewayErrors
{

	private GatewayErrors()
	{
	}

	static Mono<Void> write(ServerWebExchange exchange, HttpStatus status, String detail)
	{
		var response = exchange.getResponse();
		response.setStatusCode(status);
		response.getHeaders().setContentType(MediaType.APPLICATION_PROBLEM_JSON);
		String json = "{\"title\":\"" + status.getReasonPhrase() + "\",\"status\":" + status.value()
			+ ",\"detail\":\"" + detail + "\"}";
		DataBuffer buffer = response.bufferFactory().wrap(json.getBytes(StandardCharsets.UTF_8));
		return response.writeWith(Mono.just(buffer));
	}
}