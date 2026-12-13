package Model;

public class Customer extends User 
{
    private final String customerId;
    private String phonenum;

    //Constructor for existing customers
    public Customer(int userId, String username, String email, String passwordHash, String customerId, String phonenum) 
    {
        super(userId, username, email, passwordHash);
        this.customerId = customerId;
        this.phonenum = phonenum;
    }

    //Constructor for new customers
    public Customer(String username, String email, String passwordHash, String phonenum) 
    {
        super(0, username, email, passwordHash);
        this.customerId = null; //The ID is generated later 
        this.phonenum = phonenum;
    }
    
    //Setters
    public void setPhonenum(String phonenum) 
    {
        this.phonenum = phonenum;
    }

    //Getters
    public String getCustomerId() 
    {
        return customerId;
    }

    public String getPhonenum() 
    {
        return phonenum;
    }

    @Override
    public String getRole() 
    {
        return "CUSTOMER";
    }
}
