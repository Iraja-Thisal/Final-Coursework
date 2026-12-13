package Model;

public abstract class Room 
{
    private int roomId;
    private String roomNum;
    private String roomType;
    private double price;
    private String roomStatus;

    // Parameterized Constructor
    public Room(int roomId, String roomNum, String roomType, double price, String roomStatus) 
    {
        this.roomId = roomId;
        this.roomNum = roomNum;
        this.roomType = roomType;
        this.price = price;
        this.roomStatus = roomStatus;
    }

     // Setters

    public void setPrice(double price) 
    {
        this.price = price;
    }

    public void setRoomStatus(String roomStatus) 
    {
        this.roomStatus = roomStatus;
    }
    
    // Getters
    public int getRoomId() 
    {
        return roomId;
    }

    public String getRoomNum() 
    {
        return roomNum;
    }

    public String getRoomType() 
    {
        return roomType;
    }

    public double getPrice() 
    {
        return price;
    }

    public String getRoomStatus() 
    {
        return roomStatus;
    }

    public abstract double calculatePrice(int days);
}