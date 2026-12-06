package com.einvoice.adapter.exception;

/**
 * The invoice cannot be mapped. It is permanent, so retrying is pointless.
 */
public class InvoiceMappingException extends RuntimeException
{
	public InvoiceMappingException(String message)
	{
		super(message);
	}
}