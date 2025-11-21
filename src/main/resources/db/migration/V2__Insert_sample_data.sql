INSERT INTO guests (first_name, last_name, email, phone) VALUES
('John', 'Doe', 'john.doe@email.com', '+1-555-0101'),
('Jane', 'Smith', 'jane.smith@email.com', '+1-555-0102'),
('Michael', 'Johnson', 'michael.johnson@email.com', '+1-555-0103'),
('Sarah', 'Williams', 'sarah.williams@email.com', '+1-555-0104'),
('Robert', 'Brown', 'robert.brown@email.com', '+1-555-0105');

INSERT INTO bookings (property_id, guest_id, start_date, end_date, status) VALUES
(101, 1, '2024-12-10', '2024-12-15', 'ACTIVE'),
(101, 2, '2024-12-20', '2024-12-25', 'ACTIVE'),
(102, 3, '2024-12-05', '2024-12-10', 'ACTIVE'),
(102, 4, '2024-12-18', '2024-12-22', 'ACTIVE'),
(103, 5, '2024-12-01', '2024-12-08', 'CANCELED'),
(103, 1, '2025-01-05', '2025-01-12', 'ACTIVE');

INSERT INTO blocks (property_id, start_date, end_date, reason) VALUES
(101, '2024-12-26', '2024-12-31', 'Property maintenance'),
(102, '2024-12-23', '2024-12-24', 'Owner personal use'),
(103, '2024-12-09', '2024-12-14', 'Repainting and renovations');