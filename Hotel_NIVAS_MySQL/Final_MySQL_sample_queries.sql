-- 5 sample queries - TEST DATABASE hotel_booking_test
-- Change the example dates / guest_id only where noted.

USE hotel_booking_test;

-- Query 1: Double type free room for a date range
-- Example range: 2026-11-10 to 2026-11-13. With seed data, Room 201 is booked in this range, so only Room 102 should return.
SELECT r.room_id, r.room_number, r.floor_no, rt.type_name, rt.base_price, rs.status_name
FROM ROOM r
JOIN ROOM_TYPE rt ON r.room_type_id = rt.room_type_id
JOIN ROOM_STATUS rs ON r.status_id = rs.status_id
WHERE rt.type_name = 'Double'
AND rs.status_name = 'Available'
AND NOT EXISTS (
    SELECT 1 FROM BOOKING b
    WHERE b.room_id = r.room_id
    AND b.status <> 'CANCELLED'
    AND '2026-11-10' < b.check_out
    AND '2026-11-13' > b.check_in
)
ORDER BY r.room_number;

-- Query 2: One guest's all bookings with total amount
-- Guest 1, Booking 1 total should be 14800.00 = (3 nights x 4500.00) + (2 x 650.00 Breakfast)
SELECT g.guest_id, g.name AS guest_name, b.booking_id, b.check_in, b.check_out,
    DATEDIFF(b.check_out, b.check_in) AS nights, b.nightly_rate, b.status,
    (DATEDIFF(b.check_out, b.check_in) * b.nightly_rate + COALESCE(SUM(bs.quantity * bs.unit_price), 0)) AS total_amount
FROM GUEST g
JOIN BOOKING b ON b.guest_id = g.guest_id
LEFT JOIN BOOKING_SERVICE bs ON bs.booking_id = b.booking_id
WHERE g.guest_id = 1
GROUP BY g.guest_id, g.name, b.booking_id, b.check_in, b.check_out, b.nightly_rate, b.status
ORDER BY b.check_in;

-- Query 3: Total payment on one date, grouped by method
-- Example date: 2026-11-05. With seed data, Cash total should be 5000.00.
SELECT payment_date, method, COUNT(*) AS payment_count, SUM(amount) AS total_amount
FROM PAYMENT
WHERE payment_date = '2026-11-05'
AND status = 'COMPLETED'
GROUP BY payment_date, method
ORDER BY total_amount DESC;

-- Query 4: Floor 2 OR Deluxe type, OPEN or IN_PROGRESS maintenance
SELECT m.maintenance_id, r.room_number, r.floor_no, rt.type_name, m.issue_description, m.reported_date, m.status
FROM MAINTENANCE m
JOIN ROOM r ON m.room_id = r.room_id
JOIN ROOM_TYPE rt ON r.room_type_id = rt.room_type_id
WHERE (r.floor_no = 2 OR rt.type_name = 'Deluxe')
AND m.status IN ('OPEN', 'IN_PROGRESS')
ORDER BY m.reported_date;

-- Query 5A: Daily occupancy percentage on one date
-- Example date: 2026-11-11. With seed data, 1 occupied of 5 rooms = 20.00%.
SELECT '2026-11-11' AS occupancy_date,
    (SELECT COUNT(*) FROM ROOM) AS total_rooms,
    COUNT(DISTINCT b.room_id) AS occupied_rooms,
    (COUNT(DISTINCT b.room_id) * 100.0 / (SELECT COUNT(*) FROM ROOM)) AS occupancy_percentage
FROM BOOKING b
WHERE b.status <> 'CANCELLED'
AND '2026-11-11' >= b.check_in
AND '2026-11-11' < b.check_out;

-- Query 5B: Outstanding balance for non-cancelled bookings
-- Booking 1: total 14800.00, paid 5000.00, outstanding 9800.00.
SELECT b.booking_id, g.name AS guest_name, b.check_in, b.check_out,
    (DATEDIFF(b.check_out, b.check_in) * b.nightly_rate + COALESCE((SELECT SUM(bs.quantity * bs.unit_price) FROM BOOKING_SERVICE bs WHERE bs.booking_id = b.booking_id), 0)) AS total_amount,
    COALESCE((SELECT SUM(p.amount) FROM PAYMENT p WHERE p.booking_id = b.booking_id AND p.status = 'COMPLETED'), 0) AS paid_amount,
    ((DATEDIFF(b.check_out, b.check_in) * b.nightly_rate + COALESCE((SELECT SUM(bs.quantity * bs.unit_price) FROM BOOKING_SERVICE bs WHERE bs.booking_id = b.booking_id), 0)) - COALESCE((SELECT SUM(p.amount) FROM PAYMENT p WHERE p.booking_id = b.booking_id AND p.status = 'COMPLETED'), 0)) AS outstanding_balance
FROM BOOKING b
JOIN GUEST g ON b.guest_id = g.guest_id
WHERE b.status <> 'CANCELLED'
ORDER BY b.booking_id;
