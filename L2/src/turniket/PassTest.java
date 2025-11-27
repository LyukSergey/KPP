package turniket;

import java.io.FileNotFoundException;
import java.time.YearMonth;
import turniket.exceptions.RegularPassNotEnoughMoneyException;
import turniket.exceptions.SchoolPassOverdueException;
import turniket.exceptions.ShcoolPassTripFinishException;
import turniket.exceptions.StudenPassOverdueException;
import turniket.passes.MetroPass;
import turniket.passes.SchoolPass;

public class PassTest {

    public static void main(String[] args) throws FileNotFoundException {
        TurnStyle turnStyle = new TurnStyle();
        final SchoolPass schoolPass1 = (SchoolPass) KyivSmartPass.createPass(PassType.SCHOOL_PASS);
        schoolPass1.setMonth(YearMonth.of(2026, 5));
        try {
            turnStyle.validateEntryPermission(schoolPass1);
            System.out.println("Access granted for School Pass ID: " + schoolPass1.getUuid());
        } catch (SchoolPassOverdueException | ShcoolPassTripFinishException | StudenPassOverdueException |
                 RegularPassNotEnoughMoneyException e) {
            System.out.println(e.getMessage());
        }

        final SchoolPass schoolPass2 = (SchoolPass) KyivSmartPass.createPass(PassType.SCHOOL_PASS);
        schoolPass2.setMonth(YearMonth.now());
        try {
            turnStyle.validateEntryPermission(schoolPass2);
            System.out.println("Access granted for School Pass ID: " + schoolPass2.getUuid());
        } catch (SchoolPassOverdueException | ShcoolPassTripFinishException | StudenPassOverdueException |
                 RegularPassNotEnoughMoneyException e) {
            System.out.println(e.getMessage());
        }

    }


}
