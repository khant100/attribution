package com.example.attribution;

import com.example.attribution.model.*;
import com.example.attribution.service.AttributionService;
import com.example.attribution.repository.AttributionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AttributionServiceTest {

    @Autowired
    private AttributionService service;

    @Autowired
    private AttributionRepository repo;

    @Test
    void testValidScenario() {
        AttributionRequest req = new AttributionRequest();
        req.setRequestId("ATTR-1001");
        req.setPortfolioId("PF-2201");
        req.setValuationDate("2026-06-14");
        req.setCurrency("USD");
        req.setRequestedBy("advisor02");
        req.setGroups(List.of(
                new GroupInput("Equity", 60, 1.5, null),
                new GroupInput("FixedIncome", 30, 0.4, null),
                new GroupInput("Cash", 10, null, 0.05)
        ));

        AttributionResponse res = service.calculate(req);
        assertEquals("VALID", res.getStatus());
        assertTrue(res.getTotalContributionPct() > 0);
        assertFalse(res.isDegraded());
    }


    @Test
    void testInvalidWeightScenario() {
        AttributionRequest req = new AttributionRequest();
        req.setRequestId("ATTR-1002");
        req.setPortfolioId("PF-2202");
        req.setValuationDate("2026-06-14");
        req.setCurrency("USD");
        req.setRequestedBy("advisor02");
        req.setGroups(List.of(
                new GroupInput("Equity", 50, 1.5, null),
                new GroupInput("FixedIncome", 30, 0.4, null)
        ));

        AttributionResponse res = service.calculate(req);
        assertEquals("INVALID_INPUT", res.getStatus());
    }

    @Test
    void testFallbackUsedScenario() {
        AttributionRequest req = new AttributionRequest();
        req.setRequestId("ATTR-1003");
        req.setPortfolioId("PF-2203");
        req.setValuationDate("2026-06-14");
        req.setCurrency("USD");
        req.setRequestedBy("advisor02");
        req.setGroups(List.of(
                new GroupInput("Equity", 60, 1.5, null),
                new GroupInput("Cash", 40, null, 0.05)
        ));

        AttributionResponse res = service.calculate(req);
        assertEquals("VALID", res.getStatus());
        assertTrue(res.getWarnings().contains("Fallback pricing used for Cash"));
    }

    @Test
    void testDegradedScenario() {
        AttributionRequest req = new AttributionRequest();
        req.setRequestId("ATTR-1004");
        req.setPortfolioId("PF-2204");
        req.setValuationDate("2026-06-14");
        req.setCurrency("USD");
        req.setRequestedBy("advisor02");
        req.setGroups(List.of(
                new GroupInput("Equity", 60, 1.5, null),
                new GroupInput("Cash", 40, null, null)
        ));

        AttributionResponse res = service.calculate(req);
        assertEquals("DEGRADED", res.getStatus());
        assertTrue(res.isDegraded());
    }

    @Test
    void testIdempotentRequest() {
        AttributionRequest req = new AttributionRequest();
        req.setRequestId("ATTR-1005");
        req.setPortfolioId("PF-2205");
        req.setValuationDate("2026-06-14");
        req.setCurrency("USD");
        req.setRequestedBy("advisor02");
        req.setGroups(List.of(
                new GroupInput("Equity", 60, 1.5, null),
                new GroupInput("FixedIncome", 40, 0.4, null)
        ));

        AttributionResponse first = service.calculate(req);
        AttributionResponse second = service.calculate(req);

        assertEquals(first.getTotalContributionPct(), second.getTotalContributionPct());
        assertEquals(first.getStatus(), second.getStatus());
    }
}
