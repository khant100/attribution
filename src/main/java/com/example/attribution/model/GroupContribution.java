package com.example.attribution.model;

import lombok.Data;

@Data
public class GroupContribution {
    private String groupName;
    private double contributionPct;
    private String pricingMode;

    public GroupContribution(String groupName, double contributionPct, String pricingMode) {
        this.groupName = groupName;
        this.contributionPct = contributionPct;
        this.pricingMode = pricingMode;
    }
// constructors, getters, setters
}
