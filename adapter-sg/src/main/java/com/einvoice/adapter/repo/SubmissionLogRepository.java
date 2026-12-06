package com.einvoice.adapter.repo;

import com.einvoice.adapter.domain.SubmissionLog;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SubmissionLogRepository extends JpaRepository<SubmissionLog, String>
{

	Optional<SubmissionLog> findBySubmissionIdAndAttempt(String submissionId, int attempt);
}