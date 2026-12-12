
package DAO;

import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.math.BigDecimal;
import java.util.*;

import DB.DBConnection;
import Model.Customer;
import Model.Room;

public class BookingDAO
{
    //Method to book multiple rooms and record payments
    public List<Integer> book(Customer customer, List<Room> rooms, LocalDate checkIn, LocalDate checkOut, String method) throws SQLException
    {
        //Validate room selection and reservation dates
        if (rooms.isEmpty() || 
            checkIn.isBefore(LocalDate.now()) || 
            !checkOut.isAfter(checkIn))
        {
            throw new IllegalArgumentException("Select rooms and valid dates.");
        }

        //Validate payment method
        if (!"CASH".equals(method) && !"CARD".equals(method))
        {
            throw new IllegalArgumentException("Invalid payment method.");
        }

        List<Room> ordered = new ArrayList<>(rooms);
        ordered.sort(Comparator.comparingInt(Room::getRoomId));

        Set<Integer> seen = new HashSet<>();
        List<Integer> ids = new ArrayList<>();

        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);

        String lockSql = "SELECT price, room_status FROM rooms WHERE room_id = ? FOR UPDATE";

        String roomSql = "UPDATE rooms SET room_status = 'BOOKED' WHERE room_id = ? AND room_status = 'AVAILABLE'";

        String resSql = "INSERT INTO reservations (customer_id, room_id, user_id, check_in, check_out, total_amount, status) VALUES (?, ?, ?, ?, ?, ?, 'CONFIRMED')";

        String paySql = "INSERT INTO payments (reservation_id, amount, payment_method, payment_status) VALUES (?, ?, ?, 'PENDING')";

        try (Connection connection = DBConnection.getConnection())
        {
            connection.setAutoCommit(false);

            try (PreparedStatement lock = connection.prepareStatement(lockSql);
                 PreparedStatement room = connection.prepareStatement(roomSql);
                 PreparedStatement reservation = connection.prepareStatement(resSql, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement payment = connection.prepareStatement(paySql))
            {
                //Process each selected room
                for (Room selected : ordered)
                {
                    //Prevent selecting the same room twice
                    if (!seen.add(selected.getRoomId()))
                    {
                        throw new SQLException("Duplicate room selection.");
                    }

                    //Check room availability
                    lock.setInt(1, selected.getRoomId());

                    BigDecimal rate;

                    try (ResultSet rs = lock.executeQuery())
                    {
                        if (!rs.next() || !"AVAILABLE".equals(rs.getString("room_status")))
                        {
                            throw new SQLException("Room " + selected.getRoomNum() + " is no longer available. Please select again.");
                        }

                        rate = rs.getBigDecimal("price");
                    }

                    //Check whether the room price has changed
                    if (rate.compareTo(BigDecimal.valueOf(selected.getPrice())) != 0)
                    {
                        throw new SQLException("Room price changed. Please select rooms again.");
                    }

                    if (rate.signum() <= 0)
                    {
                        throw new SQLException("Invalid room price.");
                    }

                    //Calculate total room price
                    BigDecimal total = rate.multiply(BigDecimal.valueOf(nights));

                    //Update room status
                    room.setInt(1, selected.getRoomId());

                    if (room.executeUpdate() != 1)
                    {
                        throw new SQLException("Room unavailable.");
                    }

                    //Insert reservation details
                    reservation.setString(1, customer.getCustomerId());
                    reservation.setInt(2, selected.getRoomId());
                    reservation.setInt(3, customer.getUserId());
                    reservation.setDate(4, java.sql.Date.valueOf(checkIn));
                    reservation.setDate(5, java.sql.Date.valueOf(checkOut));
                    reservation.setBigDecimal(6, total);

                    if (reservation.executeUpdate() != 1)
                    {
                        throw new SQLException("Reservation failed.");
                    }

                    //Retrieve generated reservation ID
                    int id;

                    try (ResultSet keys = reservation.getGeneratedKeys())
                    {
                        if (!keys.next())
                        {
                            throw new SQLException("Reservation ID not generated.");
                        }

                        id = keys.getInt(1);
                    }

                    //Insert payment details
                    payment.setInt(1, id);
                    payment.setBigDecimal(2, total);
                    payment.setString(3, method);

                    if (payment.executeUpdate() != 1)
                    {
                        throw new SQLException("Payment record failed.");
                    }

                    //Add reservation ID to the list
                    ids.add(id);
                }

                //Confirm all reservations and payments
                connection.commit();

                return ids;
            }
            catch (SQLException | RuntimeException e)
            {
                //Undo all changes if booking fails
                connection.rollback();
                throw e;
            }
        }
    }
}
