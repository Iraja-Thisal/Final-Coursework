package DAO;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import DB.DBConnection;
import Model.Room;
import Model.StandardRoom;
import Model.SuiteRoom;
import Model.DeluxeRoom;

public class RoomDAO 
{
    //Method to retrieve all rooms from the database
    public List<Room> getAllRooms() throws SQLException 
    {
        List<Room> rooms = new ArrayList<>();
        String sql = "SELECT * FROM rooms";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) 
        {
            while (resultSet.next()) 
            {
                Room room = createRoom(resultSet);
                rooms.add(room);
            }
        }
        return rooms;
    }

    //Method to retrieve all available rooms from the database
    public List<Room> getAvailableRooms() throws SQLException
    {
        List<Room> rooms = new ArrayList<>();
        String sql = "SELECT * FROM rooms WHERE room_status = 'AVAILABLE'";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery())
        {
            while (resultSet.next())
            {
                Room room = createRoom(resultSet);
                rooms.add(room);
            }
        }
        return rooms;
    }

    //Method to retrieve a room by room ID
    public Room getRoomById(int roomId) throws SQLException
    {
        String sql = "SELECT * FROM rooms WHERE room_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, roomId);

            try (ResultSet resultSet = statement.executeQuery())
            {
                if (resultSet.next())
                {
                    Room room = createRoom(resultSet);
                    return room;
                }
            }
        }
        return null; //room not found
    }

    //Method to update room details in the database
    public boolean updateRoom(Room room) throws SQLException
    {
        String sql = "UPDATE rooms SET room_num = ?, room_type = ?, price = ? WHERE room_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, room.getRoomNum());
            statement.setString(2, room.getRoomType());
            statement.setDouble(3, room.getPrice());
            statement.setInt(4, room.getRoomId());

            return statement.executeUpdate() > 0;
        }
    }

    //Method to update room status in the database
    public boolean updateRoomStatus(int roomId, String roomStatus) throws SQLException
    {
        if (!"AVAILABLE".equals(roomStatus) && !"BOOKED".equals(roomStatus))
        {
            throw new IllegalArgumentException("Invalid room status: " + roomStatus);
        }

        String sql = "UPDATE rooms SET room_status = ? WHERE room_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, roomStatus);
            statement.setInt(2, roomId);

            return statement.executeUpdate() > 0;
        }
    }

    //Method to create a Room object 
    private Room createRoom(ResultSet resultSet) throws SQLException
    {
        int roomId = resultSet.getInt("room_id");
        String roomNum = resultSet.getString("room_num");
        String roomType = resultSet.getString("room_type");
        double price = resultSet.getDouble("price");
        String roomStatus = resultSet.getString("room_status");

        Room room;
        switch (roomType)
        {
            case "STANDARD":
                room = new StandardRoom(roomId, roomNum, roomType, price, roomStatus);
                break;
            case "DELUXE":
                room = new DeluxeRoom(roomId, roomNum, roomType, price, roomStatus);
                break;
            case "SUITE":
                room = new SuiteRoom(roomId, roomNum, roomType, price, roomStatus);
                break;
            default:
                throw new IllegalArgumentException("Unknown room type: " + roomType);
        }
        return room;
    }
}
