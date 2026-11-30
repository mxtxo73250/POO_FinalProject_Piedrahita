package domain;

/**
 * Represents a truck in the parking lot.
 */
public class Truck extends Vehicle {

    public Truck(String licensePlate, String brand, String driverName) {
        super(licensePlate, brand, driverName);
    }

    @Override
    public String getVehicleType() {
        return "Truck";
    }
}
