-- Final MySQL schema - TEST DATABASE ONLY
-- MySQL 8.0.46 / Workbench 8.0.47
-- Do NOT run this on live hotel_booking_db until the final report is ready.
-- This file creates a fresh test database: hotel_booking_test

CREATE DATABASE IF NOT EXISTS hotel_booking_test;
USE hotel_booking_test;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS MAINTENANCE;
DROP TABLE IF EXISTS HOUSEKEEPING_TASK;
DROP TABLE IF EXISTS BOOKING_SERVICE;
DROP TABLE IF EXISTS SERVICE;
DROP TABLE IF EXISTS PAYMENT;
DROP TABLE IF EXISTS BOOKING;
DROP TABLE IF EXISTS ROOM;
DROP TABLE IF EXISTS ROOM_STATUS;
DROP TABLE IF EXISTS ROOM_TYPE;
DROP TABLE IF EXISTS GUEST;
DROP TABLE IF EXISTS STAFF;
DROP TABLE IF EXISTS `ROLE`;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE `ROLE` (
    role_id INT AUTO_INCREMENT PRIMARY KEY,
    role_name VARCHAR(50) NOT NULL UNIQUE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE STAFF (
    staff_id INT AUTO_INCREMENT PRIMARY KEY,
    role_id INT NOT NULL,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    email VARCHAR(100),
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    salary DECIMAL(10, 2) NOT NULL,
    join_date DATE NOT NULL,
    shift VARCHAR(20) NOT NULL,
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    CONSTRAINT fk_staff_role FOREIGN KEY (role_id) REFERENCES `ROLE` (role_id),
    CONSTRAINT chk_staff_salary CHECK (salary > 0),
    CONSTRAINT chk_staff_shift CHECK (shift IN ('Day', 'Night', 'Morning'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE GUEST (
    guest_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    email VARCHAR(100),
    address VARCHAR(255),
    nationality VARCHAR(50),
    id_number VARCHAR(50) NOT NULL UNIQUE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE ROOM_TYPE (
    room_type_id INT AUTO_INCREMENT PRIMARY KEY,
    type_name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255),
    capacity INT NOT NULL,
    base_price DECIMAL(10, 2) NOT NULL,
    CONSTRAINT chk_room_type_capacity CHECK (capacity > 0),
    CONSTRAINT chk_room_type_price CHECK (base_price > 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE ROOM_STATUS (
    status_id INT AUTO_INCREMENT PRIMARY KEY,
    status_name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE ROOM (
    room_id INT AUTO_INCREMENT PRIMARY KEY,
    room_number VARCHAR(20) NOT NULL UNIQUE,
    floor_no INT NOT NULL,
    room_type_id INT NOT NULL,
    status_id INT NOT NULL,
    CONSTRAINT fk_room_type FOREIGN KEY (room_type_id) REFERENCES ROOM_TYPE (room_type_id),
    CONSTRAINT fk_room_status FOREIGN KEY (status_id) REFERENCES ROOM_STATUS (status_id),
    CONSTRAINT chk_room_floor CHECK (floor_no >= 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE BOOKING (
    booking_id INT AUTO_INCREMENT PRIMARY KEY,
    guest_id INT NOT NULL,
    room_id INT NOT NULL,
    staff_id INT NOT NULL,
    check_in DATE NOT NULL,
    check_out DATE NOT NULL,
    booking_date DATE NOT NULL DEFAULT (CURRENT_DATE),
    nightly_rate DECIMAL(10, 2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'BOOKED',
    notes VARCHAR(255),
    CONSTRAINT fk_booking_guest FOREIGN KEY (guest_id) REFERENCES GUEST (guest_id),
    CONSTRAINT fk_booking_room FOREIGN KEY (room_id) REFERENCES ROOM (room_id),
    CONSTRAINT fk_booking_staff FOREIGN KEY (staff_id) REFERENCES STAFF (staff_id),
    CONSTRAINT chk_booking_dates CHECK (check_out > check_in),
    CONSTRAINT chk_booking_rate CHECK (nightly_rate > 0),
    CONSTRAINT chk_booking_status CHECK (status IN ('BOOKED', 'CHECKED_IN', 'CHECKED_OUT', 'CANCELLED'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE PAYMENT (
    payment_id INT AUTO_INCREMENT PRIMARY KEY,
    booking_id INT NOT NULL,
    received_by INT NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    payment_date DATE NOT NULL DEFAULT (CURRENT_DATE),
    method VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'COMPLETED',
    CONSTRAINT fk_payment_booking FOREIGN KEY (booking_id) REFERENCES BOOKING (booking_id),
    CONSTRAINT fk_payment_staff FOREIGN KEY (received_by) REFERENCES STAFF (staff_id),
    CONSTRAINT chk_payment_amount CHECK (amount > 0),
    CONSTRAINT chk_payment_method CHECK (method IN ('Cash', 'Card', 'Bkash', 'Bank Transfer')),
    CONSTRAINT chk_payment_status CHECK (status IN ('COMPLETED', 'PENDING', 'REFUNDED'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE SERVICE (
    service_id INT AUTO_INCREMENT PRIMARY KEY,
    service_name VARCHAR(100) NOT NULL UNIQUE,
    unit_price DECIMAL(10, 2) NOT NULL,
    description VARCHAR(255),
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    CONSTRAINT chk_service_price CHECK (unit_price > 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE BOOKING_SERVICE (
    booking_service_id INT AUTO_INCREMENT PRIMARY KEY,
    booking_id INT NOT NULL,
    service_id INT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL,
    service_date DATE NOT NULL DEFAULT (CURRENT_DATE),
    CONSTRAINT fk_bs_booking FOREIGN KEY (booking_id) REFERENCES BOOKING (booking_id),
    CONSTRAINT fk_bs_service FOREIGN KEY (service_id) REFERENCES SERVICE (service_id),
    CONSTRAINT chk_bs_quantity CHECK (quantity > 0),
    CONSTRAINT chk_bs_price CHECK (unit_price > 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE HOUSEKEEPING_TASK (
    task_id INT AUTO_INCREMENT PRIMARY KEY,
    room_id INT NOT NULL,
    staff_id INT NOT NULL,
    task_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    remarks VARCHAR(255),
    CONSTRAINT fk_house_room FOREIGN KEY (room_id) REFERENCES ROOM (room_id),
    CONSTRAINT fk_house_staff FOREIGN KEY (staff_id) REFERENCES STAFF (staff_id),
    CONSTRAINT chk_house_status CHECK (status IN ('PENDING', 'IN_PROGRESS', 'COMPLETED'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE MAINTENANCE (
    maintenance_id INT AUTO_INCREMENT PRIMARY KEY,
    room_id INT NOT NULL,
    reported_by INT NOT NULL,
    issue_description VARCHAR(255) NOT NULL,
    reported_date DATE NOT NULL DEFAULT (CURRENT_DATE),
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    resolved_date DATE,
    CONSTRAINT fk_maint_room FOREIGN KEY (room_id) REFERENCES ROOM (room_id),
    CONSTRAINT fk_maint_staff FOREIGN KEY (reported_by) REFERENCES STAFF (staff_id),
    CONSTRAINT chk_maint_status CHECK (status IN ('OPEN', 'IN_PROGRESS', 'RESOLVED')),
    CONSTRAINT chk_maint_dates CHECK (resolved_date IS NULL OR resolved_date >= reported_date)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DELIMITER $$

CREATE TRIGGER trg_booking_overlap_insert
BEFORE INSERT ON BOOKING
FOR EACH ROW
BEGIN
    IF NEW.status <> 'CANCELLED' AND EXISTS (
        SELECT 1 FROM BOOKING
        WHERE room_id = NEW.room_id
        AND status <> 'CANCELLED'
        AND NEW.check_in < check_out
        AND NEW.check_out > check_in
    ) THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Room already booked for overlapping dates';
    END IF;
END$$

CREATE TRIGGER trg_booking_overlap_update
BEFORE UPDATE ON BOOKING
FOR EACH ROW
BEGIN
    IF NEW.status <> 'CANCELLED' AND EXISTS (
        SELECT 1 FROM BOOKING
        WHERE room_id = NEW.room_id
        AND booking_id <> NEW.booking_id
        AND status <> 'CANCELLED'
        AND NEW.check_in < check_out
        AND NEW.check_out > check_in
    ) THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Room already booked for overlapping dates';
    END IF;
END$$

DELIMITER ;
