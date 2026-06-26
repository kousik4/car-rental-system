-- Seed Data for Smart Car Rental Management System
USE car_rental_db;

-- 1. Insert Admins (Passwords are SHA-256 hashed)
-- admin / admin -> 8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918
INSERT INTO admins (username, password, email, full_name) VALUES
('admin', '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918', 'admin@carrental.com', 'System Admin');

-- 2. Insert Users (Customers) (Passwords are SHA-256 hashed)
-- customer1 / password -> 5e884898da28047151d0e56f8dc6292773603d0d6aabbdd62a11ef721d1542d8
-- customer2 / password -> 5e884898da28047151d0e56f8dc6292773603d0d6aabbdd62a11ef721d1542d8
INSERT INTO users (username, password, email, full_name, phone, address) VALUES
('john_doe', '5e884898da28047151d0e56f8dc6292773603d0d6aabbdd62a11ef721d1542d8', 'john@gmail.com', 'John Doe', '+1-555-0199', '123 Maple Street, NY'),
('jane_smith', '5e884898da28047151d0e56f8dc6292773603d0d6aabbdd62a11ef721d1542d8', 'jane@gmail.com', 'Jane Smith', '+1-555-0144', '456 Oak Avenue, CA');

-- 3. Insert Cars
INSERT INTO cars (brand, model, type, fuel_type, transmission, seating_capacity, price_per_day, image_url, status, specifications, registration_number) VALUES
('Tesla', 'Model S', 'Luxury', 'Electric', 'Automatic', 5, 120.00, '/uploads/tesla_model_s.jpg', 'AVAILABLE', 'Dual Motor All-Wheel Drive, Autopilot, Premium Audio, 405 miles range.', 'TSLA-S-777'),
('Ford', 'Mustang GT', 'Sports', 'Petrol', 'Manual', 4, 95.00, '/uploads/ford_mustang.jpg', 'AVAILABLE', '5.0L V8 Engine, 460 HP, Active Valve Performance Exhaust, leather seats.', 'MUST-GT-888'),
('Toyota', 'RAV4', 'SUV', 'Hybrid', 'Automatic', 5, 65.00, '/uploads/toyota_rav4.jpg', 'AVAILABLE', '2.5L 4-Cylinder Engine, All-Wheel Drive, Apple CarPlay & Android Auto.', 'TOYO-R4-999'),
('Honda', 'Civic', 'Sedan', 'Petrol', 'Automatic', 5, 45.00, '/uploads/honda_civic.jpg', 'AVAILABLE', '1.5L Turbocharged Engine, Honda Sensing, Fuel efficient, rear view camera.', 'HOND-CV-111'),
('BMW', 'X5', 'Luxury', 'Diesel', 'Automatic', 7, 140.00, '/uploads/bmw_x5.jpg', 'AVAILABLE', '3.0L Turbo Inline-6, Panoramic Sunroof, Heated seats, Gesture control.', 'BMW-X5-222'),
('Hyundai', 'i20', 'Hatchback', 'Petrol', 'Manual', 5, 35.00, '/uploads/hyundai_i20.jpg', 'AVAILABLE', '1.2L Kappa Engine, Touchscreen Infotainment, Rear Parking Sensors.', 'HYUN-I2-333');

-- 4. Insert Bookings (Active, past, and upcoming)
-- Current Year-Month-Day calculations for active and past bookings
-- Let's make bookings using current date format for ease of display (relative to 2026-06-05)
INSERT INTO bookings (user_id, car_id, start_date, end_date, total_price, status) VALUES
(1, 4, '2026-06-01', '2026-06-04', 135.00, 'APPROVED'), -- 3 days * 45.00
(1, 2, '2026-06-06', '2026-06-08', 190.00, 'PENDING'),  -- 2 days * 95.00
(2, 3, '2026-06-10', '2026-06-15', 325.00, 'APPROVED'); -- 5 days * 65.00

-- 5. Insert Payments
INSERT INTO payments (booking_id, amount, payment_method, status, transaction_id) VALUES
(1, 135.00, 'Credit Card', 'COMPLETED', 'TXN-0000000001'),
(3, 325.00, 'PayPal', 'COMPLETED', 'TXN-0000000002');
