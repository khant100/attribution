package com.example.attribution;

import com.example.attribution.model.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AttributionControllerTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void testApiEndpoint() {
        AttributionRequest req = new AttributionRequest();
        req.setRequestId("ATTR-2001");
        req.setPortfolioId("PF-2201");
        req.setValuationDate("2026-06-14");
        req.setCurrency("USD");
        req.setRequestedBy("advisor02");
        req.setGroups(List.of(
                new GroupInput("Equity", 60, 1.5, null),
                new GroupInput("FixedIncome", 30, 0.4, null),
                new GroupInput("Cash", 10, null, 0.05)
        ));

        ResponseEntity<AttributionResponse> response =
                restTemplate.postForEntity("/api/performance/attribution", req, AttributionResponse.class);

        assertEquals("VALID", response.getBody().getStatus());
        assertTrue(response.getBody().getTotalContributionPct() > 0);
    }
}
