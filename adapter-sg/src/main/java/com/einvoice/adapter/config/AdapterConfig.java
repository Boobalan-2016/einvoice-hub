package com.einvoice.adapter.config;

import java.net.http.HttpClient;
import java.time.Clock;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class AdapterConfig
{

	@Bean
	Clock clock()
	{
		return Clock.systemUTC();
	}

	@Bean
	RestClient authorityRestClient(
		@Value("${authority.base-url:http://localhost:8090}") String baseUrl,
		@Value("${authority.connect-timeout-ms:2000}") int connectTimeoutMs,
		@Value("${authority.read-timeout-ms:5000}") int readTimeoutMs)
	{

		HttpClient httpClient = HttpClient.newBuilder()
			.connectTimeout(Duration.ofMillis(connectTimeoutMs))
			.build();
		JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
		factory.setReadTimeout(Duration.ofMillis(readTimeoutMs));

		return RestClient.builder()
			.baseUrl(baseUrl)
			.requestFactory(factory)
			.build();
	}
}