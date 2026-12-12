package Model;

public abstract class User 
{
    private int userId;
    private String username;
    private String email;
    private String passwordHash;

    //parameterized constructor
    public User(int userId, String username, String email, String passwordHash) 
    {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    //Setters
    public void setUserId(int userId) 
    {
        this.userId = userId;
    }

    public void setUsername(String username) 
    {
        this.username = username;
    }

    public void setEmail(String email) 
    {
        this.email = email;
    }

    public void setPassword(String passwordHash) 
    {
        this.passwordHash = passwordHash;
    }

    //Getters
    public int getUserId() 
    {
        return userId;
    }

    public String getUsername() 
    {
        return username;
    }

    public String getEmail() 
    {
        return email;
    }

    public String getPassword() 
    {
        return passwordHash;
    }

    //Abstract method
    public abstract String getRole();
    
}
