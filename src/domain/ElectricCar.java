package domain;

/**
 * Represents an electric car that uses charging-enabled parking spots.
 */
public class ElectricCar extends Vehicle {

    private static final long serialVersionUID = 1L;
    private static final double HOURLY_RATE = 3.0;

    /**
     * Creates a new ElectricCar instance.
     *
     * @param licensePlate vehicle license plate
     * @param brand        electric car brand
     * @param driverName   driver name
     */
    public ElectricCar(String licensePlate, String brand, String driverName) {
        super(licensePlate, brand, driverName);
    }

    @Override
    public double calculateParkingRate(int hours) {
        if (hours < 0) {
            throw new IllegalArgumentException("Hours cannot be negative.");
        }
        return Math.max(1, hours) * HOURLY_RATE;
    }

    @Override
    public String getVehicleType() {
        return "ElectricCar";
    }
}
