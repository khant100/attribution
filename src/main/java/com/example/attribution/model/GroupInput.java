package com.example.attribution.model;

import lombok.Data;

@Data
public class GroupInput {
    private String groupName;
    private double weightPct;
    private Double returnPct;

    public GroupInput(String groupName, double weightPct, Double returnPct, Double fallbackReturnPct) {
        this.groupName = groupName;
        this.weightPct = weightPct;
        this.returnPct = returnPct;
        this.fallbackReturnPct = fallbackReturnPct;
    }

    private Double fallbackReturnPct;



    // getters and setters
}
