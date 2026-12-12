package DAO;

import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.DefaultTableModel;

import DB.DBConnection;
import Model.Customer;
import Model.Room;
import Model.Reservation;

public class ReservationDAO
{
    //Method to add a new reservation
    public int addReservation(Reservation reservation) throws SQLException
    {
        LocalDate checkIn = reservation.getCheckInDate();
        LocalDate checkOut = reservation.getCheckOutDate();

        //Validate reservation dates
        if (checkIn == null || checkOut == null ||
            checkIn.isBefore(LocalDate.now()) ||
            !checkOut.isAfter(checkIn))
        {
            throw new IllegalArgumentException("Invalid reservation dates.");
        }

        String customerId = reservation.getCustomer().getCustomerId();
        int roomId = reservation.getRoom().getRoomId();

        try (Connection connection = DBConnection.getConnection())
        {
            connection.setAutoCommit(false);

            try
            {
                //Retrieve and lock the selected room
                String roomSql = "SELECT price FROM rooms "
                               + "WHERE room_id = ? FOR UPDATE";

                BigDecimal price;

                try (PreparedStatement statement =
                     connection.prepareStatement(roomSql))
                {
                    statement.setInt(1, roomId);

                    try (ResultSet resultSet = statement.executeQuery())
                    {
                        if (!resultSet.next())
                        {
                            throw new SQLException("Room not found.");
                        }

                        price = resultSet.getBigDecimal("price");
                    }
                }

                //Check for overlapping reservations
                String checkSql = "SELECT reservation_id FROM reservations "
                                + "WHERE room_id = ? "
                                + "AND status IN ('PENDING', 'CONFIRMED') "
                                + "AND check_in < ? "
                                + "AND check_out > ? FOR UPDATE";

                try (PreparedStatement statement =
                     connection.prepareStatement(checkSql))
                {
                    statement.setInt(1, roomId);
                    statement.setDate(2, Date.valueOf(checkOut));
                    statement.setDate(3, Date.valueOf(checkIn));

                    try (ResultSet resultSet = statement.executeQuery())
                    {
                        if (resultSet.next())
                        {
                            throw new SQLException(
                                "Room is unavailable for the selected dates.");
                        }
                    }
                }

                //Calculate the total reservation price
                long nights = ChronoUnit.DAYS.between(checkIn, checkOut);

                BigDecimal totalPrice =
                    price.multiply(BigDecimal.valueOf(nights));

                //Insert the reservation into the database
                String sql = "INSERT INTO reservations "
                           + "(customer_id, room_id, user_id, check_in, "
                           + "check_out, total_amount, status) "
                           + "VALUES (?, ?, ?, ?, ?, ?, ?)";

                try (PreparedStatement statement =
                     connection.prepareStatement(sql,
                     Statement.RETURN_GENERATED_KEYS))
                {
                    statement.setString(1, customerId);
                    statement.setInt(2, roomId);
                    statement.setInt(3,
                        reservation.getCustomer().getUserId());
                    statement.setDate(4, Date.valueOf(checkIn));
                    statement.setDate(5, Date.valueOf(checkOut));
                    statement.setBigDecimal(6, totalPrice);
                    statement.setString(7, "PENDING");

                    statement.executeUpdate();

                    try (ResultSet resultSet = statement.getGeneratedKeys())
                    {
                        if (resultSet.next())
                        {
                            int reservationId =
                                resultSet.getInt(1);

                            connection.commit();

                            return reservationId;
                        }
                    }
                }

                throw new SQLException("Unable to create reservation.");
            }
            catch (SQLException | RuntimeException e)
            {
                connection.rollback();
                throw e;
            }
        }
    }


    //Method to retrieve all reservations
    public List<Reservation> getAllReservations() throws SQLException
    {
        List<Reservation> reservations = new ArrayList<>();

        String sql = "SELECT * FROM reservations "
                   + "ORDER BY reservation_id DESC";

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


    //Method to retrieve a reservation by reservation ID
    public Reservation getReservationById(int reservationId)
            throws SQLException
    {
        String sql = "SELECT * FROM reservations "
                   + "WHERE reservation_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, reservationId);

            try (ResultSet resultSet = statement.executeQuery())
            {
                if (resultSet.next())
                {
                    return createReservation(resultSet);
                }
            }
        }

        return null;
    }


    //Method to retrieve all reservations of a particular customer
    public List<Reservation> getReservationsByCustomer(String customerId)
            throws SQLException
    {
        List<Reservation> reservations = new ArrayList<>();

        String sql = "SELECT * FROM reservations "
                   + "WHERE customer_id = ? "
                   + "ORDER BY reservation_id DESC";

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


    //Method to retain compatibility with previous method name
    public List<Reservation> getCustomerReservations(String customerId)
            throws SQLException
    {
        return getReservationsByCustomer(customerId);
    }


    //Method to cancel a reservation
    public boolean cancelReservation(int reservationId, String customerId)
            throws SQLException
    {
        String sql = "UPDATE reservations "
                   + "SET status = 'CANCELLED' "
                   + "WHERE reservation_id = ? "
                   + "AND customer_id = ? "
                   + "AND status IN ('PENDING', 'CONFIRMED')";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, reservationId);
            statement.setString(2, customerId);

            return statement.executeUpdate() > 0;
        }
    }


    //Method to update reservation status
    public boolean updateReservationStatus(int reservationId,
                                           String resStatus)
            throws SQLException
    {
        //Validate reservation status
        if (!"PENDING".equals(resStatus) &&
            !"CONFIRMED".equals(resStatus) &&
            !"CANCELLED".equals(resStatus) &&
            !"COMPLETED".equals(resStatus))
        {
            throw new IllegalArgumentException(
                "Invalid reservation status.");
        }

        String sql = "UPDATE reservations "
                   + "SET status = ? "
                   + "WHERE reservation_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, resStatus);
            statement.setInt(2, reservationId);

            return statement.executeUpdate() > 0;
        }
    }


    //Method to retrieve booking details of a particular customer
    public DefaultTableModel getCustomerBookingDetails(String customerId)
            throws SQLException
    {
        String[] columns =
        {
            "Reservation ID",
            "Room Number",
            "Room Type",
            "Check-in",
            "Check-out",
            "Total Price",
            "Payment Type",
            "Reservation Status"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0);

        String sql = "SELECT r.reservation_id, rm.room_num, "
                   + "rm.room_type, r.check_in, r.check_out, "
                   + "r.total_amount, r.status, "
                   + "(SELECT GROUP_CONCAT(DISTINCT p.payment_method) "
                   + "FROM payments p "
                   + "WHERE p.reservation_id = r.reservation_id) "
                   + "AS payment_method "
                   + "FROM reservations r "
                   + "JOIN rooms rm ON r.room_id = rm.room_id "
                   + "WHERE r.customer_id = ? "
                   + "ORDER BY r.reservation_id DESC";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, customerId);

            try (ResultSet resultSet = statement.executeQuery())
            {
                while (resultSet.next())
                {
                    String paymentType =
                        resultSet.getString("payment_method");

                    if (paymentType == null)
                    {
                        paymentType = "Not recorded";
                    }

                    model.addRow(new Object[]
                    {
                        resultSet.getInt("reservation_id"),
                        resultSet.getString("room_num"),
                        resultSet.getString("room_type"),
                        resultSet.getDate("check_in"),
                        resultSet.getDate("check_out"),
                        String.format("Rs. %,.2f",
                            resultSet.getBigDecimal("total_amount")),
                        paymentType,
                        resultSet.getString("status")
                    });
                }
            }
        }

        return model;
    }


    //Method to create a Reservation object from database records
    private Reservation createReservation(ResultSet resultSet)
            throws SQLException
    {
        CustomerDAO customerDAO = new CustomerDAO();
        RoomDAO roomDAO = new RoomDAO();

        int reservationId =
            resultSet.getInt("reservation_id");

        String customerId =
            resultSet.getString("customer_id");

        int roomId =
            resultSet.getInt("room_id");

        Customer customer =
            customerDAO.getCustomerById(customerId);

        Room room =
            roomDAO.getRoomById(roomId);

        LocalDate checkInDate =
            resultSet.getDate("check_in").toLocalDate();

        LocalDate checkOutDate =
            resultSet.getDate("check_out").toLocalDate();

        double totalPrice =
            resultSet.getDouble("total_amount");

        String resStatus =
            resultSet.getString("status");

        return new Reservation(
            reservationId,
            customer,
            room,
            checkInDate,
            checkOutDate,
            totalPrice,
            resStatus
        );
    }
}