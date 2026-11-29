package domain;

/**
 * Represents a scooter in the parking lot.
 */
public class Scooter extends Vehicle {

    public Scooter(String licensePlate, String brand, String driverName) {
        super(licensePlate, brand, driverName);
    }

    @Override
    public double calculateParkingRate(int hours) {
        if (hours <= 0) {
            return 1.0; // Minimum 1-hour charge
        }
        return hours * 1.0;
    }

    @Override
    public String getVehicleType() {
        return "Scooter";
    }
}
