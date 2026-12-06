package com.einvoice.adapter.config;

import com.einvoice.adapter.event.Topics;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig
{

	@Bean
	NewTopic submissionRequestedTopic()
	{
		return TopicBuilder.name(Topics.SUBMISSION_REQUESTED).partitions(3).replicas(1).build();
	}

	@Bean
	NewTopic submissionResultTopic()
	{
		return TopicBuilder.name(Topics.SUBMISSION_RESULT).partitions(3).replicas(1).build();
	}
}