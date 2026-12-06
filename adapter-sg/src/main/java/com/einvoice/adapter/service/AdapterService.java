package com.einvoice.adapter.service;

import com.einvoice.adapter.client.AuthorityClient;
import com.einvoice.adapter.client.AuthorityResponse;
import com.einvoice.adapter.client.ResilientAuthorityClient;
import com.einvoice.adapter.event.SubmissionRequestedEvent;
import com.einvoice.adapter.exception.AuthorityUnavailableException;
import com.einvoice.adapter.exception.InvoiceMappingException;
import com.einvoice.adapter.mapper.CanonicalInvoice;
import com.einvoice.adapter.mapper.CountryInvoiceMapper;
import com.einvoice.adapter.repo.ProcessedEventRepository;
import com.einvoice.adapter.repo.SubmissionLogRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class AdapterService
{

	private static final Logger log = LoggerFactory.getLogger(AdapterService.class);

	private final Map<String, CountryInvoiceMapper> mappers;
	private final ObjectMapper objectMapper;
	private final ProcessedEventRepository processedEvents;
	private final SubmissionLogRepository logs;
	private final ResultRecorder recorder;
	private final ResilientAuthorityClient client;

	public AdapterService(List<CountryInvoiceMapper> mapperList, ResilientAuthorityClient client,
		ObjectMapper objectMapper, ProcessedEventRepository processedEvents,
		SubmissionLogRepository logs, ResultRecorder recorder)
	{
		this.mappers = mapperList.stream()
			.collect(Collectors.toMap(CountryInvoiceMapper::countryCode, Function.identity()));
		this.client = client;
		this.objectMapper = objectMapper;
		this.processedEvents = processedEvents;
		this.logs = logs;
		this.recorder = recorder;
	}

	public void handle(SubmissionRequestedEvent event)
	{
		if(isAlreadyHandled(event))
		{
			log.info("Submission {} attempt {} already handled, skipping",
				event.submissionId(), event.attempt());
			return;
		}

		String document = null;
		SubmissionOutcome outcome;
		try
		{
			CanonicalInvoice invoice = parse(event.payload());
			CountryInvoiceMapper mapper = mappers.get(event.country());
			if(mapper == null)
			{
				throw new InvoiceMappingException("Unsupported country " + event.country());
			}
			document = mapper.toDocument(invoice);
			outcome = submit(document, event);
		}
		catch(InvoiceMappingException e)
		{
			outcome = SubmissionOutcome.rejected(e.getMessage()); // permanent: authority never called
		}

		// Audit what we actually sent. If mapping failed there is no document, so keep the input.
		String requestBody = document != null ? document : event.payload();
		recorder.record(event, requestBody, outcome);
	}

	public boolean isAlreadyHandled(SubmissionRequestedEvent event)
	{
		return processedEvents.existsById(event.eventId())
			|| logs.findBySubmissionIdAndAttempt(event.submissionId(), event.attempt()).isPresent();
	}

	private SubmissionOutcome submit(String document, SubmissionRequestedEvent event)
	{
		try
		{
			AuthorityResponse response = client.submit(document, event.submissionId());
			return new SubmissionOutcome(response.outcome(), response.httpStatus(),
				response.reference(), response.message());
		}
		catch(AuthorityUnavailableException e)
		{
			return SubmissionOutcome.temporaryFailure(e.getMessage());
		}
	}

	private CanonicalInvoice parse(String payload)
	{
		try
		{
			return objectMapper.readValue(payload, CanonicalInvoice.class);
		}
		catch(JsonProcessingException e)
		{
			throw new InvoiceMappingException("Unreadable invoice payload: " + e.getOriginalMessage());
		}
	}
}