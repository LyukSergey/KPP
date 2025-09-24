package airplanes;

/**
 * Клас, що представляє пасажирський літак. Наслідується від Airplane і додає місткість пасажирів.
 */
public class PassengerPlane extends Airplane {


    public PassengerPlane(String model, int maxFlightRange, double fuelConsumption, int passengerCapacity) {
        super(model, maxFlightRange, fuelConsumption, 0, passengerCapacity);
    }


    @Override
    public String toString() {
        return super.toString() + " | Пасажири: " + getPassengerCapacity();
    }
}
