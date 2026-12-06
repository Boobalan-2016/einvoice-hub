package com.einvoice.ingest.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public record CreateInvoiceRequest(
	@NotBlank @Size(min = 2, max = 2) String country,
	@NotBlank @Size(max = 64) String invoiceNumber,
	@NotBlank @Size(max = 64) String sellerId,
	@NotBlank @Size(max = 64) String buyerId,
	@NotBlank @Size(min = 3, max = 3) String currency,
	@NotNull @Positive BigDecimal totalAmount,
	@NotEmpty @Valid List<LineItem> lines)
{

	public record LineItem(
		@NotBlank String description,
		@NotNull @Positive BigDecimal quantity,
		@NotNull @PositiveOrZero BigDecimal unitPrice,
		@NotNull @PositiveOrZero BigDecimal taxRate)
	{
	}
}