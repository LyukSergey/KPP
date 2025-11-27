package turniket.exceptions;

import java.time.YearMonth;
import turniket.passes.StudentPass;

public class StudenPassOverdueException extends PassWithTermException {

    private final StudentPass pass;

    public StudenPassOverdueException(String message, StudentPass pass) {
        super("Студентський проїзний закінчився: " + pass.getMonth());
        this.pass = pass;
    }

    @Override
    public int calculateTermOfOverdue() {
        return pass.getMonth().getMonthValue() - YearMonth.now().getMonthValue();
    }

    @Override
    public String toString() {
        return String.format("StudentPassOverdueException: Прострочено на %d міс. ID: %d",
                calculateTermOfOverdue(), pass.getUuid());
    }
}
