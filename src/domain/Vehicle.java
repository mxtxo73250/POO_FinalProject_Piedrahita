package domain;

import java.io.Serializable;

/**
 * Abstract base class representing a vehicle managed by the parking system.
 * Subclasses specialize parking rate calculations and vehicle type labels.
 */
public abstract class Vehicle implements Serializable {

    private static final long serialVersionUID = 1L;

    private String licensePlate;
    private String brand;
    private String driverName;

    /**
     * Creates a new vehicle with validated identification and driver details.
     *
     * @param licensePlate unique vehicle license plate
     * @param brand        vehicle manufacturer or brand
     * @param driverName   name of the vehicle's driver
     */
    public Vehicle(String licensePlate, String brand, String driverName) {
        setLicensePlate(licensePlate);
        setBrand(brand);
        setDriverName(driverName);
    }

    /**
     * Returns the vehicle license plate.
     *
     * @return normalized uppercase license plate
     */
    public String getLicensePlate() {
        return licensePlate;
    }

    /**
     * Updates the vehicle license plate after validating it is not blank.
     *
     * @param licensePlate new license plate
     */
    public void setLicensePlate(String licensePlate) {
        if (licensePlate == null || licensePlate.trim().isEmpty()) {
            throw new IllegalArgumentException("License plate cannot be null or empty.");
        }
        this.licensePlate = licensePlate.trim().toUpperCase();
    }

    /**
     * Returns the vehicle brand.
     *
     * @return vehicle brand
     */
    public String getBrand() {
        return brand;
    }

    /**
     * Updates the vehicle brand after validating it is not blank.
     *
     * @param brand new vehicle brand
     */
    public void setBrand(String brand) {
        if (brand == null || brand.trim().isEmpty()) {
            throw new IllegalArgumentException("Brand cannot be null or empty.");
        }
        this.brand = brand.trim();
    }

    /**
     * Returns the driver's name.
     *
     * @return driver name
     */
    public String getDriverName() {
        return driverName;
    }

    /**
     * Updates the driver's name after validating it is not blank.
     *
     * @param driverName new driver name
     */
    public void setDriverName(String driverName) {
        if (driverName == null || driverName.trim().isEmpty()) {
            throw new IllegalArgumentException("Driver name cannot be null or empty.");
        }
        this.driverName = driverName.trim();
    }

    /**
     * Calculates the total parking fee for the given duration in hours.
     *
     * @param hours number of parked hours (must be non-negative)
     * @return calculated parking fee
     */
    public abstract double calculateParkingRate(int hours);

    /**
     * Returns the display name of the specific vehicle category.
     *
     * @return vehicle type label
     */
    public abstract String getVehicleType();

    @Override
    public String toString() {
        return String.format("%s [%s] - %s (Driver: %s)",
                getVehicleType(), licensePlate, brand, driverName);
    }
}
