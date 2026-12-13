package Model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Reservation 
{
    private int reservationId;
    private Customer customer;
    private Room room;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private double totalPrice;
    private String resStatus;

    // Parameterized Constructor
    public Reservation(int reservationId, Customer customer, Room room, LocalDate checkInDate, LocalDate checkOutDate, double totalPrice, String resStatus) 
    {
        this.reservationId = reservationId;
        this.customer = customer;
        this.room = room;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.totalPrice = totalPrice;
        this.resStatus = resStatus;
    }

    //Setters
    public void setResStatus(String resStatus) 
    {
        this.resStatus = resStatus;
    }

    //Getters
    public int getReservationId() 
    {
        return reservationId;
    }

    public Customer getCustomer() 
    {
        return customer;
    }

    public Room getRoom() 
    {
        return room;
    }

    public LocalDate getCheckInDate() 
    {
        return checkInDate;
    }

    public LocalDate getCheckOutDate() 
    {
        return checkOutDate;
    }

    public double getTotalPrice()
    {
        return totalPrice;
    }

    public String getResStatus() 
    {
        return resStatus;
    }

    //Calculate total num of nights
    public int TotalNights() 
    {
        return (int) ChronoUnit.DAYS.between(checkInDate, checkOutDate);
    }

    //Calculate total price for the reservation
    public double getcalculateTotalPrice() 
    {
        totalPrice = room.calculatePrice(TotalNights());
        return totalPrice;
    }
}
