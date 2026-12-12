package DAO;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import DB.DBConnection;
import Model.Customer;

public class CustomerDAO 
{
    //Method to retrieve all customers from the database
    public List<Customer> getAllCustomers() throws SQLException 
    {
        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT u.*, c.customer_id, c.phone_num " + "FROM users u JOIN customers c " + "ON u.user_id = c.user_id " + "WHERE u.role = 'CUSTOMER'";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) 
        {
            while (resultSet.next()) 
            {
                int userId = resultSet.getInt("user_id");
                String username = resultSet.getString("username");
                String email = resultSet.getString("email");
                String passwordHash = resultSet.getString("password_hash");
                String customerId = resultSet.getString("customer_id");
                String phonenum = resultSet.getString("phone_num");

                Customer customer = new Customer(userId, username, email, passwordHash, customerId, phonenum);
                customers.add(customer);
            }
        }
        return customers;
    }


    //Register new customer 
    public boolean registerCustomer(Customer customer) throws SQLException
    {
        String userSql = "INSERT INTO users " + "(username, email, password_hash, role) " + "VALUES (?, ?, ?, ?)";

        String customerSql = "INSERT INTO customers " + "(user_id, phone_num) VALUES (?, ?)";

        try (Connection connection = DBConnection.getConnection())
        {
            connection.setAutoCommit(false);

            try (PreparedStatement userStatement = connection.prepareStatement(userSql, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement customerStatement = connection.prepareStatement(customerSql))
            {
                userStatement.setString(1, customer.getUsername());
                userStatement.setString(2, customer.getEmail());
                userStatement.setString(3, customer.getPassword());
                userStatement.setString(4, "CUSTOMER");

                if (userStatement.executeUpdate() == 0)
                {
                    connection.rollback();
                    return false;
                }

                int userId;

                try (ResultSet generatedKeys = userStatement.getGeneratedKeys())
                {
                    if (generatedKeys.next())
                    {
                        userId = generatedKeys.getInt(1);
                    }
                    else
                    {
                        throw new SQLException("Unable to generate user ID");
                    }
                }

                customerStatement.setInt(1, userId);
                customerStatement.setString(2, customer.getPhonenum());

                if (customerStatement.executeUpdate() == 0)
                {
                    connection.rollback();
                    return false;
                }

                connection.commit();
                return true;
            }
            catch (SQLException | RuntimeException e)
            {
                connection.rollback();
                throw e;
            }
        }
    }

    //Method to retrieve a customer by customer ID
    public Customer getCustomerById(String customerId) throws SQLException
    {
        String sql = "SELECT u.*, c.customer_id, c.phone_num " + "FROM users u JOIN customers c " + "ON u.user_id = c.user_id " + "WHERE c.customer_id = ? AND u.role = 'CUSTOMER'";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, customerId);

            try (ResultSet resultSet = statement.executeQuery())
            {
                if (resultSet.next())
                {
                    int userId = resultSet.getInt("user_id");
                    String username = resultSet.getString("username");
                    String email = resultSet.getString("email");
                    String passwordHash = resultSet.getString("password_hash");
                    String phonenum = resultSet.getString("phone_num");

                    Customer customer = new Customer(userId, username, email, passwordHash, customerId, phonenum);
                    return customer;
                }
            }
        }
        return null; //if customer not found
    }

    //Method to update customer details in the database
    public boolean updateCustomer(Customer customer) throws SQLException
    {
        String userSql = "UPDATE users SET username = ?, email = ? " + "WHERE role = 'CUSTOMER' AND user_id = " + "(SELECT user_id FROM customers WHERE customer_id = ?)";

        String customerSql = "UPDATE customers SET phone_num = ? " + "WHERE customer_id = ?";

        try (Connection connection = DBConnection.getConnection())
        {
            connection.setAutoCommit(false);

            try (PreparedStatement userStatement = connection.prepareStatement(userSql);
                 PreparedStatement customerStatement = connection.prepareStatement(customerSql))
            {
                userStatement.setString(1, customer.getUsername());
                userStatement.setString(2, customer.getEmail());
                userStatement.setString(3, customer.getCustomerId());

                userStatement.executeUpdate();

                customerStatement.setString(1, customer.getPhonenum());
                customerStatement.setString(2, customer.getCustomerId());

                if (customerStatement.executeUpdate() == 0)
                {
                    connection.rollback();
                    return false;
                }

                connection.commit();
                return true;
            }
            catch (SQLException | RuntimeException e)
            {
                connection.rollback();
                throw e;
            }
        }
    }

    //Method to delete a customer from the database
    public boolean deleteCustomer(String customerId) throws SQLException
    {
        String findSql = "SELECT c.user_id FROM customers c " +
                         "JOIN users u ON c.user_id = u.user_id " +
                         "WHERE c.customer_id = ? AND u.role = 'CUSTOMER'";

        String customerSql = "DELETE FROM customers WHERE customer_id = ?";

        String userSql = "DELETE FROM users " +
                         "WHERE user_id = ? AND role = 'CUSTOMER'";

        try (Connection connection = DBConnection.getConnection())
        {
            connection.setAutoCommit(false);

            try (PreparedStatement findStatement = connection.prepareStatement(findSql);
                 PreparedStatement customerStatement = connection.prepareStatement(customerSql);
                 PreparedStatement userStatement = connection.prepareStatement(userSql))
            {
                findStatement.setString(1, customerId);

                int userId;

                try (ResultSet resultSet = findStatement.executeQuery())
                {
                    if (resultSet.next())
                    {
                        userId = resultSet.getInt("user_id");
                    }
                    else
                    {
                        connection.rollback();
                        return false;
                    }
                }

                customerStatement.setString(1, customerId);

                if (customerStatement.executeUpdate() == 0)
                {
                    connection.rollback();
                    return false;
                }

                userStatement.setInt(1, userId);

                if (userStatement.executeUpdate() == 0)
                {
                    connection.rollback();
                    return false;
                }

                connection.commit();
                return true;
            }
            catch (SQLException | RuntimeException e)
            {
                connection.rollback();
                throw e;
            }
        }
    }
}