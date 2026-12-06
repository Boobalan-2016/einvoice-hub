package com.einvoice.adapter.config;

import com.einvoice.adapter.exception.AuthorityUnavailableException;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig.SlidingWindowType;
import io.github.resilience4j.core.IntervalFunction;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ResilienceConfig
{

	@Bean
	Retry authorityRetry(@Value("${authority.retry.max-attempts:3}") int maxAttempts,
		@Value("${authority.retry.initial-wait-ms:500}") long initialWaitMs)
	{
		RetryConfig config = RetryConfig.custom()
			.maxAttempts(maxAttempts)                                   // total tries, including the first
			.intervalFunction(IntervalFunction.ofExponentialBackoff(initialWaitMs, 2.0))
			.retryExceptions(AuthorityUnavailableException.class)       // only temporary failures
			.build();
		return Retry.of("authority", config);
	}

	@Bean
	CircuitBreaker authorityCircuitBreaker()
	{
		CircuitBreakerConfig config = CircuitBreakerConfig.custom()
			.slidingWindowType(SlidingWindowType.COUNT_BASED)
			.slidingWindowSize(10)
			.minimumNumberOfCalls(5)
			.failureRateThreshold(50)
			.waitDurationInOpenState(Duration.ofSeconds(30))
			.permittedNumberOfCallsInHalfOpenState(3)
			.recordExceptions(AuthorityUnavailableException.class)      // a REJECTED reply is not a failure
			.build();
		return CircuitBreaker.of("authority", config);
	}
}