package com.einvoice.adapter.domain;

import com.einvoice.adapter.event.SubmissionResultEvent.Outcome;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "submission_log")
public class SubmissionLog
{

	@Id
	@Column(columnDefinition = "CHAR(36)")
	private String id;

	@Column(name = "submission_id", columnDefinition = "CHAR(36)", nullable = false)
	private String submissionId;

	@Column(name = "invoice_id", columnDefinition = "CHAR(36)", nullable = false)
	private String invoiceId;

	@Column(nullable = false)
	private int attempt;

	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.VARCHAR)
	@Column(nullable = false)
	private Outcome outcome;

	@Column(name = "http_status")
	private Integer httpStatus;

	@Column(name = "authority_reference")
	private String authorityReference;

	@Column(name = "error_message", length = 500)
	private String errorMessage;

	@JdbcTypeCode(SqlTypes.LONGVARCHAR)
	@Column(name = "request_body", columnDefinition = "LONGTEXT", nullable = false)
	private String requestBody;

	protected SubmissionLog()
	{
	}

	public SubmissionLog(String submissionId, String invoiceId, int attempt, Outcome outcome,
		Integer httpStatus, String authorityReference,
		String errorMessage, String requestBody)
	{
		this.id = UUID.randomUUID().toString();
		this.submissionId = submissionId;
		this.invoiceId = invoiceId;
		this.attempt = attempt;
		this.outcome = outcome;
		this.httpStatus = httpStatus;
		this.authorityReference = authorityReference;
		this.errorMessage = errorMessage;
		this.requestBody = requestBody;
	}

	public String getId()
	{
		return id;
	}

	public Outcome getOutcome()
	{
		return outcome;
	}
}