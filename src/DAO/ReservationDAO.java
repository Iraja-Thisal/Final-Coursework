
package DAO;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import DB.DBConnection;
import Model.Reservation;
import Model.Customer;
import Model.Room;

public class ReservationDAO 
{
    //Method to retrieve all reservations from the database
    public List<Reservation> getAllReservations() throws SQLException 
    {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM reservations";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) 
        {
            while (resultSet.next()) 
            {
                Reservation reservation = createReservation(resultSet);
                reservations.add(reservation);
            }
        }
        return reservations;
    }


    //Method to retrieve all reservations per customer
    public List<Reservation> getReservationsByCustomer(String customerId) throws SQLException
    {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM reservations WHERE customer_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, customerId);

            try (ResultSet resultSet = statement.executeQuery())
            {
                while (resultSet.next())
                {
                    Reservation reservation = createReservation(resultSet);
                    reservations.add(reservation);
                }
            }
        }
        return reservations;
    }


    //Method to retrieve a reservation by reservation ID
    public Reservation getReservationById(int reservationId) throws SQLException
    {
        String sql = "SELECT * FROM reservations WHERE reservation_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, reservationId);

            try (ResultSet resultSet = statement.executeQuery())
            {
                if (resultSet.next())
                {
                    Reservation reservation = createReservation(resultSet);
                    return reservation;
                }
            }
        }
        return null; //if reservation not found
    }


    //Method to add a new reservation to the database
    public boolean addReservation(Reservation reservation) throws SQLException
    {
        if (reservation.getCheckInDate().isBefore(LocalDate.now()) ||
            !reservation.getCheckOutDate().isAfter(reservation.getCheckInDate()))
        {
            throw new IllegalArgumentException("Invalid reservation dates");
        }

        String sql = "INSERT INTO reservations " + "(customer_id, room_id, user_id, check_in, " + "check_out, total_amount, status) " + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        String roomSql = "UPDATE rooms SET room_status = 'BOOKED' " + "WHERE room_id = ? AND room_status = 'AVAILABLE'";

        try (Connection connection = DBConnection.getConnection())
        {
            connection.setAutoCommit(false);

            try (PreparedStatement statement = connection.prepareStatement(sql);
                 PreparedStatement roomStatement = connection.prepareStatement(roomSql))
            {
                roomStatement.setInt(1, reservation.getRoom().getRoomId());

                if (roomStatement.executeUpdate() == 0)
                {
                    connection.rollback();
                    return false; //room is not available
                }

                statement.setString(1, reservation.getCustomer().getCustomerId());
                statement.setInt(2, reservation.getRoom().getRoomId());
                statement.setInt(3, reservation.getCustomer().getUserId());
                statement.setDate(4, Date.valueOf(reservation.getCheckInDate()));
                statement.setDate(5, Date.valueOf(reservation.getCheckOutDate()));
                statement.setDouble(6, reservation.getcalculateTotalPrice());
                statement.setString(7, "CONFIRMED");

                if (statement.executeUpdate() == 0)
                {
                    connection.rollback();
                    return false;
                }

                connection.commit();
                return true;
            }
            catch (SQLException | RuntimeException e)
            {
                connection.rollback();
                throw e;
            }
        }
    }


    //Method to cancel a reservation
    public boolean cancelReservation(int reservationId) throws SQLException
    {
        return updateReservationStatus(reservationId, "CONFIRMED", "CANCELLED", true);
    }


    //Method to check whether a customer can check in
    public boolean checkIn(int reservationId) throws SQLException
    {
        String sql = "SELECT reservation_id FROM reservations " + "WHERE reservation_id = ? " +"AND status = 'CONFIRMED' " +"AND check_in <= ? AND check_out > ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            Date today = Date.valueOf(LocalDate.now());

            statement.setInt(1, reservationId);
            statement.setDate(2, today);
            statement.setDate(3, today);

            try (ResultSet resultSet = statement.executeQuery())
            {
                return resultSet.next();
            }
        }
    }


    //Method to check out a customer
    public boolean checkOut(int reservationId) throws SQLException
    {
        Reservation reservation = getReservationById(reservationId);

        if (reservation == null ||
            LocalDate.now().isBefore(reservation.getCheckInDate()))
        {
            return false;
        }

        return updateReservationStatus(reservationId, "CONFIRMED", "COMPLETED", true);
    }


    //Method to update reservation status and room status in the database
    private boolean updateReservationStatus(int reservationId, String currentStatus, String newStatus, boolean releaseRoom) throws SQLException
    {
        String sql = "UPDATE reservations SET status = ? " + "WHERE reservation_id = ? AND status = ?";

        String roomSql = "UPDATE rooms SET room_status = 'AVAILABLE' " + "WHERE room_id = (SELECT room_id FROM reservations " + "WHERE reservation_id = ?)";

        try (Connection connection = DBConnection.getConnection())
        {
            connection.setAutoCommit(false);

            try (PreparedStatement statement = connection.prepareStatement(sql);
                 PreparedStatement roomStatement = connection.prepareStatement(roomSql))
            {
                statement.setString(1, newStatus);
                statement.setInt(2, reservationId);
                statement.setString(3, currentStatus);

                if (statement.executeUpdate() == 0)
                {
                    connection.rollback();
                    return false;
                }

                if (releaseRoom)
                {
                    roomStatement.setInt(1, reservationId);

                    if (roomStatement.executeUpdate() == 0)
                    {
                        connection.rollback();
                        return false;
                    }
                }

                connection.commit();
                return true;
            }
            catch (SQLException | RuntimeException e)
            {
                connection.rollback();
                throw e;
            }
        }
    }


    //Method to create reservation object
    private Reservation createReservation(ResultSet resultSet) throws SQLException 
    {
        int reservationId = resultSet.getInt("reservation_id");
        String customerId = resultSet.getString("customer_id");
        int roomId = resultSet.getInt("room_id");
        LocalDate checkInDate = resultSet.getDate("check_in").toLocalDate();
        LocalDate checkOutDate = resultSet.getDate("check_out").toLocalDate();
        double totalPrice = resultSet.getDouble("total_amount");
        String resStatus = resultSet.getString("status");

        CustomerDAO customerDAO = new CustomerDAO();
        Customer customer = customerDAO.getCustomerById(customerId);

        RoomDAO roomDAO = new RoomDAO();
        Room room = roomDAO.getRoomById(roomId);

        if (customer == null || room == null) 
        {
            throw new SQLException("Customer or Room not found");
        }

        Reservation reservation = new Reservation(reservationId, customer, room, checkInDate, checkOutDate, totalPrice, resStatus);

        return reservation;
    }
}
