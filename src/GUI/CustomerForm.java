package GUI;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Dimension;
import java.util.List;
import java.util.ArrayList;

import DAO.CustomerDAO;
import DAO.ReservationDAO;
import Model.Admin;
import Model.Customer;

public class CustomerForm extends JFrame
{
    private static final long serialVersionUID = 1L;

    private final JPanel rows = new JPanel(new GridLayout(0, 3, 8, 8));

    public CustomerForm(Admin admin)
    {
        setTitle("BookHotel - Customer list");
        setSize(760, 570);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(250, 247, 239));
        panel.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));

        JLabel heading = new JLabel("Customer list");
        heading.setFont(new Font("SansSerif", Font.BOLD, 26));
        heading.setForeground(new Color(24, 57, 88));
        panel.add(heading);

        panel.add(Box.createVerticalStrut(20));

        panel.add(new JLabel("Search customer ID"));

        JTextField search = new JTextField();
        search.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        panel.add(search);

        panel.add(Box.createVerticalStrut(8));

        JButton find = new JButton("Search");
        find.setBackground(new Color(35, 84, 123));
        find.setForeground(Color.WHITE);
        find.setFocusPainted(false);

        find.addActionListener(e ->
        {
            loadCustomers(search.getText().trim());
        });

        panel.add(find);
        panel.add(Box.createVerticalStrut(10));

        JButton all = new JButton("Show all");
        all.setBackground(new Color(35, 84, 123));
        all.setForeground(Color.WHITE);
        all.setFocusPainted(false);

        all.addActionListener(e ->
        {
            search.setText("");
            loadCustomers("");
        });

        panel.add(all);
        panel.add(Box.createVerticalStrut(10));

        JScrollPane scroll = new JScrollPane(rows);
        scroll.setPreferredSize(new Dimension(650, 300));
        panel.add(scroll);

        loadCustomers("");

        JButton back = new JButton("Return to Home");
        back.setBackground(new Color(35, 84, 123));
        back.setForeground(Color.WHITE);
        back.setFocusPainted(false);

        back.addActionListener(e ->
        {
            new AdminDashboard(admin);
            dispose();
        });

        panel.add(back);
        panel.add(Box.createVerticalStrut(10));

        setContentPane(new JScrollPane(panel));
        setVisible(true);
    }


    //Method to retrieve and display customers
    private void loadCustomers(String id)
    {
        rows.removeAll();

        rows.add(new JLabel("Customer ID"));
        rows.add(new JLabel("Customer Details"));
        rows.add(new JLabel("Bookings"));

        try
        {
            CustomerDAO dao = new CustomerDAO();
            List<Customer> customers = new ArrayList<>();

            if (id.isEmpty())
            {
                customers = dao.getAllCustomers();
            }
            else
            {
                Customer customer = dao.getCustomerById(id);

                if (customer != null)
                {
                    customers.add(customer);
                }
            }

            if (customers.isEmpty())
            {
                rows.add(new JLabel("No customers found"));
                rows.add(new JLabel(""));
                rows.add(new JLabel(""));
            }

            for (Customer customer : customers)
            {
                rows.add(new JLabel(customer.getCustomerId()));

                //Button to view customer details
                JButton details = new JButton("View details");
                details.setBackground(new Color(35, 84, 123));
                details.setForeground(Color.WHITE);
                details.setFocusPainted(false);

                details.addActionListener(e ->
                {
                    JOptionPane.showMessageDialog(this,
                        "Customer ID: " + customer.getCustomerId()
                        + "\nUsername: " + customer.getUsername()
                        + "\nEmail: " + customer.getEmail()
                        + "\nPhone: " + customer.getPhonenum(),
                        "Customer Details",
                        JOptionPane.INFORMATION_MESSAGE);
                });

                rows.add(details);

                //Button to view customer bookings
                JButton bookings = new JButton("View bookings");
                bookings.setBackground(new Color(35, 84, 123));
                bookings.setForeground(Color.WHITE);
                bookings.setFocusPainted(false);

                bookings.addActionListener(e ->
                {
                    viewBookings(customer);
                });

                rows.add(bookings);
            }
        }
        catch (Exception ex)
        {
            JOptionPane.showMessageDialog(this,
                ex.getMessage(),
                "Unable to retrieve customers",
                JOptionPane.ERROR_MESSAGE);
        }

        rows.revalidate();
        rows.repaint();
    }


    //Method to display bookings of the selected customer
    private void viewBookings(Customer customer)
    {
        try
        {
            ReservationDAO dao = new ReservationDAO();

            DefaultTableModel model =
                dao.getCustomerBookingDetails(customer.getCustomerId());

            if (model.getRowCount() == 0)
            {
                JOptionPane.showMessageDialog(this,
                    "This customer has no bookings.");

                return;
            }

            JTable table = new JTable(model);

            table.setRowHeight(26);
            table.setFont(new Font("SansSerif", Font.PLAIN, 13));

            table.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 13));

            table.getTableHeader().setBackground(new Color(35, 84, 123));
            table.getTableHeader().setForeground(Color.WHITE);

            //Prevent editing of booking details
            table.setDefaultEditor(Object.class, null);
            table.getTableHeader().setReorderingAllowed(false);

            //Allow horizontal scrolling
            table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

            for (int i = 0; i < table.getColumnCount(); i++)
            {
                table.getColumnModel().getColumn(i).setPreferredWidth(120);
            }

            JScrollPane scroll = new JScrollPane(table);
            scroll.setPreferredSize(new Dimension(850, 300));

            JOptionPane.showMessageDialog(this,
                scroll,
                "Bookings - " + customer.getCustomerId(),
                JOptionPane.PLAIN_MESSAGE);
        }
        catch (Exception ex)
        {
            JOptionPane.showMessageDialog(this,
                ex.getMessage(),
                "Unable to retrieve bookings",
                JOptionPane.ERROR_MESSAGE);
        }
    }
}