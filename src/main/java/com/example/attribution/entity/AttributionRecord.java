package com.example.attribution.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "attribution_record")
@Data
public class AttributionRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String requestId;
    private String portfolioId;
    private String valuationDate;
    private double totalContributionPct;
    private String status;

    // getters and setters
}
