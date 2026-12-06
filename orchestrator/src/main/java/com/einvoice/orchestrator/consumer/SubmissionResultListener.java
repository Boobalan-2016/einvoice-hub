package com.einvoice.orchestrator.consumer;

import com.einvoice.orchestrator.event.SubmissionResultEvent;
import com.einvoice.orchestrator.event.Topics;
import com.einvoice.orchestrator.service.SubmissionService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class SubmissionResultListener
{

	private static final Logger log = LoggerFactory.getLogger(SubmissionResultListener.class);

	private final SubmissionService service;
	private final ObjectMapper mapper;

	public SubmissionResultListener(SubmissionService service, ObjectMapper mapper)
	{
		this.service = service;
		this.mapper = mapper;
	}

	@KafkaListener(topics = Topics.SUBMISSION_RESULT, groupId = "orchestrator")
	public void onMessage(String message)
	{
		SubmissionResultEvent event = parse(message);
		try
		{
			service.onSubmissionResult(event);
		}
		catch(DataIntegrityViolationException e)
		{
			if(service.isResultAlreadyHandled(event))
			{
				log.info("Result event {} already handled, skipping", event.eventId());
				return;
			}
			throw e;
		}
	}

	private SubmissionResultEvent parse(String message)
	{
		try
		{
			return mapper.readValue(message, SubmissionResultEvent.class);
		}
		catch(JsonProcessingException e)
		{
			throw new IllegalArgumentException("Unreadable submission.result message: " + message, e);
		}
	}
}