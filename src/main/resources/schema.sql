CREATE TABLE attribution_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    request_id VARCHAR(50) NOT NULL,
    portfolio_id VARCHAR(50),
    valuation_date VARCHAR(20),
    total_contribution_pct DOUBLE,
    status VARCHAR(20)
);