package domain;

/**
 * Represents an electric car in the parking lot.
 */
public class ElectricCar extends Vehicle {

    public ElectricCar(String licensePlate, String brand, String driverName) {
        super(licensePlate, brand, driverName);
    }

    @Override
    public String getVehicleType() {
        return "ElectricCar";
    }
}
