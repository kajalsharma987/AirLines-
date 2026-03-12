USE flight_booking_db;

INSERT INTO admins (username, password)
SELECT 'admin', 'admin123'
WHERE NOT EXISTS (
    SELECT 1 FROM admins WHERE username = 'admin'
);

INSERT INTO users (name, email, password)
SELECT 'Kajal Sharma', 'kajal@example.com', '1234'
WHERE NOT EXISTS (
    SELECT 1 FROM users WHERE email = 'kajal@example.com'
);

INSERT INTO users (name, email, password)
SELECT 'Rahul Verma', 'rahul@example.com', '1234'
WHERE NOT EXISTS (
    SELECT 1 FROM users WHERE email = 'rahul@example.com'
);

INSERT INTO flights (airline, source, destination, travel_date, travel_time, price, total_seats, available_seats, status)
SELECT 'IndiGo', 'Delhi', 'Mumbai', '2026-03-20', '10:00:00', 5500, 180, 176, 'Scheduled'
WHERE NOT EXISTS (
    SELECT 1 FROM flights WHERE airline = 'IndiGo' AND source = 'Delhi' AND destination = 'Mumbai' AND travel_date = '2026-03-20'
);

INSERT INTO flights (airline, source, destination, travel_date, travel_time, price, total_seats, available_seats, status)
SELECT 'Air India', 'Delhi', 'Mumbai', '2026-03-20', '18:30:00', 6200, 180, 180, 'Scheduled'
WHERE NOT EXISTS (
    SELECT 1 FROM flights WHERE airline = 'Air India' AND source = 'Delhi' AND destination = 'Mumbai' AND travel_date = '2026-03-20'
);

INSERT INTO flights (airline, source, destination, travel_date, travel_time, price, total_seats, available_seats, status)
SELECT 'Vistara', 'Bengaluru', 'Kolkata', '2026-03-22', '09:15:00', 5900, 160, 160, 'Scheduled'
WHERE NOT EXISTS (
    SELECT 1 FROM flights WHERE airline = 'Vistara' AND source = 'Bengaluru' AND destination = 'Kolkata' AND travel_date = '2026-03-22'
);

INSERT INTO flights (airline, source, destination, travel_date, travel_time, price, total_seats, available_seats, status)
SELECT 'Akasa Air', 'Lucknow', 'Goa', '2026-03-25', '07:45:00', 6800, 150, 150, 'Scheduled'
WHERE NOT EXISTS (
    SELECT 1 FROM flights WHERE airline = 'Akasa Air' AND source = 'Lucknow' AND destination = 'Goa' AND travel_date = '2026-03-25'
);

INSERT INTO flights (airline, source, destination, travel_date, travel_time, price, total_seats, available_seats, status)
SELECT 'SpiceJet', 'Mumbai', 'Delhi', '2026-03-21', '16:10:00', 5300, 180, 180, 'Scheduled'
WHERE NOT EXISTS (
    SELECT 1 FROM flights WHERE airline = 'SpiceJet' AND source = 'Mumbai' AND destination = 'Delhi' AND travel_date = '2026-03-21'
);

INSERT INTO bookings (user_id, flight_id, seat_no, class)
SELECT u.id, f.id, 'S178', 'Economy'
FROM users u
JOIN flights f ON f.airline = 'IndiGo' AND f.source = 'Delhi' AND f.destination = 'Mumbai' AND f.travel_date = '2026-03-20'
WHERE u.email = 'kajal@example.com'
AND NOT EXISTS (
    SELECT 1 FROM bookings b WHERE b.user_id = u.id AND b.flight_id = f.id AND b.seat_no = 'S178'
);

INSERT INTO bookings (user_id, flight_id, seat_no, class)
SELECT u.id, f.id, 'S120', 'Business'
FROM users u
JOIN flights f ON f.airline = 'Vistara' AND f.source = 'Bengaluru' AND f.destination = 'Kolkata' AND f.travel_date = '2026-03-22'
WHERE u.email = 'rahul@example.com'
AND NOT EXISTS (
    SELECT 1 FROM bookings b WHERE b.user_id = u.id AND b.flight_id = f.id AND b.seat_no = 'S120'
);

CREATE TABLE IF NOT EXISTS contact_messages (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(190) NOT NULL,
    phone VARCHAR(40) NOT NULL,
    message TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO contact_messages (name, email, phone, message)
SELECT 'Aditi Singh', 'aditi@example.com', '9876543210', 'Need baggage policy details for Delhi to Mumbai route.'
WHERE NOT EXISTS (
    SELECT 1 FROM contact_messages WHERE email = 'aditi@example.com'
);

INSERT INTO contact_messages (name, email, phone, message)
SELECT 'Rohan Das', 'rohan@example.com', '9898989898', 'Please confirm if rescheduling is available after payment.'
WHERE NOT EXISTS (
    SELECT 1 FROM contact_messages WHERE email = 'rohan@example.com'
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
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP NULL DEFAULT NULL
);

ALTER TABLE flight_requests
    ADD COLUMN IF NOT EXISTS resolved_flight_id BIGINT NULL,
    ADD COLUMN IF NOT EXISTS resolved_at TIMESTAMP NULL DEFAULT NULL;

INSERT INTO flight_requests (source, destination, travel_date, requested_by_name, requested_by_email, status)
SELECT 'Jaipur', 'Goa', '2026-03-28', 'Kajal Sharma', 'kajal@example.com', 'Pending'
WHERE NOT EXISTS (
    SELECT 1 FROM flight_requests WHERE source = 'Jaipur' AND destination = 'Goa' AND travel_date = '2026-03-28' AND requested_by_email = 'kajal@example.com'
);
