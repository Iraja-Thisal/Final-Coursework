package GUI;

import javax.swing.*;
import java.awt.Color;
import java.awt.Font;
import javax.swing.table.DefaultTableModel;

import DAO.ReservationDAO;
import DAO.PaymentDAO;

import Model.Customer;
import Model.Reservation;
import Model.Payment;

import java.util.List;
import java.util.StringJoiner;

public class ViewBooking extends JFrame
{
    private static final long serialVersionUID = 1L;

    //Constructor to display all customer bookings
    public ViewBooking(Customer customer)
    {
        this(customer, null, null);
    }


    //Constructor to display selected bookings
    public ViewBooking(Customer customer, List<Integer> bookingIds,
                       Integer guests)
    {
        setTitle("BookHotel - Booking details");
        setSize(760, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(250, 247, 239));
        panel.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));

        JLabel heading = new JLabel("Booking details");
        heading.setFont(new Font("SansSerif", Font.BOLD, 26));
        heading.setForeground(new Color(24, 57, 88));
        panel.add(heading);

        panel.add(Box.createVerticalStrut(20));

        if (bookingIds == null)
        {
            heading.setText("My bookings");
        }

        //Create table columns
        String[] columns =
        {
            "Reservation ID",
            "Room",
            "Type",
            "Check-in",
            "Check-out",
            "Status",
            "Payment Type",
            "Price"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0);

        JTable table = new JTable(model);

        //Prevent editing of booking details
        table.setEnabled(false);
        table.setRowHeight(26);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        for (int i = 0; i < table.getColumnCount(); i++)
        {
            table.getColumnModel().getColumn(i).setPreferredWidth(110);
        }

        panel.add(new JScrollPane(table));

        try
        {
            int standard = 0;
            int deluxe = 0;
            int suite = 0;

            double total = 0;

            ReservationDAO reservationDAO = new ReservationDAO();
            PaymentDAO paymentDAO = new PaymentDAO();

            //Retrieve reservations of the logged-in customer
            List<Reservation> reservations =
                reservationDAO.getReservationsByCustomer(
                    customer.getCustomerId());

            for (Reservation r : reservations)
            {
                //Display only selected bookings when booking IDs are given
                if (bookingIds != null &&
                    !bookingIds.contains(r.getReservationId()))
                {
                    continue;
                }

                String type = r.getRoom().getRoomType();

                //Retrieve payment information
                List<Payment> payments =
                    paymentDAO.getPaymentsByReservation(
                        r.getReservationId());

                String paymentType = "Not recorded";

                if (!payments.isEmpty())
                {
                    StringJoiner paymentTypes = new StringJoiner(", ");

                    for (Payment payment : payments)
                    {
                        paymentTypes.add(payment.getPaymentType());
                    }

                    paymentType = paymentTypes.toString();
                }

                //Add reservation information to the table
                model.addRow(new Object[]
                {
                    r.getReservationId(),
                    r.getRoom().getRoomNum(),
                    type,
                    r.getCheckInDate(),
                    r.getCheckOutDate(),
                    r.getResStatus(),
                    paymentType,
                    String.format("Rs. %,.2f", r.getTotalPrice())
                });

                //Calculate room counts and total price
                if (!"CANCELLED".equals(r.getResStatus()))
                {
                    total += r.getTotalPrice();

                    if ("STANDARD".equals(type))
                    {
                        standard++;
                    }
                    else if ("DELUXE".equals(type))
                    {
                        deluxe++;
                    }
                    else if ("SUITE".equals(type))
                    {
                        suite++;
                    }
                }
            }

            if (model.getRowCount() == 0)
            {
                panel.add(new JLabel("No bookings found."));
            }
            else
            {
                panel.add(new JLabel(
                    "Non-cancelled rooms: Standard " + standard
                    + " | Deluxe " + deluxe
                    + " | Suite " + suite));

                panel.add(new JLabel(String.format(
                    bookingIds == null
                    ? "Total of non-cancelled reservations: Rs. %,.2f"
                    : "Final price: Rs. %,.2f", total)));

                if (guests != null)
                {
                    panel.add(new JLabel("Guests: " + guests));
                }

                if (bookingIds == null)
                {
                    panel.add(new JLabel(
                        "Each row is one room reservation."));
                }
            }
        }
        catch (Exception ex)
        {
            model.setRowCount(0);

            JOptionPane.showMessageDialog(this,
                ex.getMessage(),
                "Unable to retrieve bookings",
                JOptionPane.ERROR_MESSAGE);
        }

        //Button to return to customer dashboard
        JButton home = new JButton("Return to Home");
        home.setBackground(new Color(35, 84, 123));
        home.setForeground(Color.WHITE);
        home.setFocusPainted(false);

        home.addActionListener(e ->
        {
            new CustomerDashboard(customer);
            dispose();
        });

        panel.add(home);
        panel.add(Box.createVerticalStrut(10));

        setContentPane(new JScrollPane(panel));
        setVisible(true);
    }
}