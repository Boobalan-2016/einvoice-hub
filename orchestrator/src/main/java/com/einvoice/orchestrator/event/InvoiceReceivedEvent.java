package com.einvoice.orchestrator.event;

import java.time.Instant;

public record InvoiceReceivedEvent(
	int version,
	String eventId,
	String invoiceId,
	String country,
	String invoiceNumber,
	String payload,
	Instant occurredAt)
{
}