package com.einvoice.adapter.consumer;

import com.einvoice.adapter.event.SubmissionRequestedEvent;
import com.einvoice.adapter.event.Topics;
import com.einvoice.adapter.service.AdapterService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class SubmissionRequestedListener
{

	private static final Logger log = LoggerFactory.getLogger(SubmissionRequestedListener.class);

	private final AdapterService service;
	private final ObjectMapper mapper;

	public SubmissionRequestedListener(AdapterService service, ObjectMapper mapper)
	{
		this.service = service;
		this.mapper = mapper;
	}

	@KafkaListener(topics = Topics.SUBMISSION_REQUESTED, groupId = "adapter-sg")
	public void onMessage(String message)
	{
		SubmissionRequestedEvent event = parse(message);
		try
		{
			service.handle(event);
		}
		catch(DataIntegrityViolationException e)
		{
			if(service.isAlreadyHandled(event))
			{
				log.info("Request event {} already handled, skipping", event.eventId());
				return;
			}
			throw e;
		}
	}

	private SubmissionRequestedEvent parse(String message)
	{
		try
		{
			return mapper.readValue(message, SubmissionRequestedEvent.class);
		}
		catch(JsonProcessingException e)
		{
			throw new IllegalArgumentException("Unreadable submission.requested message: " + message, e);
		}
	}
}