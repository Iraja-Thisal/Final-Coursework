package Model;

public class DeluxeRoom extends Room
{
    //parameterized constructor
    public DeluxeRoom(int roomId, String roomNum, String roomType, double price, String roomStatus) 
    {
        super(roomId, roomNum, roomType, price, roomStatus);
    }

    //Calculate price for deluxe room
    @Override
    public double calculatePrice(int days) 
    {
        return getPrice() * days;
    }
}
