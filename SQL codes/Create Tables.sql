USE hotelreservations;

CREATE TABLE users
(
	user_id INT auto_increment PRIMARY KEY,
	username VARCHAR (50) NOT NULL,
    email VARCHAR (150) UNIQUE NOT NULL,
    password_hash VARCHAR (255) NOT NULL,
    role ENUM ('CUSTOMER', 'ADMIN') NOT NULL
);

CREATE TABLE customers
(
	customer_id VARCHAR (10) PRIMARY KEY,
    user_id INT UNIQUE NOT NULL,
    phone_num VARCHAR (15) NOT NULL,
    
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

DELIMITER //

CREATE TRIGGER generate_customer_id
BEFORE INSERT ON customers
FOR EACH ROW
BEGIN
    SET NEW.customer_id = CONCAT(
        'C',
        LPAD(NEW.user_id,
             GREATEST(3, CHAR_LENGTH(NEW.user_id)), '0')
    );
END //

DELIMITER ;

CREATE TABLE rooms
(
	room_id INT auto_increment PRIMARY KEY,
    room_num VARCHAR (20) UNIQUE NOT NULL,
    room_type ENUM ('STANDARD', 'DELUXE', 'SUITE') NOT NULL,
    price DECIMAL (10,2) NOT NULL,
    room_status ENUM ('AVAILABLE', 'BOOKED') DEFAULT 'AVAILABLE'
);

CREATE TABLE reservations
(
    reservation_id INT auto_increment PRIMARY KEY,
    customer_id VARCHAR (10) NOT NULL,
    room_id INT NOT NULL,
    user_id INT NOT NULL,
    check_in DATE NOT NULL,
    check_out DATE NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    status ENUM('PENDING', 'CONFIRMED', 'CANCELLED', 'COMPLETED') DEFAULT 'PENDING',
    
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id),
    FOREIGN KEY (room_id) REFERENCES rooms(room_id),
    FOREIGN KEY (user_id) REFERENCES users(user_id),

    CHECK (check_out > check_in)
);

CREATE TABLE payments
(
    payment_id INT auto_increment PRIMARY KEY,
    reservation_id INT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    payment_method ENUM('CASH', 'CARD') NOT NULL,
    payment_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    payment_status ENUM('PENDING', 'PAID', 'FAILED') DEFAULT 'PENDING',

    FOREIGN KEY (reservation_id) REFERENCES reservations(reservation_id)
);