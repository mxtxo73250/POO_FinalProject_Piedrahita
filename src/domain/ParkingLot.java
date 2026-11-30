package domain;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class ParkingLot implements Serializable {

    private int capacity;                    // cupos totales
    private ArrayList<Ticket> activeTickets; // vehículos que están adentro ahora
    private ArrayList<Ticket> ticketHistory; // TODOS los tickets (activos y cerrados)
    private ArrayList<Vehicle> vehicles;      // registro de vehículos (CRUD)
    private Tariff tariff;

    public ParkingLot(int capacity) {
        this.capacity = capacity;
        this.activeTickets = new ArrayList<>();
        this.ticketHistory = new ArrayList<>();
        this.vehicles = new ArrayList<>();
        this.tariff = new Tariff();
    }

    public int getCapacity() {
        return capacity;
    }

    public Tariff getTariff() {
        return tariff;
    }

    // ----- Cupos -----

    public int getOccupiedSpaces() {
        return activeTickets.size();
    }

    public int getFreeSpaces() {
        return capacity - activeTickets.size();
    }

    public boolean hasFreeSpace() {
        return getFreeSpaces() > 0;
    }

    // ----- Entrada -----

    // Devuelve true si registró el ingreso, false si no hay cupo o la placa ya está adentro
    public boolean registerEntry(Ticket ticket) {
        if (!hasFreeSpace()) {
            return false;
        }
        if (findTicketByPlate(ticket.getVehicle().getLicensePlate()) != null) {
            return false;
        }
        // Un vehículo desactivado no puede ingresar
        Vehicle registered = findVehicleByPlate(ticket.getVehicle().getLicensePlate());
        if (registered != null && !registered.isActive()) {
            return false;
        }
        if (registered == null) {
            vehicles.add(ticket.getVehicle()); // si no estaba registrado, se registra solo
        }
        double rate = tariff.getRate(ticket.getVehicle().getVehicleType());
        ticket.setRatePerHour(rate);
        activeTickets.add(ticket);
        ticketHistory.add(ticket);
        return true;
    }

    // ----- Consultas -----

    // Buscar un ticket activo por la placa (sin importar mayúsculas ni espacios)
    public Ticket findTicketByPlate(String licensePlate) {
        for (Ticket ticket : activeTickets) {
            if (ticket.getVehicle().getLicensePlate().equalsIgnoreCase(licensePlate.trim())) {
                return ticket;
            }
        }
        return null; // null = ese vehículo no está adentro
    }

    // Copias de las listas, para que nadie de afuera las dañe
    public ArrayList<Ticket> getActiveTickets() {
        return new ArrayList<>(activeTickets);
    }

    public ArrayList<Ticket> getTicketHistory() {
        return new ArrayList<>(ticketHistory);
    }

    // ----- Búsquedas y filtros -----

    // ¿El vehículo tiene un ingreso activo ahora mismo?
    public boolean hasActiveEntry(String licensePlate) {
        return findTicketByPlate(licensePlate) != null;
    }

    // Búsqueda parcial: lista los vehículos cuya placa contiene el texto (lista vacía = sin resultados)
    public ArrayList<Vehicle> searchVehiclesByPlatePart(String part) {
        ArrayList<Vehicle> result = new ArrayList<>();
        for (Vehicle vehicle : vehicles) {
            if (vehicle.getLicensePlate().toUpperCase().contains(part.trim().toUpperCase())) {
                result.add(vehicle);
            }
        }
        return result;
    }

    // Filtra movimientos por fecha de ENTRADA entre "from" y "to" (incluidos) y por estado.
    // status: "ACTIVE", "CLOSED" o null para traer ambos. Lista vacía = sin resultados.
    public ArrayList<Ticket> filterTickets(LocalDateTime from, LocalDateTime to, String status) {
        ArrayList<Ticket> result = new ArrayList<>();
        for (Ticket ticket : ticketHistory) {
            boolean inRange = !ticket.getCheckInTime().isBefore(from)
                    && !ticket.getCheckInTime().isAfter(to);
            boolean statusOk = status == null || ticket.getStatus().equalsIgnoreCase(status);
            if (inRange && statusOk) {
                result.add(ticket);
            }
        }
        return result;
    }

    // ----- CRUD de vehículos -----

    // CREATE: registrar un vehículo. Devuelve false si la placa ya existe.
    public boolean registerVehicle(Vehicle vehicle) {
        if (findVehicleByPlate(vehicle.getLicensePlate()) != null) {
            return false;
        }
        vehicles.add(vehicle);
        return true;
    }

    // READ: buscar un vehículo por placa exacta (null si no existe)
    public Vehicle findVehicleByPlate(String licensePlate) {
        for (Vehicle vehicle : vehicles) {
            if (vehicle.getLicensePlate().equalsIgnoreCase(licensePlate.trim())) {
                return vehicle;
            }
        }
        return null;
    }

    // READ: listar todos los vehículos
    public ArrayList<Vehicle> getVehicles() {
        return new ArrayList<>(vehicles);
    }

    // UPDATE: modificar marca y conductor (la placa no se cambia porque es su identificador)
    public boolean updateVehicle(String licensePlate, String newBrand, String newDriverName) {
        Vehicle vehicle = findVehicleByPlate(licensePlate);
        if (vehicle == null) {
            return false;
        }
        vehicle.setBrand(newBrand);
        vehicle.setDriverName(newDriverName);
        return true;
    }

    // Saber si un vehículo tiene tickets en el historial
    public boolean hasMovements(String licensePlate) {
        for (Ticket ticket : ticketHistory) {
            if (ticket.getVehicle().getLicensePlate().equalsIgnoreCase(licensePlate.trim())) {
                return true;
            }
        }
        return false;
    }

    // DELETE: sin movimientos se elimina; con historial solo se desactiva.
    // Devuelve un texto que el menú puede mostrar.
    public String removeVehicle(String licensePlate) {
        Vehicle vehicle = findVehicleByPlate(licensePlate);
        if (vehicle == null) {
            return "No existe un vehículo con esa placa";
        }
        if (findTicketByPlate(licensePlate) != null) {
            return "No se puede eliminar: el vehículo está dentro del parqueadero";
        }
        if (hasMovements(licensePlate)) {
            vehicle.setActive(false);
            return "El vehículo tiene historial, se desactivó";
        }
        vehicles.remove(vehicle);
        return "Vehículo eliminado";
    }

    // Reactivar o desactivar un vehículo manualmente
    public boolean setVehicleActive(String licensePlate, boolean active) {
        Vehicle vehicle = findVehicleByPlate(licensePlate);
        if (vehicle == null) {
            return false;
        }
        vehicle.setActive(active);
        return true;
    }

    // ----- Reportes -----

    // Porcentaje de ocupación ahora mismo (0 a 100)
    public double getOccupancyPercentage() {
        if (capacity <= 0) {
            return 0;
        }
        return getOccupiedSpaces() * 100.0 / capacity;
    }

    // Apoyo a decisiones: ¿la ocupación llegó al 90% o más? (el menú muestra una alerta)
    public boolean isNearCapacity() {
        return getOccupancyPercentage() >= 90;
    }

    // Cuántos vehículos entraron en el período
    public int countEntriesBetween(LocalDateTime from, LocalDateTime to) {
        return filterTickets(from, to, null).size();
    }

    // Cuántos vehículos salieron en el período
    public int countExitsBetween(LocalDateTime from, LocalDateTime to) {
        int count = 0;
        for (Ticket ticket : ticketHistory) {
            LocalDateTime out = ticket.getCheckOutTime();
            if (out != null && !out.isBefore(from) && !out.isAfter(to)) {
                count++;
            }
        }
        return count;
    }

    // Dinero cobrado en el período (suma de los tickets cerrados que salieron en ese rango)
    public double getIncomeBetween(LocalDateTime from, LocalDateTime to) {
        double total = 0;
        for (Ticket ticket : ticketHistory) {
            LocalDateTime out = ticket.getCheckOutTime();
            if (out != null && !out.isBefore(from) && !out.isAfter(to)) {
                total += ticket.getTotalFee();
            }
        }
        return total;
    }

    // Reporte en texto de ocupación e ingresos del período
    public String generateReport(LocalDateTime from, LocalDateTime to) {
        return "REPORTE DEL " + from + " AL " + to + "\n"
                + "Entradas: " + countEntriesBetween(from, to) + "\n"
                + "Salidas: " + countExitsBetween(from, to) + "\n"
                + "Ingresos: " + getIncomeBetween(from, to) + "\n"
                + "Ocupación actual: " + getOccupiedSpaces() + "/" + capacity
                + " (" + getOccupancyPercentage() + "%)";
    }

    // ----- Salida -----

    public double processExit(String licensePlate, LocalDateTime checkOutTime) {
        Ticket ticket = findTicketByPlate(licensePlate);

        if (ticket != null) {
            ticket.setCheckOutTime(checkOutTime);
            int hours = ticket.calculateDuration();
            double totalFee = ticket.getVehicle().calculateParkingRate(hours, ticket.getRatePerHour());
            ticket.setTotalFee(totalFee);
            ticket.setStatus("CLOSED");

            activeTickets.remove(ticket); // libera el cupo; el ticket sigue en el historial
            return totalFee;
        }

        return -1; // la placa no estaba en el parqueadero
    }
}
