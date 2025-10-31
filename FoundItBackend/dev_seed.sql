-- Seed data for FoundIt application demo mode
-- This file contains realistic mock data for demonstration purposes

-- Clear existing data (optional, for clean demo)
-- DELETE FROM items;
-- DELETE FROM users;

-- Insert sample users
INSERT INTO users (username, email, password, created_at) VALUES 
('john_doe', 'john.doe@srmist.edu.in', 'hashed_password_1', '2023-01-15 10:30:00'),
('jane_smith', 'jane.smith@srmist.edu.in', 'hashed_password_2', '2023-02-20 14:45:00'),
('robert_johnson', 'robert.johnson@srmist.edu.in', 'hashed_password_3', '2023-03-10 09:15:00'),
('emily_williams', 'emily.williams@srmist.edu.in', 'hashed_password_4', '2023-04-05 16:20:00');

-- Insert sample lost items
INSERT INTO items (name, description, category, location, date, type, status, owner_id, contact_info, created_at) VALUES 
('Black Wallet', 'Leather wallet with ID card and some cash', 'Wallet/Purse', 'Library', '2023-10-15', 'LOST', 'ACTIVE', 1, 'john.doe@srmist.edu.in', '2023-10-15 11:30:00'),
('Samsung Galaxy Buds', 'Wireless earbuds with charging case', 'Electronics', 'Cafeteria', '2023-10-18', 'LOST', 'ACTIVE', 2, 'jane.smith@srmist.edu.in', '2023-10-18 13:45:00'),
('Calculus Textbook', 'James Stewart Calculus 8th Edition', 'Books', 'Engineering Building', '2023-10-20', 'LOST', 'ACTIVE', 3, 'robert.johnson@srmist.edu.in', '2023-10-20 15:20:00'),
('Silver Watch', 'Casio digital watch with black strap', 'Jewelry', 'Sports Complex', '2023-10-22', 'LOST', 'ACTIVE', 4, 'emily.williams@srmist.edu.in', '2023-10-22 10:15:00'),
('House Keys', 'Keychain with 3 keys and a small teddy bear', 'Keys', 'Hostel Gate', '2023-10-25', 'LOST', 'ACTIVE', 1, 'john.doe@srmist.edu.in', '2023-10-25 14:30:00');

-- Insert sample found items
INSERT INTO items (name, description, category, location, date, type, status, owner_id, contact_info, created_at) VALUES 
('Blue Water Bottle', 'Hydro Flask 32oz with SRM logo', 'Other', 'Main Building', '2023-10-16', 'FOUND', 'ACTIVE', 2, 'jane.smith@srmist.edu.in', '2023-10-16 12:15:00'),
('Laptop Charger', 'Dell 65W USB-C charger', 'Electronics', 'Computer Lab', '2023-10-19', 'FOUND', 'ACTIVE', 3, 'robert.johnson@srmist.edu.in', '2023-10-19 16:40:00'),
('Student ID Card', 'ID card for Sarah Miller - CSE Department', 'Documents', 'Admin Block', '2023-10-21', 'FOUND', 'ACTIVE', 4, 'emily.williams@srmist.edu.in', '2023-10-21 09:30:00'),
('Wireless Mouse', 'Logitech MX Master 3', 'Electronics', 'Library', '2023-10-23', 'FOUND', 'ACTIVE', 1, 'john.doe@srmist.edu.in', '2023-10-23 11:20:00'),
('Sunglasses', 'Ray-Ban Aviators with black frame', 'Other', 'Parking Lot', '2023-10-26', 'FOUND', 'ACTIVE', 2, 'jane.smith@srmist.edu.in', '2023-10-26 17:45:00');