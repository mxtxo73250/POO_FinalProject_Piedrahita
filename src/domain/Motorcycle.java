package domain;

/**
 * Represents a motorcycle in the parking lot.
 */
public class Motorcycle extends Vehicle {

    public Motorcycle(String licensePlate, String brand, String driverName) {
        super(licensePlate, brand, driverName);
    }

    @Override
    public String getVehicleType() {
        return "Motorcycle";
    }
}
