package airplanes;

/**
 * Абстрактний базовий клас, що представляє літак. Містить загальні для всіх літаків властивості.
 */
public class Airplane {

    private String model;
    private int maxFlightRange; // Максимальна дальність польоту в км
    private double fuelConsumption; // Витрата пального, л/100км
    private double cargoCapacity; // Вантажопідйомність в тоннах
    private int passengerCapacity; // Місткість пасажирів

    public Airplane(String model, int maxFlightRange, double fuelConsumption, double cargoCapacity, int passengerCapacity) {
        this.model = model;
        this.maxFlightRange = maxFlightRange;
        this.fuelConsumption = fuelConsumption;
        this.cargoCapacity = cargoCapacity;
        this.passengerCapacity = passengerCapacity;
    }

    /**
     * Повертає модель літака.
     */
    public String getModel() {
        return model;
    }

    /**
     * Повертає максимальну дальність польоту в км.
     */
    public int getMaxFlightRange() {
        return maxFlightRange;
    }

    /**
     * Повертає витрату пального в літрах на 100 км.
     */
    public double getFuelConsumption() {
        return fuelConsumption;
    }

    /**
     * Абстрактний метод для демонстрації поліморфізму. Кожен тип літака має виконати свою унікальну перевірку.
     */
    public void performPreFlightCheck() {
        System.out.println("Літак '" + this.getModel() + "': Перевірка тиску в салоні та обладнання для безпеки пасажирів.");
    }

    /**
     * Повертає вантажопідйомність в тоннах.
     */
    public double getCargoCapacity() {
        return cargoCapacity;
    }

    /**
     * Повертає місткість пасажирів.
     */
    public int getPassengerCapacity() {
        return passengerCapacity;
    }


    /**
     * %-15s - вирівнювання по лівому краю в полі шириною 15 символів %-5d - вирівнювання по лівому краю в полі шириною 5 символів %.1f -
     * форматування числа з плаваючою комою з одним знаком після коми
     *
     * @return
     */
    @Override
    public String toString() {
        return String.format("Модель: %-15s | Дальність: %-5d км | Витрата пального: %.1f л/100км",
                model, maxFlightRange, fuelConsumption);
    }
}
