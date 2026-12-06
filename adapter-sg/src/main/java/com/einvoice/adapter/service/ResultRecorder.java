package com.einvoice.adapter.service;

import com.einvoice.adapter.domain.OutboxEvent;
import com.einvoice.adapter.domain.ProcessedEvent;
import com.einvoice.adapter.domain.SubmissionLog;
import com.einvoice.adapter.event.SubmissionRequestedEvent;
import com.einvoice.adapter.event.SubmissionResultEvent;
import com.einvoice.adapter.event.Topics;
import com.einvoice.adapter.repo.OutboxEventRepository;
import com.einvoice.adapter.repo.ProcessedEventRepository;
import com.einvoice.adapter.repo.SubmissionLogRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ResultRecorder
{

	private static final int MAX_MESSAGE = 500;

	private final ProcessedEventRepository processedEvents;
	private final SubmissionLogRepository logs;
	private final OutboxEventRepository outbox;
	private final ObjectMapper mapper;

	public ResultRecorder(ProcessedEventRepository processedEvents, SubmissionLogRepository logs,
		OutboxEventRepository outbox, ObjectMapper mapper)
	{
		this.processedEvents = processedEvents;
		this.logs = logs;
		this.outbox = outbox;
		this.mapper = mapper;
	}

	/**
	 * Processed marker + audit row + result outbox row, all or nothing.
	 */
	@Transactional
	public void record(SubmissionRequestedEvent event, String requestBody, SubmissionOutcome outcome)
	{
		processedEvents.saveAndFlush(new ProcessedEvent(event.eventId(), Topics.SUBMISSION_REQUESTED));

		String message = truncate(outcome.message());
		logs.save(new SubmissionLog(event.submissionId(), event.invoiceId(), event.attempt(),
			outcome.outcome(), outcome.httpStatus(), outcome.reference(), message, requestBody));

		var result = new SubmissionResultEvent(1, UUID.randomUUID().toString(), event.submissionId(),
			event.invoiceId(), outcome.outcome(), outcome.reference(), message, Instant.now());
		outbox.save(new OutboxEvent(result.eventId(), event.submissionId(),
			Topics.SUBMISSION_RESULT, event.invoiceId(), toJson(result)));
	}

	private String truncate(String text)
	{
		if(text == null)
		{
			return null;
		}
		return text.length() <= MAX_MESSAGE ? text : text.substring(0, MAX_MESSAGE);
	}

	private String toJson(Object value)
	{
		try
		{
			return mapper.writeValueAsString(value);
		}
		catch(JsonProcessingException e)
		{
			throw new IllegalStateException("Cannot serialise " + value.getClass().getSimpleName(), e);
		}
	}
}