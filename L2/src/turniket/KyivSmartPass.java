package turniket;

import java.time.YearMonth;
import java.util.ArrayList;
import turniket.passes.MetroPass;
import turniket.passes.RegularPass;
import turniket.passes.SchoolPass;
import turniket.passes.StudentPass;

public class KyivSmartPass {

    public static final int COUNT_OF_SCHOOL_TRIP_PER_MONTH = 50;
    public static final int FARE = 15;
    private static final ArrayList<MetroPass> internalCardStorage = new ArrayList<>();
    private static int countOfPermissions = 0;
    private static int countOfProhibition = 0;
    private static int nextUid = 1;

    public static MetroPass createPass(PassType passType) {
        if (PassType.SCHOOL_PASS == passType) {
            final SchoolPass schoolPass = new SchoolPass(++nextUid, YearMonth.now());
            internalCardStorage.add(schoolPass);
            return schoolPass;
        } else if (PassType.STUDENT_PASS == passType) {
            final StudentPass studentPass = new StudentPass(YearMonth.now());
            internalCardStorage.add(studentPass);
            return studentPass;
        } else {
            final RegularPass regularPass = new RegularPass(0, ++nextUid, 0);
            internalCardStorage.add(regularPass);
            return regularPass;
        }
    }

    public static void addPermission() {
        ++countOfPermissions;
    }

    public static int getCountOfPermissions() {
        return countOfPermissions;
    }

    public static void addProhibition() {
        ++countOfProhibition;
    }

    public static int getCountOfProhibition() {
        return countOfProhibition;
    }

    public static void addFounds(RegularPass pass, int amount) {
        pass.setAmountOfMoney(pass.getAmountOfMoney() + amount);
    }

    public static int getCountOfOverdueAndEmptyPass() {
        int countOfSchoolPassOverdueOrEmpty = getCountOfSchoolPassOverdueAndEmpty(internalCardStorage);
        int countOfStudentPassOverdueOrEmpty = getCountOfOverdueStudentPassAndEmpty(internalCardStorage);
        int countOfRegularPassOverdueOrEmpty = getCountOfOverdueRegularPassAndEmpty(internalCardStorage);
        return countOfSchoolPassOverdueOrEmpty + countOfStudentPassOverdueOrEmpty + countOfRegularPassOverdueOrEmpty;
    }

    public static void subtractFare(RegularPass pass) {
        if (pass.getAmountOfMoney() >= FARE) {
            pass.setAmountOfMoney(pass.getAmountOfMoney() - FARE);
        }
    }

    private static int getCountOfSchoolPassOverdueAndEmpty(ArrayList<MetroPass> internalCardStorage) {
        int count = 0;
        for (MetroPass pass : internalCardStorage) {
            if (pass instanceof SchoolPass schoolPass) {
                if (schoolPass.getMonth().isBefore(YearMonth.now()) || schoolPass.getCountOfTrip() <= 0) {
                    count++;
                }
            }
        }
        return count;
    }

    private static int getCountOfOverdueStudentPassAndEmpty(ArrayList<MetroPass> internalCardStorage) {
        int count = 0;
        for (MetroPass pass : internalCardStorage) {
            if (pass instanceof StudentPass studentPass) {
                if (studentPass.getMonth().isBefore(YearMonth.now())) {
                    count++;
                }
            }
        }
        return count;
    }

    private static int getCountOfOverdueRegularPassAndEmpty(ArrayList<MetroPass> internalCardStorage) {
        int count = 0;
        for (MetroPass pass : internalCardStorage) {
            if (pass instanceof RegularPass regularPass) {
                if (regularPass.getAmountOfMoney() < FARE) {
                    count++;
                }
            }
        }
        return count;
    }

}
