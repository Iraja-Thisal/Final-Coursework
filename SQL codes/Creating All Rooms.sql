Use hotelreservations;

DELIMITER //

CREATE PROCEDURE GenerateRooms()
BEGIN
    DECLARE i INT;

    -- Generate 100 Standard rooms
    SET i = 101;

    WHILE i <= 200 DO

        INSERT INTO rooms
        (room_num, room_type, price, room_status)
        VALUES
        (i, 'STANDARD', 10000.00, 'AVAILABLE');

        SET i = i + 1;

    END WHILE;
Select * FROM rooms;

    -- Generate 50 Deluxe rooms
    SET i = 201;

    WHILE i <= 250 DO

        INSERT INTO rooms
        (room_num, room_type, price, room_status)
        VALUES
        (i, 'DELUXE', 15000.00, 'AVAILABLE');

        SET i = i + 1;

    END WHILE;


    -- Generate 10 Suite rooms
    SET i = 301;

    WHILE i <= 310 DO

        INSERT INTO rooms
        (room_num, room_type, price, room_status)
        VALUES
        (i, 'SUITE', 25000.00, 'AVAILABLE');

        SET i = i + 1;

    END WHILE;

END //

DELIMITER ;

CALL GenerateRooms();

DROP PROCEDURE GenerateRooms;