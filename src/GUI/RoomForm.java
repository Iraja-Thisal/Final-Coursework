package GUI;

import javax.swing.*;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import DAO.RoomDAO;
import Model.Room;
import java.util.List;
import java.util.ArrayList;

public class RoomForm extends JFrame
{
    private static final long serialVersionUID = 1L;
    public RoomForm(ReservationForm parent, List<Room> previous)
    {
        setTitle("BookHotel - Choose your rooms");
        setSize(760, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(250, 247, 239));
        panel.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));

        JLabel heading = new JLabel("Choose your rooms");
        heading.setFont(new Font("SansSerif", Font.BOLD, 26));
        heading.setForeground(new Color(24, 57, 88));
        panel.add(heading);
        panel.add(Box.createVerticalStrut(20));
        List<Room> standard = new ArrayList<>();
        List<Room> deluxe = new ArrayList<>();
        List<Room> suite = new ArrayList<>();
        try
        {
            for (Room room : new RoomDAO().getAvailableRooms())
            {
                if (room.getRoomType().equals("STANDARD")) standard.add(room);
                else if (room.getRoomType().equals("DELUXE")) deluxe.add(room);
                else if (room.getRoomType().equals("SUITE")) suite.add(room);
            }
        }
        catch (Exception ex)
        {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
        int s = 0, d = 0, u = 0;
        for (Room room : previous)
        {
            if (room.getRoomType().equals("STANDARD")) s++;
            else if (room.getRoomType().equals("DELUXE")) d++;
            else if (room.getRoomType().equals("SUITE")) u++;
        }
        JSpinner standardQty = new JSpinner(new SpinnerNumberModel(Math.min(s, standard.size()), 0, standard.size(), 1));
        JSpinner deluxeQty = new JSpinner(new SpinnerNumberModel(Math.min(d, deluxe.size()), 0, deluxe.size(), 1));
        JSpinner suiteQty = new JSpinner(new SpinnerNumberModel(Math.min(u, suite.size()), 0, suite.size(), 1));
        addRoomSection(panel, "STANDARD", standard, standardQty, "Bed | Bathroom | Entry");
        addRoomSection(panel, "DELUXE", deluxe, deluxeQty, "Bed | Bathroom | Seating | Entry");
        addRoomSection(panel, "SUITE", suite, suiteQty, "Bedroom | Bathroom | Living area | Entry");
        JButton confirm = new JButton("Confirm room selection");
        confirm.setBackground(new Color(35, 84, 123));
        confirm.setForeground(Color.WHITE);
        confirm.setFocusPainted(false);
        confirm.addActionListener(e ->
        {
            try
            {
                standardQty.commitEdit();
                deluxeQty.commitEdit();
                suiteQty.commitEdit();
                List<Room> selected = new ArrayList<>();
                for (int i = 0; i < (Integer) standardQty.getValue(); i++) selected.add(standard.get(i));
                for (int i = 0; i < (Integer) deluxeQty.getValue(); i++) selected.add(deluxe.get(i));
                for (int i = 0; i < (Integer) suiteQty.getValue(); i++) selected.add(suite.get(i));
                if (selected.isEmpty())
                    throw new IllegalArgumentException("Select at least one room.");
                parent.setRooms(selected);
                parent.setVisible(true);
                dispose();
            }
            catch (Exception ex)
            {
                JOptionPane.showMessageDialog(this, ex.getMessage());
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
                parent.setVisible(true);
                dispose();
            }
        });
        setContentPane(new JScrollPane(panel));
        setVisible(true);
    }

    private void addRoomSection(JPanel panel, String type, List<Room> rooms, JSpinner quantity, String layout)
    {
        //Sort by price so the cheapest available rooms are selected first.
        rooms.sort(java.util.Comparator.comparingDouble(Room::getPrice));
        JPanel section = new JPanel(new GridLayout(0, 1, 4, 4));
        section.setBackground(new Color(224, 235, 244));
        section.setBorder(BorderFactory.createTitledBorder(type));
        JPanel sketch = new JPanel(new GridLayout(1, 0, 3, 3));
        for (String area : layout.split(" \\| "))
        {
            JLabel space = new JLabel(area.trim(), SwingConstants.CENTER);
            space.setOpaque(true);
            space.setBackground(new Color(250, 247, 239));
            space.setBorder(BorderFactory.createLineBorder(new Color(35, 84, 123)));
            sketch.add(space);
        }
        section.add(new JLabel("Illustrative room layout"));
        section.add(sketch);
        section.add(new JLabel("Available rooms: " + rooms.size()));
        String price = "Unavailable";
        if (!rooms.isEmpty())
        {
            double first = rooms.get(0).getPrice();
            double last = rooms.get(rooms.size() - 1).getPrice();
            price = String.format("Rs. %,.2f", first);
            if (first != last) price += String.format(" - Rs. %,.2f", last);
            price += " / night";
        }
        section.add(new JLabel(price));
        section.add(new JLabel("Number of rooms"));
        section.add(quantity);
        panel.add(section);
        panel.add(Box.createVerticalStrut(8));
    }
}
