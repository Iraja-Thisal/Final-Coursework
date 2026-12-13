package GUI;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

import Model.Admin;
import DAO.RoomDAO;

public class RoomAvailabilityForm extends JFrame
{
    private static final long serialVersionUID = 1L;

    public RoomAvailabilityForm(Admin admin)
    {
        setTitle("BookHotel - Room Availability");
        setSize(760, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(250, 247, 239));
        panel.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));

        JLabel heading = new JLabel("Room Availability");
        heading.setFont(new Font("SansSerif", Font.BOLD, 26));
        heading.setForeground(new Color(24, 57, 88));

        panel.add(heading);
        panel.add(Box.createVerticalStrut(10));

        panel.add(new JLabel("Room availability for today"));
        panel.add(Box.createVerticalStrut(20));

        //Retrieve room availability from the database
        RoomDAO roomDAO = new RoomDAO();

        String[] roomTypes = {"STANDARD", "DELUXE", "SUITE"};
        String[] roomNames = {"Standard Room", "Deluxe Room", "Suite Room"};

        try
        {
            for (int i = 0; i < roomTypes.length; i++)
            {
                int availableRooms = roomDAO.getAvailableRoomCount(roomTypes[i]);
                String price = roomDAO.getRoomPrice(roomTypes[i]);

                JPanel roomPanel = new JPanel();
                roomPanel.setLayout(new BoxLayout(roomPanel, BoxLayout.Y_AXIS));
                roomPanel.setBackground(Color.WHITE);
                roomPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

                roomPanel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(35, 84, 123)),
                    BorderFactory.createEmptyBorder(15, 20, 15, 20)
                ));

                JLabel roomType = new JLabel("Room type: " + roomNames[i]);
                roomType.setFont(new Font("SansSerif", Font.BOLD, 18));
                roomType.setForeground(new Color(24, 57, 88));

                JLabel availability = new JLabel(
                    "Availability of rooms: " + availableRooms
                );

                availability.setFont(new Font("SansSerif", Font.PLAIN, 15));

                if (availableRooms > 0)
                {
                    availability.setForeground(new Color(0, 128, 0));
                }
                else
                {
                    availability.setForeground(Color.RED);
                }

                JLabel roomPrice = new JLabel(
                    "Price per room: " + price
                );

                roomPrice.setFont(new Font("SansSerif", Font.PLAIN, 15));

                roomPanel.add(roomType);
                roomPanel.add(Box.createVerticalStrut(8));
                roomPanel.add(availability);
                roomPanel.add(Box.createVerticalStrut(5));
                roomPanel.add(roomPrice);

                panel.add(roomPanel);
                panel.add(Box.createVerticalStrut(15));
            }
        }
        catch (SQLException ex)
        {
            JOptionPane.showMessageDialog(
                this,
                "Unable to retrieve room details: " + ex.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }

        //Refresh button
        JButton refresh = new JButton("Refresh");
        refresh.setBackground(new Color(35, 84, 123));
        refresh.setForeground(Color.WHITE);
        refresh.setFocusPainted(false);

        refresh.addActionListener(e ->
        {
            new RoomAvailabilityForm(admin);
            dispose();
        });

        panel.add(refresh);
        panel.add(Box.createVerticalStrut(10));

        //Back button
        JButton back = new JButton("Back");
        back.setBackground(new Color(35, 84, 123));
        back.setForeground(Color.WHITE);
        back.setFocusPainted(false);

        back.addActionListener(e ->
        {
            new AdminDashboard(admin);
            dispose();
        });

        panel.add(back);

        setContentPane(new JScrollPane(panel));
        setVisible(true);
    }
}