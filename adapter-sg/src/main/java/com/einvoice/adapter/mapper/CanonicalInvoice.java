package com.einvoice.adapter.mapper;

import java.math.BigDecimal;
import java.util.List;

public record CanonicalInvoice(
	String country,
	String invoiceNumber,
	String sellerId,
	String buyerId,
	String currency,
	BigDecimal totalAmount,
	List<Line> lines)
{

	public record Line(String description, BigDecimal quantity, BigDecimal unitPrice, BigDecimal taxRate)
	{
	}
}