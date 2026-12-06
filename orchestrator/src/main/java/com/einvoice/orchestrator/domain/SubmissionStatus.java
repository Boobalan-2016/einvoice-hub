package com.einvoice.orchestrator.domain;

public enum SubmissionStatus
{
	RECEIVED,
	SUBMISSION_REQUESTED,
	ACCEPTED,
	REJECTED,
	FAILED;

	public boolean canMoveTo(SubmissionStatus next)
	{
		return switch(this)
		{
			case RECEIVED -> next == SUBMISSION_REQUESTED;
			// SUBMISSION_REQUESTED -> SUBMISSION_REQUESTED is a retry
			case SUBMISSION_REQUESTED -> next == SUBMISSION_REQUESTED
				|| next == ACCEPTED || next == REJECTED || next == FAILED;
			case ACCEPTED, REJECTED, FAILED -> false; // terminal states
		};
	}

	public boolean isTerminal() {
		return this == ACCEPTED || this == REJECTED || this == FAILED;
	}
}