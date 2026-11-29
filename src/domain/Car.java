package domain;

/**
 * Represents a standard car in the parking lot.
 */
public class Car extends Vehicle {

    public Car(String licensePlate, String brand, String driverName) {
        super(licensePlate, brand, driverName);
    }

    @Override
    public double calculateParkingRate(int hours) {
        if (hours <= 0) {
            return 2.0; // Minimum 1-hour charge
        }
        return hours * 2.0;
    }

    @Override
    public String getVehicleType() {
        return "Car";
    }
}
