package domain;

import java.io.Serializable;
import java.time.Duration;
import java.time.LocalDateTime;

public class Ticket implements Serializable {

    private static int counterId = 1;

    private String ticketId;
    private Vehicle vehicle;
    private LocalDateTime checkInTime;
    private LocalDateTime checkOutTime; // null mientras el vehículo siga adentro
    private double ratePerHour; // tarifa vigente al ingreso
    private double totalFee;
    private String status; // "ACTIVE" o "CLOSED"

    public Ticket(Vehicle vehicle, LocalDateTime checkInTime) {
        this.ticketId = "T-" + counterId++;
        this.vehicle = vehicle;
        this.checkInTime = checkInTime;
        this.checkOutTime = null;
        this.totalFee = 0.0;
        this.status = "ACTIVE";
    }

    public String getTicketId() {
        return ticketId;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public LocalDateTime getCheckInTime() {
        return checkInTime;
    }

    public LocalDateTime getCheckOutTime() {
        return checkOutTime;
    }

    public void setCheckOutTime(LocalDateTime checkOutTime) {
        if (checkOutTime.isBefore(checkInTime)) {
            throw new IllegalArgumentException("La salida no puede ser antes de la entrada");
        }
        this.checkOutTime = checkOutTime;
    }

    public double getRatePerHour() {
        return ratePerHour;
    }

    public void setRatePerHour(double ratePerHour) {
        this.ratePerHour = ratePerHour;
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

    // Horas a cobrar: se cobra por hora iniciada (2h30min cuenta como 3 horas)
    public int calculateDuration() {
        if (checkOutTime == null) {
            return 0; // todavía no ha salido
        }
        long minutes = Duration.between(checkInTime, checkOutTime).toMinutes();
        return (int) Math.max(1, Math.ceil(minutes / 60.0));
    }

    public static void updateCounter(int nextId) {
        if (nextId > counterId) {
            counterId = nextId;
        }
    }
}
