-- Final seed data - TEST DATABASE ONLY
-- Run AFTER Final_MySQL_schema.sql, in hotel_booking_test
-- All amounts are realistic, none start from 1.

USE hotel_booking_test;

INSERT INTO `ROLE` (role_id, role_name) VALUES
(1, 'Admin'),
(2, 'Manager'),
(3, 'Receptionist'),
(4, 'Housekeeping');

INSERT INTO ROOM_STATUS (status_id, status_name, description) VALUES
(1, 'Available', 'Room is ready for booking'),
(2, 'Occupied', 'Room is currently occupied'),
(3, 'Cleaning', 'Room is being cleaned'),
(4, 'Maintenance', 'Room is under maintenance');

INSERT INTO ROOM_TYPE (room_type_id, type_name, description, capacity, base_price) VALUES
(1, 'Single', 'Single bed room for one guest', 1, 2500.00),
(2, 'Double', 'Double bed room for two guests', 2, 4500.00),
(3, 'Deluxe', 'Deluxe room with extra facilities', 4, 8500.00);

INSERT INTO ROOM (room_id, room_number, floor_no, room_type_id, status_id) VALUES
(1, '101', 1, 1, 1),
(2, '102', 1, 2, 1),
(3, '201', 2, 2, 1),
(4, '202', 2, 3, 1),
(5, '203', 2, 3, 3);

INSERT INTO STAFF (staff_id, role_id, name, phone, email, username, password_hash, salary, join_date, shift, is_active) VALUES
(1, 3, 'Tanvir Ahmed', '01712345678', 'tanvir@hotel.com', 'tanvir_reception', '$2a$10$demo_hash_replace_with_bcrypt', 35000.00, '2026-01-15', 'Day', 1);

INSERT INTO GUEST (guest_id, name, phone, email, address, nationality, id_number) VALUES
(1, 'Arif Hossain', '01823456789', 'arif@example.com', 'Dhanmondi, Dhaka', 'Bangladeshi', '9876543210');

INSERT INTO BOOKING (booking_id, guest_id, room_id, staff_id, check_in, check_out, booking_date, nightly_rate, status, notes) VALUES
(1, 1, 3, 1, '2026-11-10', '2026-11-13', '2026-11-05', 4500.00, 'BOOKED', 'Double room, floor 2');

INSERT INTO PAYMENT (payment_id, booking_id, received_by, amount, payment_date, method, status) VALUES
(1, 1, 1, 5000.00, '2026-11-05', 'Cash', 'COMPLETED');

INSERT INTO SERVICE (service_id, service_name, unit_price, description, is_active) VALUES
(1, 'Breakfast', 650.00, 'Morning breakfast for guests', 1);

INSERT INTO BOOKING_SERVICE (booking_service_id, booking_id, service_id, quantity, unit_price, service_date) VALUES
(1, 1, 1, 2, 650.00, '2026-11-11');

INSERT INTO MAINTENANCE (maintenance_id, room_id, reported_by, issue_description, reported_date, status, resolved_date) VALUES
(1, 4, 1, 'Air conditioner not cooling', '2026-11-06', 'OPEN', NULL);

INSERT INTO HOUSEKEEPING_TASK (task_id, room_id, staff_id, task_date, status, remarks) VALUES
(1, 5, 1, '2026-11-06', 'PENDING', 'Clean room 203 after checkout');
