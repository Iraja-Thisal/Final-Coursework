package GUI;

import javax.swing.*;
import java.awt.Color;
import java.awt.Font;

public class WelcomeForm extends JFrame
{
    private static final long serialVersionUID = 1L;
    public WelcomeForm()
    {
        setTitle("BookHotel - Welcome to our Hotel");
        setSize(760, 320);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(250, 247, 239));
        panel.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));

        JLabel heading = new JLabel("Welcome to our Hotel");
        heading.setFont(new Font("SansSerif", Font.BOLD, 26));
        heading.setForeground(new Color(24, 57, 88));
        panel.add(heading);
        panel.add(Box.createVerticalStrut(20));
        JButton login = new JButton("Login");
        login.setBackground(new Color(35, 84, 123));
        login.setForeground(Color.WHITE);
        login.setFocusPainted(false);
        login.addActionListener(e ->
        {
            new LoginForm();
            dispose();
        });
        panel.add(login);
        panel.add(Box.createVerticalStrut(10));
        JButton register = new JButton("Register");
        register.setBackground(new Color(35, 84, 123));
        register.setForeground(Color.WHITE);
        register.setFocusPainted(false);
        register.addActionListener(e ->
        {
            new RegisterForm();
            dispose();
        });
        panel.add(register);
        panel.add(Box.createVerticalStrut(10));
        setContentPane(new JScrollPane(panel));
        setVisible(true);
    }
}
