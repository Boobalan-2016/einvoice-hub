package com.einvoice.orchestrator.repo;

import com.einvoice.orchestrator.domain.Submission;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SubmissionRepository extends JpaRepository<Submission, String>
{

	Optional<Submission> findByInvoiceId(String invoiceId);
}