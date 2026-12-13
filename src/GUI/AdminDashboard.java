package GUI;

import javax.swing.*;
import java.awt.Color;
import java.awt.Font;
import Model.Admin;

public class AdminDashboard extends JFrame
{
    private static final long serialVersionUID = 1L;

    public AdminDashboard(Admin admin)
    {
        setTitle("BookHotel - Admin Dashboard");
        setSize(760, 380);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(250, 247, 239));
        panel.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));

        JLabel heading = new JLabel("Admin Dashboard");
        heading.setFont(new Font("SansSerif", Font.BOLD, 26));
        heading.setForeground(new Color(24, 57, 88));
        panel.add(heading);

        panel.add(Box.createVerticalStrut(20));
        panel.add(new JLabel("Welcome, " + admin.getUsername()));
        panel.add(Box.createVerticalStrut(15));

        //Customer list button
        JButton customers = new JButton("Customer list");
        customers.setBackground(new Color(35, 84, 123));
        customers.setForeground(Color.WHITE);
        customers.setFocusPainted(false);

        customers.addActionListener(e ->
        {
            new CustomerForm(admin);
            dispose();
        });

        panel.add(customers);
        panel.add(Box.createVerticalStrut(10));

        //Room availability button
        JButton roomAvailability = new JButton("View Room Availability");
        roomAvailability.setBackground(new Color(35, 84, 123));
        roomAvailability.setForeground(Color.WHITE);
        roomAvailability.setFocusPainted(false);

        roomAvailability.addActionListener(e ->
        {
            new RoomAvailabilityForm(admin);
            dispose();
        });

        panel.add(roomAvailability);
        panel.add(Box.createVerticalStrut(10));

        //Logout button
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