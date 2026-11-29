package domain;

import java.io.Serializable;

/**
 * Represents a parking ticket for a vehicle stay.
 */
public class Ticket implements Serializable {

    private static int counterId = 1;

    private String ticketId;
    private Vehicle vehicle;
    private int checkInTime;
    private int checkOutTime;
    private double totalFee;
    private String status;

    /**
     * Creates an active ticket when a vehicle enters the parking lot.
     */
    public Ticket(Vehicle vehicle, int checkInTime) {
        this.ticketId = "T-" + counterId++;
        this.vehicle = vehicle;
        this.checkInTime = checkInTime;
        this.checkOutTime = -1;
        this.totalFee = 0.0;
        this.status = "ACTIVE";
    }

    public String getTicketId() {
        return ticketId;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public int getCheckInTime() {
        return checkInTime;
    }

    public int getCheckOutTime() {
        return checkOutTime;
    }

    public void setCheckOutTime(int checkOutTime) {
        if (checkOutTime >= checkInTime) {
            this.checkOutTime = checkOutTime;
        }
    }

    public double getTotalFee() {
        return totalFee;
    }

    public void setTotalFee(double totalFee) {
        if (totalFee >= 0) {
            this.totalFee = totalFee;
        }
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Calculates the duration of the stay in hours.
     */
    public int calculateDuration() {
        if (checkOutTime < checkInTime) {
            return 0;
        }
        return checkOutTime - checkInTime;
    }

    /**
     * Updates the static counter so loaded tickets do not repeat IDs.
     */
    public static void updateCounter(int nextId) {
        if (nextId > counterId) {
            counterId = nextId;
        }
    }
}
