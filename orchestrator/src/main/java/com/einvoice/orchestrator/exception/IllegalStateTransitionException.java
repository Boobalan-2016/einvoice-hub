package com.einvoice.orchestrator.exception;

import com.einvoice.orchestrator.domain.SubmissionStatus;

public class IllegalStateTransitionException extends RuntimeException
{

	public IllegalStateTransitionException(String submissionId, SubmissionStatus from, SubmissionStatus to)
	{
		super("Submission " + submissionId + " cannot move from " + from + " to " + to);
	}
}