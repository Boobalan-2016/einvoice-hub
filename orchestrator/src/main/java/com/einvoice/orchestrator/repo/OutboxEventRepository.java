package com.einvoice.orchestrator.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.einvoice.orchestrator.domain.OutboxEvent;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, String>
{

	@Query(value = """
            SELECT * FROM outbox_event
            WHERE published_at IS NULL
            ORDER BY created_at, id
            LIMIT :limit
            FOR UPDATE
            """, nativeQuery = true)
	List<OutboxEvent> lockUnpublished(@Param("limit") int limit);
}