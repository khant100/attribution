package com.example.attribution.model;

import lombok.Data;

@Data
public class GroupInput {
    private String groupName;
    private double weightPct;
    private Double returnPct;
    private Double fallbackReturnPct;

    // getters and setters
}
