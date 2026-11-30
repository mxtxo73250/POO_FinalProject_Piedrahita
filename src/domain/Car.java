package domain;

/**
 * Represents a standard car in the parking lot.
 */
public class Car extends Vehicle {

    public Car(String licensePlate, String brand, String driverName) {
        super(licensePlate, brand, driverName);
    }

    @Override
    public String getVehicleType() {
        return "Car";
    }
}
