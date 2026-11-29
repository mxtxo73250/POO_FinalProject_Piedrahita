package domain;

/**
 * Represents a truck in the parking lot.
 */
public class Truck extends Vehicle {

    public Truck(String licensePlate, String brand, String driverName) {
        super(licensePlate, brand, driverName);
    }

    @Override
    public double calculateParkingRate(int hours) {
        if (hours <= 0) {
            return 3.5; // Minimum 1-hour charge
        }
        return hours * 3.5;
    }

    @Override
    public String getVehicleType() {
        return "Truck";
    }
}
