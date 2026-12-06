package com.einvoice.ingest.api;

import com.einvoice.ingest.service.InvoiceService;

import jakarta.validation.Valid;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/invoices")
public class InvoiceController
{

	private final InvoiceService service;

	public InvoiceController(InvoiceService service)
	{
		this.service = service;
	}

	@PostMapping
	public ResponseEntity<Map<String, String>> create(
		@RequestHeader("Idempotency-Key") String idempotencyKey,
		@Valid @RequestBody CreateInvoiceRequest request)
	{

		var result = service.accept(idempotencyKey, request);
		HttpStatus status = result.created() ? HttpStatus.ACCEPTED : HttpStatus.OK;
		return ResponseEntity.status(status)
			.body(Map.of("invoiceId", result.invoiceId(), "status", "RECEIVED"));
	}
}