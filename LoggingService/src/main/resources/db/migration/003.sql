CREATE TABLE register_logs (
                               id BIGSERIAL PRIMARY KEY,
                               username VARCHAR(255) NOT NULL,
                               status VARCHAR(50) NOT NULL,
                               time TIMESTAMP
);