package turniket.passes;

import java.io.FileNotFoundException;
import java.time.YearMonth;

public class SchoolPass extends MetroPass {
    private int countOfTrip;
    private YearMonth month;

    public SchoolPass(int countOfTrip) throws FileNotFoundException {
        this.countOfTrip = countOfTrip;
    }

    public SchoolPass(int countOfTrip, YearMonth month) {
        this.countOfTrip = countOfTrip;
        this.month = month;
    }

    public int getCountOfTrip() {
        return countOfTrip;
    }

    public YearMonth getMonth() {
        return month;
    }

    public void setMonth(YearMonth month) {
        this.month = month;
    }
}
