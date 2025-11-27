package turniket.exceptions;

import java.time.YearMonth;
import java.time.temporal.ChronoUnit;

public abstract class PassWithTermException extends Exception {

    public PassWithTermException(String message) {
        super(message);
    }

    public abstract int calculateTermOfOverdue();
}
