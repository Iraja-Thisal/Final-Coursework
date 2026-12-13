package GUI;

import javax.swing.*;
import java.awt.Color;
import java.awt.Font;
import DAO.BookingDAO;
import Model.Customer;
import Model.Room;
import java.util.List;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class PaymentForm extends JFrame
{
    private static final long serialVersionUID = 1L;
    public PaymentForm(ReservationForm parent, Customer customer, List<Room> rooms, LocalDate in, LocalDate out, int guests)
    {
        setTitle("BookHotel - Payment");
        setSize(760, 470);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(250, 247, 239));
        panel.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));

        JLabel heading = new JLabel("Payment");
        heading.setFont(new Font("SansSerif", Font.BOLD, 26));
        heading.setForeground(new Color(24, 57, 88));
        panel.add(heading);
        panel.add(Box.createVerticalStrut(20));
        int nights = (int) ChronoUnit.DAYS.between(in, out);
        double total = 0;
        for (Room room : rooms) total += room.calculatePrice(nights);
        panel.add(new JLabel("Rooms: " + rooms.size() + " | Guests: " + guests));
        panel.add(new JLabel("Check-in: " + in + " | Check-out: " + out));
        panel.add(new JLabel(String.format("Total: Rs. %,.2f", total)));
        panel.add(Box.createVerticalStrut(15));
        JRadioButton cash = new JRadioButton("Cash", true);
        JRadioButton card = new JRadioButton("Card");
        cash.setOpaque(false);
        card.setOpaque(false);
        ButtonGroup group = new ButtonGroup();
        group.add(cash);
        group.add(card);
        panel.add(cash);
        panel.add(card);
        panel.add(new JLabel("Payment preference only; no money is collected."));
        JButton confirm = new JButton("Confirm booking");
        confirm.setBackground(new Color(35, 84, 123));
        confirm.setForeground(Color.WHITE);
        confirm.setFocusPainted(false);
        confirm.addActionListener(e ->
        {
            confirm.setEnabled(false);
            try
            {
                String method = cash.isSelected() ? "CASH" : "CARD";
                List<Integer> ids = new BookingDAO().book(customer, rooms, in, out, method);
                parent.dispose();
                showConfirmation(customer, ids, guests);
            }
            catch (Exception ex)
            {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                confirm.setEnabled(true);
            }
        });
        panel.add(confirm);
        panel.add(Box.createVerticalStrut(10));
        JButton back = new JButton("Back");
        back.setBackground(new Color(35, 84, 123));
        back.setForeground(Color.WHITE);
        back.setFocusPainted(false);
        back.addActionListener(e ->
        {
            parent.setVisible(true);
            dispose();
        });
        panel.add(back);
        panel.add(Box.createVerticalStrut(10));
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter()
        {
            public void windowClosing(java.awt.event.WindowEvent e)
            {
                if (parent.isDisplayable()) parent.setVisible(true);
                dispose();
            }
        });
        setContentPane(new JScrollPane(panel));
        setVisible(true);
    }

    private void showConfirmation(Customer customer, List<Integer> ids, int guests)
    {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(230, 244, 233));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 32, 30, 32));
        JLabel heading = new JLabel("Your booking has been confirmed");
        heading.setFont(new Font("SansSerif", Font.BOLD, 25));
        heading.setForeground(new Color(25, 105, 65));
        panel.add(heading);
        panel.add(new JLabel("Payment status: PENDING"));
        panel.add(new JLabel("Reservation IDs: " + ids));
        panel.add(Box.createVerticalStrut(20));
        JButton view = new JButton("View booking");
        view.setBackground(new Color(35, 84, 123));
        view.setForeground(Color.WHITE);
        view.setFocusPainted(false);
        view.addActionListener(e ->
        {
            new ViewBooking(customer, ids, guests);
            dispose();
        });
        panel.add(view);
        panel.add(Box.createVerticalStrut(10));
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
        setTitle("BookHotel - Booking confirmed");
        setContentPane(panel);
        revalidate();
        repaint();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }
}
