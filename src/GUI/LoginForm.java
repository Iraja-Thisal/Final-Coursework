package GUI;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

import DAO.UserDAO;
import Model.User;
import Model.Admin;
import Model.Customer;


public class LoginForm extends JFrame
{
    private static final long serialVersionUID = 1L;

    public LoginForm()
    {
        setTitle("BookHotel - Login");
        setSize(760, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(250, 247, 239));
        panel.setBorder(BorderFactory.createEmptyBorder(24, 48, 24, 48));

        //Login heading
        JLabel heading = new JLabel("Login");
        heading.setFont(new Font("SansSerif", Font.BOLD, 26));
        heading.setForeground(new Color(24, 57, 88));

        JPanel headingPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        headingPanel.setOpaque(false);
        headingPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        headingPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        headingPanel.add(heading);

        panel.add(headingPanel);
        panel.add(Box.createVerticalStrut(20));

        //Email label
        JLabel emailLabel = new JLabel("Email");
        emailLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(emailLabel);

        //Email text field
        JTextField email = new JTextField();
        email.setAlignmentX(Component.LEFT_ALIGNMENT);
        email.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        panel.add(email);
        panel.add(Box.createVerticalStrut(8));

        //Password label
        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(passwordLabel);

        //Password field
        JPasswordField password = new JPasswordField();
        password.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        panel.add(passwordRow(password));
        panel.add(Box.createVerticalStrut(20));

        //Login button
        JButton login = new JButton("Login");
        login.setBackground(new Color(35, 84, 123));
        login.setForeground(Color.WHITE);
        login.setFocusPainted(false);

        login.addActionListener(e ->
        {
            char[] pw = password.getPassword();

            try
            {
                User user = new UserDAO().login(email.getText().trim(), pw);

                if (user instanceof Admin)
                {
                    new AdminDashboard((Admin) user);
                    dispose();
                }
                else if (user instanceof Customer)
                {
                    new CustomerDashboard((Customer) user);
                    dispose();
                }
                else
                {
                    JOptionPane.showMessageDialog(this, "Invalid email or password.");
                }
            }
            catch (Exception ex)
            {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
            finally
            {
                Arrays.fill(pw, '\0');
                password.setText("");
            }
        });

        //Centre the Login button
        JPanel loginPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        loginPanel.setOpaque(false);
        loginPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        loginPanel.add(login);

        panel.add(loginPanel);
        panel.add(Box.createVerticalStrut(10));

        //Back button
        JButton back = new JButton("Back");
        back.setBackground(new Color(35, 84, 123));
        back.setForeground(Color.WHITE);
        back.setFocusPainted(false);
        back.setAlignmentX(Component.LEFT_ALIGNMENT);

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

    //Show/hide password button
    private JPanel passwordRow(JPasswordField field)
    {
        JPanel row = new JPanel(new BorderLayout(6, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

        char hidden = field.getEchoChar();

        JToggleButton eye = new JToggleButton(eyeIcon(false));
        eye.setSelectedIcon(eyeIcon(true));
        eye.setPreferredSize(new Dimension(44, 32));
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

        row.add(field, BorderLayout.CENTER);
        row.add(eye, BorderLayout.EAST);

        return row;
    }

    //Eye icon
    private Icon eyeIcon(boolean crossed)
    {
        return new Icon()
        {
            public int getIconWidth()
            {
                return 22;
            }

            public int getIconHeight()
            {
                return 18;
            }

            public void paintIcon(Component c, Graphics g, int x, int y)
            {
                Graphics2D pen = (Graphics2D) g.create();

                pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                     RenderingHints.VALUE_ANTIALIAS_ON);

                pen.setColor(new Color(24, 57, 88));
                pen.setStroke(new BasicStroke(1.7f));

                pen.drawOval(x + 1, y + 3, 19, 12);
                pen.fillOval(x + 8, y + 6, 6, 6);

                if (crossed)
                {
                    pen.drawLine(x + 2, y + 1, x + 20, y + 16);
                }

                pen.dispose();
            }
        };
    }
}
