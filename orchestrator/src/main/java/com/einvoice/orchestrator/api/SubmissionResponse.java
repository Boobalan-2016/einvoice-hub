package com.einvoice.orchestrator.api;

import com.einvoice.orchestrator.domain.Submission;

public record SubmissionResponse(
	String invoiceId,
	String submissionId,
	String country,
	String status,
	int attempts,
	String authorityReference,
	String failureReason)
{

	public static SubmissionResponse from(Submission s)
	{
		return new SubmissionResponse(s.getInvoiceId(), s.getId(), s.getCountry(),
			s.getStatus().name(), s.getAttempts(),
			s.getAuthorityReference(), s.getFailureReason());
	}
}