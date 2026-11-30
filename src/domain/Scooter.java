package domain;

/**
 * Represents a scooter in the parking lot.
 */
public class Scooter extends Vehicle {

    public Scooter(String licensePlate, String brand, String driverName) {
        super(licensePlate, brand, driverName);
    }

    @Override
    public String getVehicleType() {
        return "Scooter";
    }
}
