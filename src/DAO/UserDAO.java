
package DAO;

import java.sql.*;
import java.security.*;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import DB.DBConnection;
import Model.User;
import Model.Admin;
import Model.Customer;

public class UserDAO
{
    private static final int ITERATIONS = 600000;

    //Method to hash passwords
    public static String hashPassword(char[] password)
    {
        byte[] salt = new byte[16];

        new SecureRandom().nextBytes(salt);

        byte[] hash = generateHash(password, salt);

        return "pbkdf2$" + ITERATIONS + "$" +
               Base64.getEncoder().encodeToString(salt) + "$" +
               Base64.getEncoder().encodeToString(hash);
    }

    //Method to generate password hash
    private static byte[] generateHash(char[] password, byte[] salt)
    {
        PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, 256);

        try
        {
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            return factory.generateSecret(spec).getEncoded();
        }
        catch (GeneralSecurityException e)
        {
            throw new IllegalStateException("Password hashing failed", e);
        }
        finally
        {
            spec.clearPassword();
        }
    }

    //Method to verify passwords
    private static boolean verifyPassword(char[] password, String passwordHash)
    {
        if (passwordHash == null)
        {
            return false;
        }

        try
        {
            String[] parts = passwordHash.split("\\$");

            if (parts.length != 4 || 
                !parts[0].equals("pbkdf2") ||
                !parts[1].equals(String.valueOf(ITERATIONS)))
            {
                return false;
            }

            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] storedHash = Base64.getDecoder().decode(parts[3]);

            byte[] enteredHash = generateHash(password, salt);

            return MessageDigest.isEqual(storedHash, enteredHash);
        }
        catch (IllegalArgumentException e)
        {
            return false;
        }
    }

    //Login
    public User login(String email, char[] password) throws SQLException
    {
        String sql = "SELECT u.*, c.customer_id, c.phone_num " +
                     "FROM users u LEFT JOIN customers c " +
                     "ON u.user_id = c.user_id " +
                     "WHERE u.email = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, email);

            try (ResultSet resultSet = statement.executeQuery())
            {
                if (resultSet.next())
                {
                    int userId = resultSet.getInt("user_id");
                    String username = resultSet.getString("username");
                    String passwordHash = resultSet.getString("password_hash");
                    String role = resultSet.getString("role");

                    if (!verifyPassword(password, passwordHash))
                    {
                        return null;
                    }

                    if ("ADMIN".equals(role))
                    {
                        return new Admin(userId, username, email, passwordHash);
                    }
                    else if ("CUSTOMER".equals(role))
                    {
                        String customerId = resultSet.getString("customer_id");
                        String phonenum = resultSet.getString("phone_num");

                        if (customerId == null)
                        {
                            throw new SQLException("Customer details not found");
                        }

                        return new Customer(userId, username, email, passwordHash, customerId, phonenum);
                    }
                }
            }
        }
        return null;
    }

    //Check if email already exists in the database
    public boolean emailExists(String email) throws SQLException
    {
        String sql = "SELECT user_id FROM users WHERE email = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, email);

            try (ResultSet resultSet = statement.executeQuery())
            {
                return resultSet.next();
            }
        }
    }

    //Retrieve a user by user ID
    public User getUserById(int userId) throws SQLException
    {
        String sql = "SELECT u.*, c.customer_id, c.phone_num " +
                     "FROM users u LEFT JOIN customers c " +
                     "ON u.user_id = c.user_id " +
                     "WHERE u.user_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery())
            {
                if (resultSet.next())
                {
                    String username = resultSet.getString("username");
                    String email = resultSet.getString("email");
                    String passwordHash = resultSet.getString("password_hash");
                    String role = resultSet.getString("role");

                    if ("ADMIN".equals(role))
                    {
                        return new Admin(userId, username, email, passwordHash);
                    }
                    else if ("CUSTOMER".equals(role))
                    {
                        String customerId = resultSet.getString("customer_id");
                        String phonenum = resultSet.getString("phone_num");

                        if (customerId == null)
                        {
                            throw new SQLException("Customer details not found");
                        }

                        return new Customer(userId, username, email, passwordHash, customerId, phonenum);
                    }
                }
            }
        }
        return null;
    }

    //Update password
    public boolean updatePassword(int userId, String passwordHash) throws SQLException
    {
        String sql = "UPDATE users SET password_hash = ? WHERE user_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, passwordHash);
            statement.setInt(2, userId);

            return statement.executeUpdate() > 0;
        }
    }
}
