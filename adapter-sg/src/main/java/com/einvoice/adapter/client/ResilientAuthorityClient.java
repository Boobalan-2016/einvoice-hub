package com.einvoice.adapter.client;

import com.einvoice.adapter.exception.AuthorityUnavailableException;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.retry.Retry;

import java.util.function.Supplier;

import org.springframework.stereotype.Component;

@Component
public class ResilientAuthorityClient
{

	private final AuthorityClient delegate;
	private final Retry retry;
	private final CircuitBreaker circuitBreaker;

	public ResilientAuthorityClient(AuthorityClient delegate, Retry authorityRetry,
		CircuitBreaker authorityCircuitBreaker)
	{
		this.delegate = delegate;
		this.retry = authorityRetry;
		this.circuitBreaker = authorityCircuitBreaker;
	}

	public AuthorityResponse submit(String document, String idempotencyKey)
	{
		Supplier<AuthorityResponse> call = () -> delegate.submit(document, idempotencyKey);
		// Retry wraps the breaker, so every single attempt is counted by the breaker.
		Supplier<AuthorityResponse> protectedCall =
			Retry.decorateSupplier(retry, CircuitBreaker.decorateSupplier(circuitBreaker, call));
		try
		{
			return protectedCall.get();
		}
		catch(CallNotPermittedException e)
		{
			throw new AuthorityUnavailableException("Authority circuit breaker is open", e);
		}
	}
}