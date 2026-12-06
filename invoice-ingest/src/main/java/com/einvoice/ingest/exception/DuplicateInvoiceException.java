package com.einvoice.ingest.exception;

public class DuplicateInvoiceException extends RuntimeException
{

	public DuplicateInvoiceException(String sellerId, String invoiceNumber)
	{
		super("Invoice " + invoiceNumber + " already exists for seller " + sellerId);
	}
}