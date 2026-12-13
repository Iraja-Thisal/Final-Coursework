import GUI.WelcomeForm;
import javax.swing.SwingUtilities;

public class BookHotel
{
    public static void main(String[] args)
    {
        SwingUtilities.invokeLater(() ->
        {
            new WelcomeForm();
        });
    }
}