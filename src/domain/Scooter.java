package domain;

/**
 * Represents a scooter in the parking lot.
 */
public class Scooter extends Vehicle {

    private static final long serialVersionUID = 1L;
    private static final double HOURLY_RATE = 1.0;

    /**
     * Creates a new Scooter instance.
     *
     * @param licensePlate vehicle license plate
     * @param brand        scooter brand
     * @param driverName   driver name
     */
    public Scooter(String licensePlate, String brand, String driverName) {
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
        return "Scooter";
    }
}
