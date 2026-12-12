package GUI;

import javax.swing.*;
import java.awt.Color;
import java.awt.Font;
import DAO.CustomerDAO;
import Model.Customer;

public class CustomerDashboard extends JFrame
{
    private static final long serialVersionUID = 1L;
    public CustomerDashboard(Customer customer)
    {
        setTitle("BookHotel - Customer Dashboard");
        setSize(760, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(250, 247, 239));
        panel.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));

        JLabel heading = new JLabel("Customer Dashboard");
        heading.setFont(new Font("SansSerif", Font.BOLD, 26));
        heading.setForeground(new Color(24, 57, 88));
        panel.add(heading);
        panel.add(Box.createVerticalStrut(20));
        panel.add(new JLabel("Welcome, " + customer.getUsername()));
        panel.add(Box.createVerticalStrut(15));
        JButton details = new JButton("View details");
        details.setBackground(new Color(35, 84, 123));
        details.setForeground(Color.WHITE);
        details.setFocusPainted(false);
        details.addActionListener(e ->
        {
            try
            {
                Customer c = new CustomerDAO().getCustomerById(customer.getCustomerId());
                if (c == null)
                    throw new IllegalStateException("Customer not found.");
                JOptionPane.showMessageDialog(this, "Customer ID: " + c.getCustomerId()
                    + "\nUsername: " + c.getUsername() + "\nEmail: " + c.getEmail()
                    + "\nPhone: " + c.getPhonenum());
            }
            catch (Exception ex)
            {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });
        panel.add(details);
        panel.add(Box.createVerticalStrut(10));
        JButton bookings = new JButton("View bookings");
        bookings.setBackground(new Color(35, 84, 123));
        bookings.setForeground(Color.WHITE);
        bookings.setFocusPainted(false);
        bookings.addActionListener(e ->
        {
            new ViewBooking(customer);
            dispose();
        });
        panel.add(bookings);
        panel.add(Box.createVerticalStrut(10));
        JButton reserve = new JButton("Place reservation");
        reserve.setBackground(new Color(35, 84, 123));
        reserve.setForeground(Color.WHITE);
        reserve.setFocusPainted(false);
        reserve.addActionListener(e ->
        {
            new ReservationForm(customer);
            dispose();
        });
        panel.add(reserve);
        panel.add(Box.createVerticalStrut(10));
        JButton logout = new JButton("Logout");
        logout.setBackground(new Color(35, 84, 123));
        logout.setForeground(Color.WHITE);
        logout.setFocusPainted(false);
        logout.addActionListener(e ->
        {
            new WelcomeForm();
            dispose();
        });
        panel.add(logout);
        panel.add(Box.createVerticalStrut(10));
        setContentPane(new JScrollPane(panel));
        setVisible(true);
    }
}
