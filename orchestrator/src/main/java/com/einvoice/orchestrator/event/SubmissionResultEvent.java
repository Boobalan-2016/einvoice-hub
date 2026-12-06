package com.einvoice.orchestrator.event;

import java.time.Instant;

public record SubmissionResultEvent(
	int version,
	String eventId,
	String submissionId,
	String invoiceId,
	Outcome outcome,
	String authorityReference,
	String reason,
	Instant occurredAt)
{

	public enum Outcome
	{
		ACCEPTED,           // authority accepted the invoice
		REJECTED,           // authority refused it permanently (bad data). Do not retry.
		TEMPORARY_FAILURE   // timeout or 5xx. Safe to retry.
	}
}