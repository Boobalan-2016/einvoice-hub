package com.einvoice.orchestrator.api;

import com.einvoice.orchestrator.service.SubmissionService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/submissions")
public class SubmissionController
{

	private final SubmissionService service;

	public SubmissionController(SubmissionService service)
	{
		this.service = service;
	}

	@GetMapping("/{invoiceId}")
	public SubmissionResponse get(@PathVariable String invoiceId)
	{
		return SubmissionResponse.from(service.getByInvoiceId(invoiceId));
	}
}