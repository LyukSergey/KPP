package airlines;

import airplanes.Airplane;
import airplanes.CargoPlane;
import airplanes.PassengerPlane;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Клас, що представляє авіакомпанію та керує парком літаків.
 */
public class Airline {

    private String name;
    private List<Airplane> airplanes;

    public Airline(String name, List<Airplane> airplanes) {
        this.name = name;
        this.airplanes = new ArrayList<>(airplanes);
    }

    /**
     * Розраховує загальну місткість пасажирів усього авіапарку.
     *
     * @return Загальна кількість пасажирських місць.
     */
    public int calculateTotalPassengerCapacity() {
        int totalCapacity = 0;
        for (Airplane plane : airplanes) {
            totalCapacity += plane.getPassengerCapacity();
        }
        return totalCapacity;
    }

    /**
     * Розраховує загальну вантажопідйомність усього авіапарку.
     *
     * @return Загальна вантажопідйомність в тоннах.
     */
    public double calculateTotalCargoCapacity() {
        double totalCapacity = 0;
        for (Airplane plane : airplanes) {
            totalCapacity += plane.getCargoCapacity();
        }
        return totalCapacity;
    }


    /**
     * Повертає новий відсортований список літаків за максимальною дальністю польоту, не змінюючи початковий авіапарк.
     *
     * @return Новий список літаків, відсортований за зростанням дальності польоту.
     */
    public List<Airplane> sortedByFlightRange(String order) {
        // 1. Створюємо копію початкового списку, щоб не змінювати його.
        List<Airplane> sortedList = new ArrayList<>(this.airplanes);
        // 2. Сортуємо копію за допомогою алгоритму "бульбашкового сортування".
        int sortedLIstSize = sortedList.size();
        for (int i = 0; i < sortedLIstSize - 1; i++) {
            for (int j = 0; j < sortedLIstSize - i - 1; j++) {
//                System.out.println("Порівнюємо " + sortedList.get(j).getModel() + " і " + sortedList.get(j + 1).getModel());
                Airplane plane1 = sortedList.get(j);
                Airplane plane2 = sortedList.get(j + 1);

                if (order.equals("ACS") && (plane1.getMaxFlightRange() > plane2.getMaxFlightRange())) {
//                    System.out.println("i = " + i + " j = " + j + " Міняємо місцями " + plane1.getModel() + " і " + plane2.getModel());
                    // Міняємо елементи місцями в копії списку
                    sortedList.set(j, plane2);
                    sortedList.set(j + 1, plane1);
                } else if (order.equals("DESC") && plane1.getMaxFlightRange() < plane2.getMaxFlightRange()) {
//                    System.out.println("i = " + i + " j = " + j + " Міняємо місцями " + plane1.getModel() + " і " + plane2.getModel());
                    // Міняємо елементи місцями в копії списку
                    sortedList.set(j, plane2);
                    sortedList.set(j + 1, plane1);
                }
            }
        }
        // 3. Повертаємо новий, відсортований список.
        return sortedList;
    }

    /**
     * Знаходить літаки, витрата пального яких знаходиться в заданому діапазоні.
     *
     * @param minConsumption Мінімальна витрата (включно).
     * @param maxConsumption Максимальна витрата (включно).
     * @return Список літаків, що відповідають критеріям.
     */
    public List<Airplane> findPlanesByFuelConsumption(double minConsumption, double maxConsumption) {
        List<Airplane> foundPlanes = new ArrayList<>();
        for (Airplane plane : airplanes) {
            if (plane.getFuelConsumption() >= minConsumption && plane.getFuelConsumption() <= maxConsumption) {
                foundPlanes.add(plane);
            }
        }
        return foundPlanes;
    }

    /**
     * Метод для демонстрації динамічного поліморфізму. Викликає метод performPreFlightCheck() для кожного літака в парку. Java під час
     * виконання сама визначає, яку саме реалізацію методу (з PassengerPlane, CargoPlane чи SportsPlane) потрібно викликати.
     */
    public void runAllPreFlightChecks() {
        System.out.println("\n--- Запуск передпольотних перевірок для всіх літаків ---");
        for (Airplane plane : airplanes) {
            plane.performPreFlightCheck(); // Динамічний поліморфізм в дії
        }
    }

    public void printFleet() {
        System.out.println("Авіапарк компанії '" + this.name + "':");
        for (Airplane plane : airplanes) {
            System.out.println(plane);
        }
    }
}