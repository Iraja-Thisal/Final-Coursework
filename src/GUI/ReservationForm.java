package GUI;

import javax.swing.*;
import java.awt.Color;
import java.awt.Font;
import Model.Customer;
import Model.Room;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class ReservationForm extends JFrame
{
    private static final long serialVersionUID = 1L;
    private List<Room> rooms = new ArrayList<>();
    private final JLabel selection = new JLabel("No rooms selected");
    private final JLabel estimate = new JLabel("Total: -");
    private final JTextField checkIn = new JTextField(LocalDate.now().toString());
    private final JTextField checkOut = new JTextField(LocalDate.now().plusDays(1).toString());
    private final JSpinner guests = new JSpinner(new SpinnerNumberModel(1, 1, 1000, 1));
    public ReservationForm(Customer customer)
    {
        setTitle("BookHotel - Place reservation");
        setSize(760, 530);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(250, 247, 239));
        panel.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));

        JLabel heading = new JLabel("Place reservation");
        heading.setFont(new Font("SansSerif", Font.BOLD, 26));
        heading.setForeground(new Color(24, 57, 88));
        panel.add(heading);
        panel.add(Box.createVerticalStrut(20));
        JButton select = new JButton("Select rooms");
        select.setBackground(new Color(35, 84, 123));
        select.setForeground(Color.WHITE);
        select.setFocusPainted(false);
        select.addActionListener(e ->
        {
            new RoomForm(this, rooms);
            setVisible(false);
        });
        panel.add(select);
        panel.add(Box.createVerticalStrut(10));
        panel.add(selection);
        panel.add(new JLabel("Check-in date (YYYY-MM-DD)"));
        checkIn.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 32));
        panel.add(checkIn);
        panel.add(new JLabel("Check-out date (YYYY-MM-DD)"));
        checkOut.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 32));
        panel.add(checkOut);
        panel.add(new JLabel("Number of guests (not saved after this booking session)"));
        guests.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 32));
        panel.add(guests);
        checkIn.setEnabled(false);
        checkOut.setEnabled(false);
        panel.add(Box.createVerticalStrut(12));
        panel.add(estimate);
        JButton calculate = new JButton("Calculate total");
        calculate.setBackground(new Color(35, 84, 123));
        calculate.setForeground(Color.WHITE);
        calculate.setFocusPainted(false);
        calculate.addActionListener(e ->
        {
            try
            {
                calculateTotal();
            }
            catch (Exception ex)
            {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });
        panel.add(calculate);
        panel.add(Box.createVerticalStrut(10));
        JButton proceed = new JButton("Proceed");
        proceed.setBackground(new Color(35, 84, 123));
        proceed.setForeground(Color.WHITE);
        proceed.setFocusPainted(false);
        proceed.addActionListener(e ->
        {
            try
            {
                calculateTotal();
                guests.commitEdit();
                new PaymentForm(this, customer, rooms, LocalDate.parse(checkIn.getText().trim()),
                    LocalDate.parse(checkOut.getText().trim()), (Integer) guests.getValue());
                setVisible(false);
            }
            catch (Exception ex)
            {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });
        panel.add(proceed);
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
        setContentPane(new JScrollPane(panel));
        setVisible(true);
    }

    public void setRooms(List<Room> selected)
    {
        rooms = new ArrayList<>(selected);
        int standard = 0, deluxe = 0, suite = 0;
        for (Room room : rooms)
        {
            if (room.getRoomType().equals("STANDARD")) standard++;
            else if (room.getRoomType().equals("DELUXE")) deluxe++;
            else if (room.getRoomType().equals("SUITE")) suite++;
        }
        selection.setText("Standard: " + standard + " | Deluxe: " + deluxe + " | Suite: " + suite);
        checkIn.setEnabled(!rooms.isEmpty());
        checkOut.setEnabled(!rooms.isEmpty());
        estimate.setText("Total: - (click Calculate total)");
    }

    private void calculateTotal()
    {
        if (rooms.isEmpty())
            throw new IllegalArgumentException("Select rooms first.");
        LocalDate in = LocalDate.parse(checkIn.getText().trim());
        LocalDate out = LocalDate.parse(checkOut.getText().trim());
        if (in.isBefore(LocalDate.now()) || !out.isAfter(in))
            throw new IllegalArgumentException("Enter valid reservation dates.");
        int nights = (int) ChronoUnit.DAYS.between(in, out);
        double total = 0;
        for (Room room : rooms)
            total += room.calculatePrice(nights);
        estimate.setText(String.format("Estimated total: Rs. %,.2f for %d night(s)", total, nights));
    }
}
