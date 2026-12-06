package com.einvoice.ingest.config;

import com.einvoice.ingest.event.Topics;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig
{

	@Bean
	NewTopic invoiceReceivedTopic()
	{
		return TopicBuilder.name(Topics.INVOICE_RECEIVED)
			.partitions(3)
			.replicas(1)
			.build();
	}
}