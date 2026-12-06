package com.einvoice.orchestrator.exception;

public class SubmissionNotFoundException extends RuntimeException
{

	public SubmissionNotFoundException(String invoiceId)
	{
		super("No submission found for invoice " + invoiceId);
	}
}