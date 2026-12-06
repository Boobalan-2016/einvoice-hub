package com.einvoice.adapter.service;

import com.einvoice.adapter.event.SubmissionResultEvent.Outcome;

public record SubmissionOutcome(Outcome outcome, Integer httpStatus, String reference, String message)
{

	public static SubmissionOutcome rejected(String message)
	{
		return new SubmissionOutcome(Outcome.REJECTED, null, null, message);
	}

	public static SubmissionOutcome temporaryFailure(String message)
	{
		return new SubmissionOutcome(Outcome.TEMPORARY_FAILURE, null, null, message);
	}
}