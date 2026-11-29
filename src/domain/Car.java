package domain;

public class Car extends Vehicle {

    public Car(String licensePlate, String brand, String Driver_Name) {
        super(licensePlate, brand, Driver_Name);

    }

    @Override
    public final double calculateParkingRate(int hours) {
        
        return hours * 2.0; // Example rate calculation for a car
    }

}
