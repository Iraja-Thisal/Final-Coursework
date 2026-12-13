package DB;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.io.FileInputStream;
import java.io.IOException;


public class DBConnection
{
    public static Connection getConnection() throws SQLException
    {
        Properties properties = new Properties();

        try (FileInputStream file = new FileInputStream("db.properties"))
        {
            properties.load(file);
        }
    
        catch (IOException e)
        
        {
        throw new SQLException("Unable to read database configuration", e);
        }

        String url = properties.getProperty("db.url");
        String username = properties.getProperty("db.user");
         String password = properties.getProperty("db.password");

        return DriverManager.getConnection(url, username, password);
    }
}