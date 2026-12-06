package com.einvoice.orchestrator.outbox;

import java.util.List;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.einvoice.orchestrator.domain.OutboxEvent;
import com.einvoice.orchestrator.repo.OutboxEventRepository;

@Component
public class OutboxPublisher
{

	private static final Logger log = LoggerFactory.getLogger(OutboxPublisher.class);

	private final OutboxEventRepository outbox;
	private final KafkaTemplate<String, String> kafka;
	private final int batchSize;

	public OutboxPublisher(OutboxEventRepository outbox, KafkaTemplate<String, String> kafka,
		@Value("${outbox.batch-size:50}") int batchSize)
	{
		this.outbox = outbox;
		this.kafka = kafka;
		this.batchSize = batchSize;
	}

	@Scheduled(fixedDelayString = "${outbox.poll-interval-ms:500}")
	@Transactional
	public void publishPending()
	{
		List<OutboxEvent> events = outbox.lockUnpublished(batchSize);
		for(OutboxEvent event : events)
		{
			try
			{
				kafka.send(event.getTopic(), event.getEventKey(), event.getPayload())
					.get(5, TimeUnit.SECONDS);   // wait for the broker's ack
				event.markPublished();               // saved as an UPDATE when the transaction commits
			}
			catch(InterruptedException e)
			{
				Thread.currentThread().interrupt();
				return;
			}
			catch(Exception e)
			{
				// Stop here to keep order. This row stays unpublished and is retried on the next run.
				log.warn("Outbox publish failed for event {}: {}", event.getId(), e.toString());
				return;
			}
		}
	}
}