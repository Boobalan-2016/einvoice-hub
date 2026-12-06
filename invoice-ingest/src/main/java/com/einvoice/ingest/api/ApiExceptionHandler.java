package com.einvoice.ingest.api;

import com.einvoice.ingest.exception.DuplicateInvoiceException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler
{

	@ExceptionHandler(DuplicateInvoiceException.class)
	ProblemDetail duplicate(DuplicateInvoiceException e)
	{
		return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
	}
}