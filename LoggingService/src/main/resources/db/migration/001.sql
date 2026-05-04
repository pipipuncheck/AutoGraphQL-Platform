CREATE TABLE metadata_logs (
                               id BIGSERIAL PRIMARY KEY,
                               source_id VARCHAR(255) NOT NULL,
                               status VARCHAR(50) NOT NULL,
                               time TIMESTAMP
);