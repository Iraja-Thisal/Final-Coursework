package Model;

import java.time.LocalDateTime;

public class CashPayment extends Payment 
{
    //Parameterized Constructor
    public CashPayment(int paymentId, Reservation reservation, double amount, LocalDateTime paymentDate, String paymentStatus) 
    {
        super(paymentId, reservation, amount, paymentDate, paymentStatus);
    }

    //Override method to return payment type
    @Override
    public String getPaymentType() 
    {
        return "CASH";
    }
}
