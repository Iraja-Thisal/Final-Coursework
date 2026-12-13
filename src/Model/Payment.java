package Model;

import java.time.LocalDateTime;

public abstract class Payment 
{
    private int paymentId;
    private Reservation reservation;
    private double amount;
    private LocalDateTime paymentDate;
    private String paymentStatus;

    //Parameterized Constructor
    public Payment(int paymentId, Reservation reservation, double amount, LocalDateTime paymentDate, String paymentStatus) 
    {
        this.paymentId = paymentId;
        this.reservation = reservation;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.paymentStatus = paymentStatus;
    }

    //Setters
    public void setPaymentStatus(String paymentStatus) 
    {
        this.paymentStatus = paymentStatus;
    }

    //Getters
    public int getPaymentId() 
    {
        return paymentId;
    }

    public Reservation getReservation() 
    {
        return reservation;
    }

    public double getAmount() 
    {
        return amount;
    }

    public LocalDateTime getPaymentDate() 
    {
        return paymentDate;
    }

    public String getPaymentStatus() 
    {
        return paymentStatus;
    }

    //Abstract method for payment type
    public abstract String getPaymentType();
}
