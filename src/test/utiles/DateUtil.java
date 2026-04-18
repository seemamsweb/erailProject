package utiles;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class DateUtil {

    public static String getFutureDate(int days) {
        LocalDate futureDate = LocalDate.now().plusDays(days);
        return futureDate.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
    }
}