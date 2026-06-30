package com.example.attribution.model;

import lombok.Data;

@Data
public class GroupContribution {
    private String groupName;
    private double contributionPct;
    private String pricingMode;

    // constructors, getters, setters
}
