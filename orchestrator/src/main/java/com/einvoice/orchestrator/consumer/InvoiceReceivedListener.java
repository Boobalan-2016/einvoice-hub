package com.einvoice.orchestrator.consumer;

import com.einvoice.orchestrator.event.InvoiceReceivedEvent;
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
public class InvoiceReceivedListener
{

	private static final Logger log = LoggerFactory.getLogger(InvoiceReceivedListener.class);

	private final SubmissionService service;
	private final ObjectMapper mapper;

	public InvoiceReceivedListener(SubmissionService service, ObjectMapper mapper)
	{
		this.service = service;
		this.mapper = mapper;
	}

	@KafkaListener(topics = Topics.INVOICE_RECEIVED, groupId = "orchestrator")
	public void onMessage(String message)
	{
		InvoiceReceivedEvent event = parse(message);
		try
		{
			service.onInvoiceReceived(event);
		}
		catch(DataIntegrityViolationException e)
		{
			// Only skip if it really is a duplicate. Any other constraint error must be retried.
			if(service.isAlreadyHandled(event))
			{
				log.info("Event {} for invoice {} already handled, skipping", event.eventId(), event.invoiceId());
				return;
			}
			throw e;
		}
	}

	private InvoiceReceivedEvent parse(String message)
	{
		try
		{
			return mapper.readValue(message, InvoiceReceivedEvent.class);
		}
		catch(JsonProcessingException e)
		{
			throw new IllegalArgumentException("Unreadable invoice.received message: " + message, e);
		}
	}
}