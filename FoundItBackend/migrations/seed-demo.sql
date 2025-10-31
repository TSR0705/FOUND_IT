-- Insert demo users
INSERT OR IGNORE INTO users (username, email, password) VALUES 
('demo_user', 'demo@srmist.edu.in', '$2a$10$8K1p/a0dURXAm7QiTRqNa.E3YPWs8UkrpC4bPx964lF5x5fzJ3GJa'), -- password: demo123
('test_user', 'test@srmist.edu.in', '$2a$10$8K1p/a0dURXAm7QiTRqNa.E3YPWs8UkrpC4bPx964lF5x5fzJ3GJa'); -- password: demo123

-- Insert demo items
INSERT OR IGNORE INTO items (name, description, category, location, date, type, status, owner_id, contact_info) VALUES
('Black Wallet', 'Black leather wallet with ID card', 'Accessories', 'Library', '2023-10-15', 'LOST', 'ACTIVE', 1, 'demo@srmist.edu.in'),
('Black Wallet', 'Black leather wallet found in library', 'Accessories', 'Library', '2023-10-16', 'FOUND', 'ACTIVE', 2, 'test@srmist.edu.in'),
('iPhone 12', 'Apple iPhone 12 Pro Max', 'Electronics', 'Engineering Block', '2023-10-10', 'LOST', 'ACTIVE', 1, 'demo@srmist.edu.in'),
('iPhone 12', 'Apple iPhone 12 found near cafeteria', 'Electronics', 'Cafeteria', '2023-10-12', 'FOUND', 'ACTIVE', 2, 'test@srmist.edu.in');