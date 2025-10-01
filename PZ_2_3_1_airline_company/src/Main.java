import airlines.Airline;
import airplanes.Airplane;
import airplanes.CargoPlane;
import airplanes.PassengerPlane;
import airplanes.SportsPlane;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        System.out.println("Створюємо парк літаків");
        List<Airplane> fleet = List.of(
                new PassengerPlane("Boeing 737", 5600, 2500.0, 180),
                new CargoPlane("Ан-225 «Мрія»", 15400, 15000.0, 250.0),
                new PassengerPlane("Airbus A320", 6100, 2300.0, 150),
                new SportsPlane("Extra 330", 950, 60.0),
                new CargoPlane("Boeing 747F", 8200, 12000.0, 112.0)
        );

        System.out.println("Створюємо авіакомпанію");
        Airline myAirline = new Airline("Ukrainian Skies", fleet);


        System.out.println("--- Початковий стан авіапарку ---");
        myAirline.printFleet();
//
//        System.out.println("1. Рахуємо загальну місткість та вантажопідйомність");
//        int totalPassengers = myAirline.calculateTotalPassengerCapacity();
//        double totalCargo = myAirline.calculateTotalCargoCapacity();
//        System.out.println("\n--- Загальні показники ---");
//        System.out.println("Загальна місткість пасажирів: " + totalPassengers);
//        System.out.printf("Загальна вантажопідйомність: %.1f т\n", totalCargo);
//
//        System.out.println("2. Демонструємо динамічний поліморфізм");
//        myAirline.runAllPreFlightChecks();
//
//        System.out.println("3. Сортуємо літаки за дальністю польоту (за зростанням)");
//        final List<Airplane> acs = myAirline.sortedByFlightRange("ACS");
//        System.out.println("\n--- Авіапарк, відсортований за дальністю польоту (за зростанням)---");
//        acs.forEach(System.out::println);
//
//        System.out.println("4. Сортуємо літаки за дальністю польоту (за спаданням)");
//        final List<Airplane> desc = myAirline.sortedByFlightRange("DESC");
//        System.out.println("\n--- Авіапарк, відсортований за дальністю польоту (за спаданням)---");
//        desc.forEach(System.out::println);
//
//        System.out.println("4. Шукаємо літаки за витратою пального");
//        double minFuel = 2000.0;
//        double maxFuel = 3000.0;
//        List<Airplane> economicalPlanes = myAirline.findPlanesByFuelConsumption(minFuel, maxFuel);
//        System.out.printf("\n--- Літаки з витратою пального від %.1f до %.1f л/100км ---\n", minFuel, maxFuel);
//        for (Airplane plane : economicalPlanes) {
//            System.out.println(plane);
//        }
    }
}