package com.example.attribution.model;

import lombok.Data;

import java.time.Instant;
import java.util.List;

@Data
public class AttributionResponse {
    private String requestId;
    private String portfolioId;
    private String valuationDate;
    private double totalContributionPct;
    private List<GroupContribution> groupContributions;
    private String status;
    private boolean degraded;
    private List<String> warnings;
    private Instant processedAt;

    // getters and setters
}
