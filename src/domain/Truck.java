package domain;

/**
 * Represents a heavy truck in the parking lot.
 */
public class Truck extends Vehicle {

    private static final long serialVersionUID = 1L;
    private static final double HOURLY_RATE = 3.5;

    /**
     * Creates a new Truck instance.
     *
     * @param licensePlate vehicle license plate
     * @param brand        truck brand
     * @param driverName   driver name
     */
    public Truck(String licensePlate, String brand, String driverName) {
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
        return "Truck";
    }
}
