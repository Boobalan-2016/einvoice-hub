package com.einvoice.orchestrator.repo;

import com.einvoice.orchestrator.domain.ProcessedEvent;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcessedEventRepository extends JpaRepository<ProcessedEvent, String>
{
}