package com.example.attribution.repository;

import com.example.attribution.entity.AttributionRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AttributionRepository extends JpaRepository<AttributionRecord, Long> {
    Optional<AttributionRecord> findByRequestId(String requestId);
}
