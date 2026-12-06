package com.einvoice.ingest.repo;

import com.einvoice.ingest.domain.Invoice;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InvoiceRepository extends JpaRepository<Invoice, String>
{

	@Query("select i.id from Invoice i where i.idempotencyKey = :key")
	Optional<String> findIdByIdempotencyKey(@Param("key") String key);
}