package GUI;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

import DAO.CustomerDAO;
import DAO.UserDAO;
import Model.Customer;


public class RegisterForm extends JFrame
{
    private static final long serialVersionUID = 1L;
    public RegisterForm()
    {
        setTitle("BookHotel - Create your account");
        setSize(760, 570);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(250, 247, 239));
        panel.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));

        JLabel heading = new JLabel("Create your account");
        heading.setFont(new Font("SansSerif", Font.BOLD, 26));
        heading.setForeground(new Color(24, 57, 88));
        panel.add(heading);
        panel.add(Box.createVerticalStrut(20));
        panel.add(new JLabel("Username"));

        JTextField username = new JTextField();
        username.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 32));
        panel.add(username);
        panel.add(Box.createVerticalStrut(8));
        panel.add(new JLabel("Email"));

        JTextField email = new JTextField();
        email.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 32));
        panel.add(email);
        panel.add(Box.createVerticalStrut(8));
        panel.add(new JLabel("Phone number"));

        JTextField phone = new JTextField();
        phone.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 32));
        panel.add(phone);
        panel.add(Box.createVerticalStrut(8));
        panel.add(new JLabel("Password (at least 8 characters)"));

        JPasswordField password = new JPasswordField();
        password.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 32));
        panel.add(passwordRow(password));
        panel.add(Box.createVerticalStrut(8));
        panel.add(new JLabel("Confirm password"));

        JPasswordField confirm = new JPasswordField();
        confirm.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 32));
        panel.add(passwordRow(confirm));
        panel.add(Box.createVerticalStrut(8));

        JButton register = new JButton("Register");
        register.setBackground(new Color(35, 84, 123));
        register.setForeground(Color.WHITE);
        register.setFocusPainted(false);
        register.addActionListener(e ->
        {
            char[] pw = password.getPassword();
            char[] cp = confirm.getPassword();
            try
            {
                String name = username.getText().trim();
                String mail = email.getText().trim();
                String number = phone.getText().trim();
                if (name.isEmpty() || name.length() > 50)
                    throw new IllegalArgumentException("Enter a valid username.");

                if (mail.length() > 150 || !mail.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))
                    throw new IllegalArgumentException("Enter a valid email address.");

                if (number.length() > 15 || !number.matches("\\+?[0-9]{7,15}"))
                    throw new IllegalArgumentException("Enter a valid phone number.");

                if (pw.length < 8 || !Arrays.equals(pw, cp))
                    throw new IllegalArgumentException("Passwords must match and contain at least 8 characters.");

                UserDAO userDAO = new UserDAO();

                if (userDAO.emailExists(mail))
                    throw new IllegalArgumentException("Email already registered.");

                Customer customer = new Customer(name, mail, UserDAO.hashPassword(pw), number);

                if (!new CustomerDAO().registerCustomer(customer))
                    throw new IllegalStateException("Registration failed.");

                JOptionPane.showMessageDialog(this, "Registration successful. Please login.");
                
                new LoginForm();
                dispose();
            }
            catch (Exception ex)
            {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
            finally
            {
                Arrays.fill(pw, '\0');
                Arrays.fill(cp, '\0');
                password.setText("");
                confirm.setText("");
            }
        });
        panel.add(register);
        panel.add(Box.createVerticalStrut(10));
        JButton back = new JButton("Back");
        back.setBackground(new Color(35, 84, 123));
        back.setForeground(Color.WHITE);
        back.setFocusPainted(false);
        back.addActionListener(e ->
        {
            new WelcomeForm();
            dispose();
        });
        panel.add(back);
        panel.add(Box.createVerticalStrut(10));
        setContentPane(new JScrollPane(panel));
        setVisible(true);
    }

    //show/hide button
    private JPanel passwordRow(JPasswordField field)
    {
        JPanel row = new JPanel(new java.awt.BorderLayout(6, 0));
        row.setOpaque(false);
        row.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 32));

        char hidden = field.getEchoChar();
        JToggleButton eye = new JToggleButton(eyeIcon(false));
        eye.setSelectedIcon(eyeIcon(true));
        eye.setPreferredSize(new java.awt.Dimension(44, 32));
        eye.setToolTipText("Show password");
        eye.getAccessibleContext().setAccessibleName("Show password");

        eye.addActionListener(e ->
        {
            if (eye.isSelected())
            {
                field.setEchoChar((char) 0);
                eye.setToolTipText("Hide password");
                eye.getAccessibleContext().setAccessibleName("Hide password");
            }
            else
            {
                field.setEchoChar(hidden);
                eye.setToolTipText("Show password");
                eye.getAccessibleContext().setAccessibleName("Show password");
            }
        });

        row.add(field, java.awt.BorderLayout.CENTER);
        row.add(eye, java.awt.BorderLayout.EAST);
        return row;
    }

    //eye icon
    private Icon eyeIcon(boolean crossed)
    {
        return new Icon()
        {
            public int getIconWidth() { return 22; }
            public int getIconHeight() { return 18; }

            public void paintIcon(java.awt.Component c, java.awt.Graphics g, int x, int y)
            {
                java.awt.Graphics2D pen = (java.awt.Graphics2D) g.create();
                pen.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                                     java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                pen.setColor(new Color(24, 57, 88));
                pen.setStroke(new java.awt.BasicStroke(1.7f));
                pen.drawOval(x + 1, y + 3, 19, 12);
                pen.fillOval(x + 8, y + 6, 6, 6);
                if (crossed)
                    pen.drawLine(x + 2, y + 1, x + 20, y + 16);
                pen.dispose();
            }
        };
    }
}
