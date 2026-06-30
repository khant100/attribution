package com.example.attribution.service;

import com.example.attribution.model.*;
import com.example.attribution.entity.AttributionRecord;
import com.example.attribution.repository.AttributionRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

@Service
public class AttributionService {

    private final AttributionRepository repo;

    public AttributionService(AttributionRepository repo) {
        this.repo = repo;
    }

    public AttributionResponse calculate(AttributionRequest req) {
        // Idempotency check
        Optional<AttributionRecord> existing = repo.findByRequestId(req.getRequestId());
        if (existing.isPresent()) {
            AttributionResponse cached = new AttributionResponse();
            cached.setRequestId(req.getRequestId());
            cached.setPortfolioId(existing.get().getPortfolioId());
            cached.setValuationDate(existing.get().getValuationDate());
            cached.setTotalContributionPct(existing.get().getTotalContributionPct());
            cached.setStatus(existing.get().getStatus());
            cached.setProcessedAt(Instant.now());
            return cached;
        }

        double totalWeight = req.getGroups().stream().mapToDouble(GroupInput::getWeightPct).sum();
        if (totalWeight < 99 || totalWeight > 101) {
            return invalidResponse(req, "INVALID_INPUT", "Total weight out of range");
        }

        // Sort groups by weight descending for deterministic ordering
        req.getGroups().sort((g1, g2) -> Double.compare(g2.getWeightPct(), g1.getWeightPct()));

        // Edge case: empty groups
        if (req.getGroups().isEmpty()) {
            return invalidResponse(req, "INVALID_INPUT", "No groups provided");
        }


        List<GroupContribution> contributions = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        boolean degraded = false;
        boolean reviewRequired = false;

        double totalContribution = 0;
        int missingGroups = 0;

        for (GroupInput g : req.getGroups()) {
            double contribution;
            String mode;

            if (g.getReturnPct() != null) {
                contribution = g.getWeightPct() * g.getReturnPct() / 100;
                mode = "PRIMARY";
            } else if (g.getFallbackReturnPct() != null) {
                contribution = g.getWeightPct() * g.getFallbackReturnPct() / 100;
                mode = "FALLBACK_USED";
                warnings.add("Fallback pricing used for " + g.getGroupName());
            } else {
                degraded = true;
                missingGroups++;
                contribution = 0;
                mode = "MISSING";
            }

            contributions.add(new GroupContribution(g.getGroupName(), contribution, mode));
            totalContribution += contribution;
        }

        String status;
        if (missingGroups == 0) status = "VALID";
        else if (missingGroups == 1) status = "DEGRADED";
        else status = "REVIEW_REQUIRED";

        AttributionResponse res = new AttributionResponse();
        res.setRequestId(req.getRequestId());
        res.setPortfolioId(req.getPortfolioId());
        res.setValuationDate(req.getValuationDate());
        res.setTotalContributionPct(totalContribution);
        res.setGroupContributions(contributions);
        res.setStatus(status);
        res.setDegraded(degraded);
        res.setWarnings(warnings);
        res.setProcessedAt(Instant.now());

        // Save record for idempotency
        AttributionRecord record = new AttributionRecord();
        record.setRequestId(req.getRequestId());
        record.setPortfolioId(req.getPortfolioId());
        record.setValuationDate(req.getValuationDate());
        record.setTotalContributionPct(totalContribution);
        record.setStatus(status);
        repo.save(record);

        return res;
    }

    private AttributionResponse invalidResponse(AttributionRequest req, String status, String reason) {
        AttributionResponse res = new AttributionResponse();
        res.setRequestId(req.getRequestId());
        res.setPortfolioId(req.getPortfolioId());
        res.setValuationDate(req.getValuationDate());
        res.setStatus(status);
        res.setWarnings(List.of(reason));
        res.setProcessedAt(Instant.now());
        return res;
    }
}