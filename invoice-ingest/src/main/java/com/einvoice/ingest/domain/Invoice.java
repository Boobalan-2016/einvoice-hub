package com.einvoice.ingest.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "invoice")
public class Invoice
{

	@Id
	@Column(columnDefinition = "CHAR(36)")
	private String id;

	@Column(name = "idempotency_key", nullable = false, updatable = false)
	private String idempotencyKey;

	@Column(columnDefinition = "CHAR(2)", nullable = false)
	private String country;

	@Column(name = "invoice_number", nullable = false)
	private String invoiceNumber;

	@Column(name = "seller_id", nullable = false)
	private String sellerId;

	@Column(name = "buyer_id", nullable = false)
	private String buyerId;

	@Column(columnDefinition = "CHAR(3)", nullable = false)
	private String currency;

	@Column(name = "total_amount", nullable = false, precision = 18, scale = 2)
	private BigDecimal totalAmount;

	@JdbcTypeCode(SqlTypes.JSON)
	@Column(nullable = false)
	private String payload;

	protected Invoice()
	{
	}

	public Invoice(String id, String idempotencyKey, String country, String invoiceNumber,
		String sellerId, String buyerId, String currency,
		BigDecimal totalAmount, String payload)
	{
		this.id = id;
		this.idempotencyKey = idempotencyKey;
		this.country = country;
		this.invoiceNumber = invoiceNumber;
		this.sellerId = sellerId;
		this.buyerId = buyerId;
		this.currency = currency;
		this.totalAmount = totalAmount;
		this.payload = payload;
	}

	public String getId()
	{
		return id;
	}
}