package com.einvoice.orchestrator.event;

import java.time.Instant;

public record SubmissionRequestedEvent(
	int version,
	String eventId,
	String submissionId,
	String invoiceId,
	String country,
	String invoiceNumber,
	int attempt,
	String payload,
	Instant occurredAt)
{
}