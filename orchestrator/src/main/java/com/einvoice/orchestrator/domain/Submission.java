package com.einvoice.orchestrator.domain;

import com.einvoice.orchestrator.exception.IllegalStateTransitionException;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.LocalDateTime;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "submission")
public class Submission
{

	@Id
	@Column(columnDefinition = "CHAR(36)")
	private String id;

	@Column(name = "invoice_id", columnDefinition = "CHAR(36)", nullable = false, updatable = false)
	private String invoiceId;

	@Column(columnDefinition = "CHAR(2)", nullable = false)
	private String country;

	@Column(name = "invoice_number", nullable = false)
	private String invoiceNumber;

	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.VARCHAR)   // keeps Hibernate from expecting a MySQL ENUM column
	@Column(nullable = false)
	private SubmissionStatus status;

	@Column(nullable = false)
	private int attempts;

	@Column(name = "authority_reference")
	private String authorityReference;

	@Column(name = "failure_reason")
	private String failureReason;

	@JdbcTypeCode(SqlTypes.JSON)
	@Column(nullable = false)
	private String payload;

	@Version
	private Long version;

	@Column(name = "created_at", insertable = false, updatable = false)
	private LocalDateTime createdAt;

	protected Submission()
	{
	}

	public static Submission create(String invoiceId, String country, String invoiceNumber, String payload)
	{
		Submission s = new Submission();
		s.id = UUID.randomUUID().toString();
		s.invoiceId = invoiceId;
		s.country = country;
		s.invoiceNumber = invoiceNumber;
		s.payload = payload;
		s.status = SubmissionStatus.RECEIVED;
		return s;
	}

	/**
	 * First request and every retry.
	 */
	public void requestSubmission()
	{
		moveTo(SubmissionStatus.SUBMISSION_REQUESTED);
		attempts++;
	}

	public void accept(String authorityReference)
	{
		moveTo(SubmissionStatus.ACCEPTED);
		this.authorityReference = authorityReference;
	}

	public void reject(String reason)
	{
		moveTo(SubmissionStatus.REJECTED);
		this.failureReason = reason;
	}

	public void fail(String reason)
	{
		moveTo(SubmissionStatus.FAILED);
		this.failureReason = reason;
	}

	private void moveTo(SubmissionStatus next)
	{
		if(!status.canMoveTo(next))
		{
			throw new IllegalStateTransitionException(id, status, next);
		}
		this.status = next;
	}

	public String getId()
	{
		return id;
	}

	public String getInvoiceId()
	{
		return invoiceId;
	}

	public String getCountry()
	{
		return country;
	}

	public String getInvoiceNumber()
	{
		return invoiceNumber;
	}

	public SubmissionStatus getStatus()
	{
		return status;
	}

	public int getAttempts()
	{
		return attempts;
	}

	public String getPayload()
	{
		return payload;
	}

	public String getAuthorityReference()
	{
		return authorityReference;
	}

	public String getFailureReason()
	{
		return failureReason;
	}
}