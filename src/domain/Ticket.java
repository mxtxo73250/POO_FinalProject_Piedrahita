package domain;

import java.io.Serializable;

/**
 * Represents a parking stay ticket linking a vehicle's check-in, check-out,
 * calculated fee, and lifecycle status.
 */
public class Ticket implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_PAID = "PAID";
    public static final String STATUS_CANCELLED = "CANCELLED";

    private static int counterId = 1;

    private final String ticketId;
    private final Vehicle vehicle;
    private final int checkInTime;
    private int checkOutTime;
    private double totalFee;
    private String status;
    private String cancellationReason;

    /**
     * Creates an active parking ticket for a vehicle entering the lot.
     *
     * @param vehicle     parked vehicle (must not be null)
     * @param checkInTime entry hour (0 to 23 or non-negative hour index)
     */
    public Ticket(Vehicle vehicle, int checkInTime) {
        if (vehicle == null) {
            throw new IllegalArgumentException("Vehicle cannot be null.");
        }
        if (checkInTime < 0) {
            throw new IllegalArgumentException("Check-in time cannot be negative.");
        }
        this.ticketId = "T-" + counterId++;
        this.vehicle = vehicle;
        this.checkInTime = checkInTime;
        this.checkOutTime = -1;
        this.totalFee = 0.0;
        this.status = STATUS_ACTIVE;
        this.cancellationReason = "";
    }

    /**
     * Synchronizes the static ticket counter after loading persisted tickets.
     *
     * @param nextId next numeric ID to assign
     */
    public static void syncCounter(int nextId) {
        if (nextId > counterId) {
            counterId = nextId;
        }
    }

    /**
     * Returns the current next ID value for persistence inspection.
     *
     * @return current counter value
     */
    public static int getCounterId() {
        return counterId;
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

    public double getTotalFee() {
        return totalFee;
    }

    public String getStatus() {
        return status;
    }

    public String getCancellationReason() {
        return cancellationReason;
    }

    public boolean isActive() {
        return STATUS_ACTIVE.equals(status);
    }

    /**
     * Completes the ticket at vehicle exit, calculating the fee polymorphically.
     *
     * @param checkOutTime exit hour (must be greater than or equal to check-in time)
     * @return total parking fee charged
     */
    public double closeTicket(int checkOutTime) {
        if (!isActive()) {
            throw new IllegalStateException("Only active tickets can be closed.");
        }
        if (checkOutTime < checkInTime) {
            throw new IllegalArgumentException("Check-out time cannot be earlier than check-in time.");
        }
        this.checkOutTime = checkOutTime;
        int hours = calculateDuration();
        this.totalFee = vehicle.calculateParkingRate(hours);
        this.status = STATUS_PAID;
        return this.totalFee;
    }

    /**
     * Cancels an active ticket with a recorded reason instead of deleting it.
     *
     * @param reason non-empty explanation for the cancellation
     */
    public void cancel(String reason) {
        if (!isActive()) {
            throw new IllegalStateException("Only active tickets can be cancelled.");
        }
        if (reason == null || reason.trim().isEmpty()) {
            throw new IllegalArgumentException("Cancellation reason cannot be empty.");
        }
        this.status = STATUS_CANCELLED;
        this.cancellationReason = reason.trim();
        this.totalFee = 0.0;
    }

    /**
     * Calculates the duration of the stay in hours.
     *
     * @return duration in hours
     */
    public int calculateDuration() {
        if (checkOutTime < 0) {
            throw new IllegalStateException("Cannot calculate duration before check-out.");
        }
        return checkOutTime - checkInTime;
    }

    @Override
    public String toString() {
        return String.format("%s | %s | In: %d | Out: %s | Fee: $%.2f | Status: %s",
                ticketId,
                vehicle.getLicensePlate(),
                checkInTime,
                checkOutTime >= 0 ? String.valueOf(checkOutTime) : "-",
                totalFee,
                status);
    }
}
