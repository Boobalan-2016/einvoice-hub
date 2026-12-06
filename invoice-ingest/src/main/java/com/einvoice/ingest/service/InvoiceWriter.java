package com.einvoice.ingest.service;

import com.einvoice.ingest.api.CreateInvoiceRequest;
import com.einvoice.ingest.domain.Invoice;
import com.einvoice.ingest.domain.OutboxEvent;
import com.einvoice.ingest.event.InvoiceReceivedEvent;
import com.einvoice.ingest.event.Topics;
import com.einvoice.ingest.repo.InvoiceRepository;
import com.einvoice.ingest.repo.OutboxEventRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class InvoiceWriter
{

	private final InvoiceRepository invoices;
	private final OutboxEventRepository outbox;
	private final ObjectMapper mapper;

	public InvoiceWriter(InvoiceRepository invoices, OutboxEventRepository outbox, ObjectMapper mapper)
	{
		this.invoices = invoices;
		this.outbox = outbox;
		this.mapper = mapper;
	}

	/**
	 * Invoice row + outbox row in ONE transaction. Returns the new invoice id.
	 */
	@Transactional
	public String write(String idempotencyKey, CreateInvoiceRequest req)
	{
		String invoiceId = UUID.randomUUID().toString();
		String country = req.country().toUpperCase();
		String payload = toJson(req);

		// saveAndFlush so a duplicate-key error is thrown here, before the outbox row is added
		invoices.saveAndFlush(new Invoice(invoiceId, idempotencyKey, country,
			req.invoiceNumber(), req.sellerId(), req.buyerId(),
			req.currency().toUpperCase(), req.totalAmount(), payload));

		var event = new InvoiceReceivedEvent(1, UUID.randomUUID().toString(), invoiceId,
			country, req.invoiceNumber(), payload, Instant.now());
		outbox.save(new OutboxEvent(event.eventId(), invoiceId, Topics.INVOICE_RECEIVED,
			invoiceId, toJson(event)));

		return invoiceId;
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