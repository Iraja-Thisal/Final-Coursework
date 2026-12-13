package Model;

public class StandardRoom extends Room
{
    //parameterized constructor
    public StandardRoom(int roomId, String roomNum, String roomType, double price, String roomStatus) 
    {
        super(roomId, roomNum, roomType, price, roomStatus);
    }

    //Calculate price for standard room
    @Override
    public double calculatePrice(int days) 
    {
        return getPrice() * days;
    }
}
