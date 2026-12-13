package Model;

import java.time.LocalDateTime;

public class CardPayment extends Payment 
{
    //Parameterized Constructor
    public CardPayment(int paymentId, Reservation reservation, double amount, LocalDateTime paymentDate, String paymentStatus) 
    {
        super(paymentId, reservation, amount, paymentDate, paymentStatus);
    }

    //Override method to return payment type
    @Override
    public String getPaymentType() 
    {
        return "CARD";
    }
}
