package Model;

public class Admin extends User 
{
    //Constructor
    public Admin(int userId, String username, String email, String passwordHash) 
    {
        super(userId, username, email, passwordHash);
    }

    @Override //
    public String getRole() 
    {
        return "ADMIN";
    }
}