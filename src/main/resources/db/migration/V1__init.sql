CREATE TABLE users (
                       id BIGSERIAL PRIMARY KEY,
                       username VARCHAR(100) NOT NULL UNIQUE,
                       password VARCHAR(255) NOT NULL,
                       role VARCHAR(20) NOT NULL CHECK (role IN ('ADMIN', 'VIEWER')),
                       created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE monitored_services (
                                    id BIGSERIAL PRIMARY KEY,
                                    name VARCHAR(150) NOT NULL UNIQUE,
                                    health_url VARCHAR(500) NOT NULL,
                                    description VARCHAR(500),
                                    enabled BOOLEAN NOT NULL DEFAULT TRUE,
                                    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
                                    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE health_checks (
                               id BIGSERIAL PRIMARY KEY,
                               service_id BIGINT NOT NULL REFERENCES monitored_services(id) ON DELETE CASCADE,
                               checked_at TIMESTAMP NOT NULL,
                               status VARCHAR(30) NOT NULL,
                               http_status INTEGER,
                               response_time_ms BIGINT,
                               error_message VARCHAR(1000)
);

CREATE INDEX idx_health_checks_service_time ON health_checks (service_id, checked_at);