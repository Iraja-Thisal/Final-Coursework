
package DAO;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import DB.DBConnection;
import Model.Reservation;
import Model.Payment;
import Model.CardPayment;
import Model.CashPayment;

public class PaymentDAO 
{
    //Method to retrieve all payments from the database
    public List<Payment> getAllPayments() throws SQLException 
    {
        List<Payment> payments = new ArrayList<>();
        String sql = "SELECT * FROM payments";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) 
        {
            while (resultSet.next()) 
            {
                Payment payment = createPayment(resultSet);
                payments.add(payment);
            }
        }
        return payments;
    }


    //Method to retrieve all payments per reservation
    public List<Payment> getPaymentsByReservation(int reservationId) throws SQLException
    {
        List<Payment> payments = new ArrayList<>();
        String sql = "SELECT * FROM payments WHERE reservation_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, reservationId);

            try (ResultSet resultSet = statement.executeQuery())
            {
                while (resultSet.next())
                {
                    Payment payment = createPayment(resultSet);
                    payments.add(payment);
                }
            }
        }
        return payments;
    }


    //Method to retrieve a payment by payment ID
    public Payment getPaymentById(int paymentId) throws SQLException
    {
        String sql = "SELECT * FROM payments WHERE payment_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, paymentId);

            try (ResultSet resultSet = statement.executeQuery())
            {
                if (resultSet.next())
                {
                    Payment payment = createPayment(resultSet);
                    return payment;
                }
            }
        }
        return null; //if payment not found
    }


    //Method to add a new payment to the database
    public boolean addPayment(Payment payment) throws SQLException
    {
        if (!Double.isFinite(payment.getAmount()) || payment.getAmount() <= 0)
        {
            throw new IllegalArgumentException("Invalid payment amount!");
        }

        if (!"PENDING".equals(payment.getPaymentStatus()) && !"PAID".equals(payment.getPaymentStatus()) && !"FAILED".equals(payment.getPaymentStatus()))
        {
            throw new IllegalArgumentException("Invalid payment status!");
        }

        String sql = "INSERT INTO payments " + "(reservation_id, amount, payment_date, " + "payment_method, payment_status) " + "VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, payment.getReservation().getReservationId());
            statement.setDouble(2, payment.getAmount());
            statement.setTimestamp(3, Timestamp.valueOf(payment.getPaymentDate()));
            statement.setString(4, payment.getPaymentType());
            statement.setString(5, payment.getPaymentStatus());

            return statement.executeUpdate() > 0;
        }
    }


    //Method to update payment status
    public boolean updatePaymentStatus(int paymentId, String paymentStatus) throws SQLException
    {
        if (!"PENDING".equals(paymentStatus) && !"PAID".equals(paymentStatus) && !"FAILED".equals(paymentStatus))
        {
            throw new IllegalArgumentException("Invalid payment status!");
        }

        String sql = "UPDATE payments SET payment_status = ? WHERE payment_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, paymentStatus);
            statement.setInt(2, paymentId);

            return statement.executeUpdate() > 0;
        }
    }


    //Method to create a payment object
    private Payment createPayment(ResultSet resultSet) throws SQLException
    {
        int paymentId = resultSet.getInt("payment_id");
        int reservationId = resultSet.getInt("reservation_id");
        double amount = resultSet.getDouble("amount");
        LocalDateTime paymentDate = resultSet.getTimestamp("payment_date").toLocalDateTime();
        String paymentType = resultSet.getString("payment_method");
        String paymentStatus = resultSet.getString("payment_status");

        ReservationDAO reservationDAO = new ReservationDAO();
        Reservation reservation = reservationDAO.getReservationById(reservationId);

        if (reservation == null)
        {
            throw new SQLException("Reservation not found");
        }

        Payment payment;

        switch (paymentType)
        {
            case "CASH":
                payment = new CashPayment(paymentId, reservation, amount, paymentDate, paymentStatus);
                break;

            case "CARD":
                payment = new CardPayment(paymentId, reservation, amount, paymentDate, paymentStatus);
                break;

            default:
                throw new IllegalArgumentException("Unknown payment type: " + paymentType);
        }
        return payment;
    }
}
