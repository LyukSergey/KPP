package turniket;

import java.time.YearMonth;
import turniket.exceptions.RegularPassNotEnoughMoneyException;
import turniket.exceptions.SchoolPassOverdueException;
import turniket.exceptions.ShcoolPassTripFinishException;
import turniket.exceptions.StudenPassOverdueException;
import turniket.passes.MetroPass;
import turniket.passes.RegularPass;
import turniket.passes.SchoolPass;
import turniket.passes.StudentPass;

public class TurnStyle {

    public void validateEntryPermission(MetroPass metroPass)
            throws SchoolPassOverdueException, ShcoolPassTripFinishException, StudenPassOverdueException, RegularPassNotEnoughMoneyException {
        if (metroPass instanceof SchoolPass schoolPass) {
            if (schoolPass.getMonth().isBefore(YearMonth.now())) {
                KyivSmartPass.addProhibition();
                throw new SchoolPassOverdueException("Your school pass is overdue", schoolPass);
            }
            if (schoolPass.getCountOfTrip() <= 0) {
                KyivSmartPass.addProhibition();
                throw new ShcoolPassTripFinishException("Your school pass has no remaining trips");
            } else {
                KyivSmartPass.addPermission();
            }
        } else if (metroPass instanceof StudentPass studentPass) {

            if (studentPass.getMonth().getMonthValue() < YearMonth.now().getMonthValue()) {
                KyivSmartPass.addProhibition();
                throw new StudenPassOverdueException("Your student pass is overdue", studentPass);
            }
        } else if (metroPass instanceof RegularPass regularPass) {
            if (regularPass.getAmountOfMoney() < KyivSmartPass.FARE) {
                KyivSmartPass.addProhibition();
                throw new RegularPassNotEnoughMoneyException("Your regular pass has insufficient funds");
            } else {
                KyivSmartPass.addPermission();
                KyivSmartPass.subtractFare(regularPass);
            }
        }
    }

}
