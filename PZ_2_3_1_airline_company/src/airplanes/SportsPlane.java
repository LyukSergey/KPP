package airplanes;

/**
 * Клас, що представляє спортивний літак.
 */
public class SportsPlane extends Airplane {

    public SportsPlane(String model, int maxFlightRange, double fuelConsumption) {
        super(model, maxFlightRange, fuelConsumption, 0, 0);
    }

    @Override
    public String toString() {
        return super.toString() + " | Спортивний літак";
    }
}
