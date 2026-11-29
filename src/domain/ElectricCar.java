package domain;

/**
 * Represents an electric car in the parking lot.
 */
public class ElectricCar extends Vehicle {

    public ElectricCar(String licensePlate, String brand, String driverName) {
        super(licensePlate, brand, driverName);
    }

    @Override
    public double calculateParkingRate(int hours) {
        if (hours <= 0) {
            return 3.0; // Minimum 1-hour charge
        }
        return hours * 3.0;
    }

    @Override
    public String getVehicleType() {
        return "ElectricCar";
    }
}
