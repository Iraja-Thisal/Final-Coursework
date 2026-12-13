package Model;

public class SuiteRoom extends Room
{
    //parameterized constructor
    public SuiteRoom(int roomId, String roomNum, String roomType, double price, String roomStatus) 
    {
        super(roomId, roomNum, roomType, price, roomStatus);
    }

    //Calculate price for suite room
    @Override
    public double calculatePrice(int days) 
    {
        return getPrice() * days;
    }
}
