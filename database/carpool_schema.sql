-- Carpool System Database Schema
-- DBMS: MySQL 8.0.16+
-- Storage engine: InnoDB
--
-- Run this script in MySQL Workbench to create the shared database
-- and all seven tables. It does not delete existing data.

CREATE DATABASE IF NOT EXISTS carpool_db;
USE carpool_db;

-- 1. USERS
CREATE TABLE IF NOT EXISTS users (
    user_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    phone VARCHAR(15) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE
) ENGINE=InnoDB;

-- 2. VEHICLES
CREATE TABLE IF NOT EXISTS vehicles (
    vehicle_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    owner_id BIGINT NOT NULL,
    vehicle_number VARCHAR(20) NOT NULL UNIQUE,
    vehicle_model VARCHAR(100) NOT NULL,
    vehicle_type VARCHAR(50) NOT NULL,
    seating_capacity INT NOT NULL,

    CONSTRAINT fk_vehicles_owner
        FOREIGN KEY (owner_id) REFERENCES users(user_id),

    CONSTRAINT chk_vehicle_seating_capacity
        CHECK (seating_capacity > 0)
) ENGINE=InnoDB;

-- 3. RIDES
CREATE TABLE IF NOT EXISTS rides (
    ride_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    driver_id BIGINT NOT NULL,
    vehicle_id BIGINT NOT NULL,
    source VARCHAR(150) NOT NULL,
    destination VARCHAR(150) NOT NULL,
    departure_date DATE NOT NULL,
    departure_time TIME NOT NULL,
    total_seats INT NOT NULL,
    available_seats INT NOT NULL,
    price_per_seat DECIMAL(10,2) NOT NULL,
    description VARCHAR(500),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_rides_driver
        FOREIGN KEY (driver_id) REFERENCES users(user_id),

    CONSTRAINT fk_rides_vehicle
        FOREIGN KEY (vehicle_id) REFERENCES vehicles(vehicle_id),

    CONSTRAINT chk_rides_total_seats
        CHECK (total_seats > 0),

    CONSTRAINT chk_rides_available_seats
        CHECK (available_seats >= 0 AND available_seats <= total_seats),

    CONSTRAINT chk_rides_price
        CHECK (price_per_seat >= 0),

    CONSTRAINT chk_rides_status
        CHECK (status IN ('ACTIVE', 'CANCELLED', 'COMPLETED'))
) ENGINE=InnoDB;

-- 4. RIDE STOPS
CREATE TABLE IF NOT EXISTS ride_stops (
    stop_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    ride_id BIGINT NOT NULL,
    stop_name VARCHAR(150) NOT NULL,
    stop_order INT NOT NULL,

    CONSTRAINT fk_ride_stops_ride
        FOREIGN KEY (ride_id) REFERENCES rides(ride_id),

    CONSTRAINT uq_ride_stop_order
        UNIQUE (ride_id, stop_order),

    CONSTRAINT chk_ride_stop_order
        CHECK (stop_order > 0)
) ENGINE=InnoDB;

-- 5. BOOKINGS
CREATE TABLE IF NOT EXISTS bookings (
    booking_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    ride_id BIGINT NOT NULL,
    passenger_id BIGINT NOT NULL,
    seats_requested INT NOT NULL,
    booking_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    booking_date DATETIME DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_bookings_ride
        FOREIGN KEY (ride_id) REFERENCES rides(ride_id),

    CONSTRAINT fk_bookings_passenger
        FOREIGN KEY (passenger_id) REFERENCES users(user_id),

    CONSTRAINT uq_booking_passenger_per_ride
        UNIQUE (ride_id, passenger_id),

    CONSTRAINT chk_booking_seats
        CHECK (seats_requested > 0),

    CONSTRAINT chk_booking_status
        CHECK (
            booking_status IN (
                'PENDING',
                'CONFIRMED',
                'REJECTED',
                'CANCELLED',
                'COMPLETED'
            )
        )
) ENGINE=InnoDB;

-- 6. PAYMENTS
CREATE TABLE IF NOT EXISTS payments (
    payment_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    booking_id BIGINT NOT NULL UNIQUE,
    amount DECIMAL(10,2) NOT NULL,
    payment_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    payment_date DATETIME,
    payment_method VARCHAR(30),

    CONSTRAINT fk_payments_booking
        FOREIGN KEY (booking_id) REFERENCES bookings(booking_id),

    CONSTRAINT chk_payment_amount
        CHECK (amount >= 0),

    CONSTRAINT chk_payment_status
        CHECK (
            payment_status IN (
                'PENDING',
                'PAID',
                'FAILED',
                'REFUNDED'
            )
        )
) ENGINE=InnoDB;

-- 7. REVIEWS
CREATE TABLE IF NOT EXISTS reviews (
    review_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    ride_id BIGINT NOT NULL,
    reviewer_id BIGINT NOT NULL,
    reviewee_id BIGINT NOT NULL,
    rating INT NOT NULL,
    comment VARCHAR(500),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_reviews_ride
        FOREIGN KEY (ride_id) REFERENCES rides(ride_id),

    CONSTRAINT fk_reviews_reviewer
        FOREIGN KEY (reviewer_id) REFERENCES users(user_id),

    CONSTRAINT fk_reviews_reviewee
        FOREIGN KEY (reviewee_id) REFERENCES users(user_id),

    CONSTRAINT uq_review_per_ride_pair
        UNIQUE (ride_id, reviewer_id, reviewee_id),

    CONSTRAINT chk_review_rating
        CHECK (rating BETWEEN 1 AND 5),

    CONSTRAINT chk_review_different_users
        CHECK (reviewer_id <> reviewee_id)
) ENGINE=InnoDB;

-- Verify that all seven tables were created.
SHOW TABLES;
