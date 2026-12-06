package com.einvoice.ingest.service;

import com.einvoice.ingest.api.CreateInvoiceRequest;
import com.einvoice.ingest.repo.InvoiceRepository;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import com.einvoice.ingest.exception.DuplicateInvoiceException;

@Service
public class InvoiceService
{

	public record Result(String invoiceId, boolean created)
	{
	}


	private final InvoiceRepository invoices;
	private final InvoiceWriter writer;

	public InvoiceService(InvoiceRepository invoices, InvoiceWriter writer)
	{
		this.invoices = invoices;
		this.writer = writer;
	}

	// Deliberately NOT @Transactional: the transaction lives inside InvoiceWriter.
	public Result accept(String idempotencyKey, CreateInvoiceRequest req)
	{
		var existing = invoices.findIdByIdempotencyKey(idempotencyKey);
		if(existing.isPresent())
		{
			return new Result(existing.get(), false); // plain retry: return the original
		}
		try
		{
			return new Result(writer.write(idempotencyKey, req), true);
		}
		catch(DataIntegrityViolationException e)
		{
			// A unique index rejected the insert. Look again to see which one.
			return invoices.findIdByIdempotencyKey(idempotencyKey)
				.map(id -> new Result(id, false))   // two identical requests raced: same invoice
				.orElseThrow(() -> new DuplicateInvoiceException(req.sellerId(), req.invoiceNumber())); // different request, same invoice number
		}
	}
}