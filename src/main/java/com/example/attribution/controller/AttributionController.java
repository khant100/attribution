package com.example.attribution.controller;

import com.example.attribution.model.AttributionRequest;
import com.example.attribution.model.AttributionResponse;
import com.example.attribution.service.AttributionService;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/performance")
public class AttributionController {

    private static final Logger log = LoggerFactory.getLogger(AttributionController.class);
    private final AttributionService service;

    public AttributionController(AttributionService service) {
        this.service = service;
    }

    @PostMapping("/attribution")
    @CircuitBreaker(name = "attributionService", fallbackMethod = "fallbackResponse")
    @Retry(name = "attributionService")
    public ResponseEntity<AttributionResponse> calculate(@RequestBody AttributionRequest req) {
        log.info("Received attribution requestId={} portfolioId={}", req.getRequestId(), req.getPortfolioId());
        AttributionResponse res = service.calculate(req);
        log.info("Processed requestId={} status={} totalContribution={}", res.getRequestId(), res.getStatus(), res.getTotalContributionPct());
        return ResponseEntity.ok(res);
    }

    // Fallback for transient failures
    public ResponseEntity<AttributionResponse> fallbackResponse(AttributionRequest req, Throwable t) {
        log.error("Fallback triggered for requestId={} due to {}", req.getRequestId(), t.getMessage());
        AttributionResponse res = new AttributionResponse();
        res.setRequestId(req.getRequestId());
        res.setPortfolioId(req.getPortfolioId());
        res.setValuationDate(req.getValuationDate());
        res.setStatus("FAILED");
        res.setWarnings(java.util.List.of("Service temporarily unavailable"));
        res.setProcessedAt(java.time.Instant.now());
        return ResponseEntity.status(503).body(res);
    }
}
