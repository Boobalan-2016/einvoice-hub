package com.einvoice.orchestrator.api;

import com.einvoice.orchestrator.exception.SubmissionNotFoundException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler
{

	@ExceptionHandler(SubmissionNotFoundException.class)
	ProblemDetail notFound(SubmissionNotFoundException e)
	{
		return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
	}
}