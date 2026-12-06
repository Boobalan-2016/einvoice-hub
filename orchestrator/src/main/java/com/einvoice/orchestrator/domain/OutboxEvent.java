package com.einvoice.orchestrator.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "outbox_event")
public class OutboxEvent
{

	@Id
	@Column(columnDefinition = "CHAR(36)")
	private String id;

	@Column(name = "aggregate_id", columnDefinition = "CHAR(36)", nullable = false)
	private String aggregateId;

	@Column(nullable = false)
	private String topic;

	@Column(name = "event_key", nullable = false)
	private String eventKey;

	@JdbcTypeCode(SqlTypes.JSON)
	@Column(nullable = false)
	private String payload;

	// set by the database default, so never written by Hibernate
	@Column(name = "created_at", insertable = false, updatable = false)
	private LocalDateTime createdAt;

	@Column(name = "published_at")
	private LocalDateTime publishedAt;

	protected OutboxEvent()
	{
	}

	public OutboxEvent(String id, String aggregateId, String topic, String eventKey, String payload)
	{
		this.id = id;
		this.aggregateId = aggregateId;
		this.topic = topic;
		this.eventKey = eventKey;
		this.payload = payload;
	}

	public void markPublished()
	{
		this.publishedAt = LocalDateTime.now();
	}

	public String getId()
	{
		return id;
	}

	public String getTopic()
	{
		return topic;
	}

	public String getEventKey()
	{
		return eventKey;
	}

	public String getPayload()
	{
		return payload;
	}
}
