package com.einvoice.adapter.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.springframework.data.domain.Persistable;

@Entity
@Table(name = "processed_event")
public class ProcessedEvent implements Persistable<String> {

	@Id
	@Column(name = "event_id", columnDefinition = "CHAR(36)")
	private String eventId;

	@Column(nullable = false)
	private String topic;

	protected ProcessedEvent() {}

	public ProcessedEvent(String eventId, String topic) {
		this.eventId = eventId;
		this.topic = topic;
	}

	@Override
	public String getId() { return eventId; }

	// Always an INSERT, never an update. See the note below.
	@Override
	public boolean isNew() { return true; }
}