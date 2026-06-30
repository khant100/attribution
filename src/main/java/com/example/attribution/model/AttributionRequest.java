package com.example.attribution.model;

import lombok.Data;

import java.util.List;

@Data
public class AttributionRequest {
    private String requestId;
    private String portfolioId;
    private String valuationDate;
    private List<GroupInput> groups;
    private String currency;
    private String requestedBy;

    // getters and setters
}
