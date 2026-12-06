package com.einvoice.adapter.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.einvoice.adapter.domain.ProcessedEvent;

public interface ProcessedEventRepository extends JpaRepository<ProcessedEvent, String>
{
}