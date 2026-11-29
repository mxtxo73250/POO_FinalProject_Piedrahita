package domain;

/**
 * Represents a motorcycle in the parking lot.
 */
public class Motorcycle extends Vehicle {

    public Motorcycle(String licensePlate, String brand, String driverName) {
        super(licensePlate, brand, driverName);
    }

    @Override
    public double calculateParkingRate(int hours) {
        if (hours <= 0) {
            return 1.5; // Minimum 1-hour charge
        }
        return hours * 1.5;
    }

    @Override
    public String getVehicleType() {
        return "Motorcycle";
    }
}
