package domain;

public class Motorcycle extends Vehicle {


    public Motorcycle(String licensePlate, String brand, String Driver_Name) {
        super(licensePlate, brand, Driver_Name);
    }

    @Override
    public final double calculateParkingRate(int hours) {
        return hours * 1.5; // Example rate calculation for a motorcycle
    }
}

