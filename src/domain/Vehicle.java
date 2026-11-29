package domain;

import java.io.Serializable;

/**
 * Abstract base class that represents a vehicle in the parking lot.
 */
public abstract class Vehicle implements Serializable {

    private String licensePlate;
    private String brand;
    private String driverName;

    /**
     * Creates a new vehicle with its plate, brand, and driver name.
     */
    public Vehicle(String licensePlate, String brand, String driverName) {
        this.licensePlate = licensePlate;
        this.brand = brand;
        this.driverName = driverName;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public void setLicensePlate(String licensePlate) {
        if (licensePlate != null && !licensePlate.trim().isEmpty()) {
            this.licensePlate = licensePlate.trim();
        }
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        if (brand != null && !brand.trim().isEmpty()) {
            this.brand = brand.trim();
        }
    }

    public String getDriverName() {
        return driverName;
    }

    public void setDriverName(String driverName) {
        if (driverName != null && !driverName.trim().isEmpty()) {
            this.driverName = driverName.trim();
        }
    }

    /**
     * Calculates the parking fee based on the number of hours.
     */
    public abstract double calculateParkingRate(int hours);

    /**
     * Returns the type name of the vehicle.
     */
    public abstract String getVehicleType();
}
