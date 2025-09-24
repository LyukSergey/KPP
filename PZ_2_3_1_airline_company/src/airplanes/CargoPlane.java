package airplanes;

/**
 * Клас, що представляє вантажний літак. Наслідується від Airplane і додає вантажопідйомність.
 */
public class CargoPlane extends Airplane {

    public CargoPlane(String model, int maxFlightRange, double fuelConsumption, double cargoCapacity) {
        super(model, maxFlightRange, fuelConsumption, cargoCapacity, 0);
    }

    @Override
    public String toString() {
        return super.toString() + " | Вантаж: " + getCargoCapacity() + " т";
    }
}
