package turniket.exceptions;

import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import turniket.passes.SchoolPass;

public class SchoolPassOverdueException extends PassWithTermException {

    private final SchoolPass pass;

    public SchoolPassOverdueException(String message, SchoolPass pass) {
        super("Шкільний проїзний закінчився: " + pass.getMonth());
        this.pass = pass;
    }

    @Override
    public int calculateTermOfOverdue() {
        return pass.getMonth().getMonthValue() - YearMonth.now().getMonthValue();
    }

    @Override
    public String toString() {
        return String.format("SchoolPassOverdueException: Прострочено на %d міс. ID: %d",
                calculateTermOfOverdue(), pass.getUuid());
    }
}
