CREATE DATABASE IF NOT EXISTS SanchayCinemas;
USE SanchayCinemas;

CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(15) NOT NULL,
    email VARCHAR(100) NOT NULL,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_username (username)
);

CREATE TABLE IF NOT EXISTS bookings (
    booking_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    movie_title VARCHAR(200) NOT NULL,
    booking_date DATE NOT NULL,
    screen VARCHAR(20) NOT NULL,
    seats TEXT NOT NULL,
    total_amount INT NOT NULL,
    status VARCHAR(20) DEFAULT 'CONFIRMED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_booking_date (booking_date),
    INDEX idx_status (status),
    INDEX idx_movie_screen_date (movie_title, screen, booking_date)
);

INSERT INTO users (name, phone, email, username, password)
VALUES ('Test User', '9876543210', 'test@sanchaycinemas.com', 'test', 'test123')
ON DUPLICATE KEY UPDATE username=username;

SHOW TABLES;