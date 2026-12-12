USE hotelreservations;

INSERT INTO users
(username, email, password_hash, role)
VALUES
(
    'Administrator',
    'admin@hotel.com',
    'pbkdf2$600000$0JUl/7lPAPKNyqlgDRnDDA==$7KDM5b/vPfwRp5wEwLO/PR/8M81f8YAGmIYovTRJtIY=',
    'ADMIN'
);