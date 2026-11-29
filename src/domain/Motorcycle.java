package domain;

/**
 * Represents a motorcycle in the parking lot.
 */
public class Motorcycle extends Vehicle {

    private static final long serialVersionUID = 1L;
    private static final double HOURLY_RATE = 1.5;

    /**
     * Creates a new Motorcycle instance.
     *
     * @param licensePlate vehicle license plate
     * @param brand        motorcycle brand
     * @param driverName   driver name
     */
    public Motorcycle(String licensePlate, String brand, String driverName) {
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
        return "Motorcycle";
    }
}
