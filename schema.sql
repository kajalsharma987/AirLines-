CREATE DATABASE IF NOT EXISTS flight_booking_db;
USE flight_booking_db;

CREATE TABLE IF NOT EXISTS contact_messages (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(190) NOT NULL,
    phone VARCHAR(40) NOT NULL,
    message TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS flight_requests (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    source VARCHAR(100) NOT NULL,
    destination VARCHAR(100) NOT NULL,
    travel_date DATE NOT NULL,
    requested_by_name VARCHAR(120) NOT NULL,
    requested_by_email VARCHAR(190) NOT NULL,
    status VARCHAR(40) NOT NULL DEFAULT 'Pending',
    resolved_flight_id BIGINT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    ,
    resolved_at TIMESTAMP NULL DEFAULT NULL
);

ALTER TABLE flight_requests
    ADD COLUMN IF NOT EXISTS resolved_flight_id BIGINT NULL,
    ADD COLUMN IF NOT EXISTS resolved_at TIMESTAMP NULL DEFAULT NULL;
