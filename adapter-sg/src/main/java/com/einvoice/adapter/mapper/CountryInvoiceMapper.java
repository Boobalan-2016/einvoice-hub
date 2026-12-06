package com.einvoice.adapter.mapper;

public interface CountryInvoiceMapper
{

	String countryCode();

	/**
	 * Builds the country-specific document, or throws InvoiceMappingException.
	 */
	String toDocument(CanonicalInvoice invoice);
}