package domain;

/**
 * Represents a standard combustion car in the parking lot.
 */
public class Car extends Vehicle {

    private static final long serialVersionUID = 1L;
    private static final double HOURLY_RATE = 2.0;

    /**
     * Creates a new Car instance.
     *
     * @param licensePlate vehicle license plate
     * @param brand        car brand
     * @param driverName   driver name
     */
    public Car(String licensePlate, String brand, String driverName) {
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
        return "Car";
    }
}
