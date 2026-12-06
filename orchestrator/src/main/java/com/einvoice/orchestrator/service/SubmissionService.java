package com.einvoice.orchestrator.service;

import com.einvoice.orchestrator.domain.OutboxEvent;
import com.einvoice.orchestrator.domain.ProcessedEvent;
import com.einvoice.orchestrator.domain.Submission;
import com.einvoice.orchestrator.event.InvoiceReceivedEvent;
import com.einvoice.orchestrator.event.SubmissionRequestedEvent;
import com.einvoice.orchestrator.event.Topics;
import com.einvoice.orchestrator.exception.SubmissionNotFoundException;
import com.einvoice.orchestrator.repo.OutboxEventRepository;
import com.einvoice.orchestrator.repo.ProcessedEventRepository;
import com.einvoice.orchestrator.repo.SubmissionRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.einvoice.orchestrator.event.SubmissionResultEvent;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SubmissionService
{
	private static final Logger log = LoggerFactory.getLogger(SubmissionService.class);

	private final int maxAttempts;
	private final SubmissionRepository submissions;
	private final ProcessedEventRepository processedEvents;
	private final OutboxEventRepository outbox;
	private final ObjectMapper mapper;

	public SubmissionService(SubmissionRepository submissions,
		ProcessedEventRepository processedEvents,
		OutboxEventRepository outbox,
		ObjectMapper mapper,
		@Value("${orchestrator.max-attempts:3}") int maxAttempts)
	{
		this.submissions = submissions;
		this.processedEvents = processedEvents;
		this.outbox = outbox;
		this.mapper = mapper;
		this.maxAttempts = maxAttempts;
	}

	/**
	 * Throws DataIntegrityViolationException if this event (or this invoice) was already handled.
	 * The caller (the Kafka listener) catches that and treats it as "already done".
	 */
	@Transactional
	public void onInvoiceReceived(InvoiceReceivedEvent event)
	{
		// 1. Dedupe first. A duplicate event fails right here.
		processedEvents.saveAndFlush(new ProcessedEvent(event.eventId(), Topics.INVOICE_RECEIVED));

		// 2. Create the submission and move it to SUBMISSION_REQUESTED.
		Submission submission = Submission.create(
			event.invoiceId(), event.country(), event.invoiceNumber(), event.payload());
		submission.requestSubmission();
		submissions.save(submission);

		// 3. Ask the adapter to submit it, via the outbox.
		queueSubmissionRequest(submission);
	}

	private void queueSubmissionRequest(Submission s)
	{
		var request = new SubmissionRequestedEvent(
			1, UUID.randomUUID().toString(), s.getId(), s.getInvoiceId(),
			s.getCountry(), s.getInvoiceNumber(), s.getAttempts(), s.getPayload(), Instant.now());

		// Key = invoiceId, so all events for one invoice stay ordered in one partition.
		outbox.save(new OutboxEvent(request.eventId(), s.getId(),
			Topics.SUBMISSION_REQUESTED, s.getInvoiceId(), toJson(request)));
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

	@Transactional(readOnly = true)
	public boolean isAlreadyHandled(InvoiceReceivedEvent event)
	{
		return processedEvents.existsById(event.eventId())
			|| submissions.findByInvoiceId(event.invoiceId()).isPresent();
	}

	@Transactional
	public void onSubmissionResult(SubmissionResultEvent event)
	{
		processedEvents.saveAndFlush(new ProcessedEvent(event.eventId(), Topics.SUBMISSION_RESULT));

		Submission submission = submissions.findById(event.submissionId())
			.orElseThrow(() -> new IllegalStateException(
				"Result for unknown submission " + event.submissionId()));

		if(submission.getStatus().isTerminal())
		{
			log.info("Submission {} already {}, ignoring result {}",
				submission.getId(), submission.getStatus(), event.outcome());
			return;
		}

		switch(event.outcome())
		{
			case ACCEPTED -> submission.accept(event.authorityReference());
			case REJECTED -> submission.reject(event.reason());
			case TEMPORARY_FAILURE ->
			{
				if(submission.getAttempts() < maxAttempts)
				{
					submission.requestSubmission();      // attempts + 1
					queueSubmissionRequest(submission);  // goes out through the outbox again
				}
				else
				{
					submission.fail("Gave up after " + submission.getAttempts()
						+ " attempts: " + event.reason());
				}
			}
		}
	}

	@Transactional(readOnly = true)
	public boolean isResultAlreadyHandled(SubmissionResultEvent event)
	{
		return processedEvents.existsById(event.eventId());
	}

	@Transactional(readOnly = true)
	public Submission getByInvoiceId(String invoiceId)
	{
		return submissions.findByInvoiceId(invoiceId)
			.orElseThrow(() -> new SubmissionNotFoundException(invoiceId));
	}
}