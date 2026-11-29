package domain;

import java.util.ArrayList;

public class ParkingLot {
    // Colección para guardar los tickets activos de los vehículos estacionados
    private ArrayList<Ticket> activeTickets;

    public ParkingLot() {
        this.activeTickets = new ArrayList<>();
    }

    // CREATE: Registrar entrada (guarda el ticket que ya trae al vehículo adentro)
    public void registerEntry(Ticket ticket) {
        activeTickets.add(ticket);
    }

    // READ: Buscar un ticket activo por la placa del vehículo
    public Ticket findTicketByPlate(String licensePlate) {
        for (Ticket ticket : activeTickets) {
            if (ticket.getVehicle().getLicensePlate().equalsIgnoreCase(licensePlate)) {
                return ticket;
            }
        }
        return null; // Retorna null si no encuentra el carro adentro
    }

    // READ: Obtener todos los tickets activos (útil para listar los carros en el menú)
    public ArrayList<Ticket> getActiveTickets() {
        return activeTickets;
    }

    // DELETE / UPDATE: Procesar la salida, calcular cobro y sacar el ticket de la lista activa
    public double processExit(String licensePlate, int checkOutTime) {
        Ticket ticket = findTicketByPlate(licensePlate);
        
        if (ticket != null) {
            ticket.setCheckOutTime(checkOutTime); // Actualiza la hora de salida
            int hours = ticket.calculateDuration(); // Resta las horas
            double totalFee = ticket.getVehicle().calculateParkingRate(hours); // Polimorfismo puro
            ticket.setTotalFee(totalFee);
            ticket.setStatus("PAID");
            
            activeTickets.remove(ticket); // Lo saca de los carros actualmente estacionados
            return totalFee;
        }
        
        return -1; // Indicador de que la placa no estaba en el parqueadero
    }
}