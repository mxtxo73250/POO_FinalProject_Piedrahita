package domain;

import java.io.Serializable;
import java.util.HashMap;

/**
 * Guarda el precio por hora de cada tipo de vehículo.
 * La clave es el texto que devuelve getVehicleType() ("Car", "Truck", ...).
 */
public class Tariff implements Serializable {

    private HashMap<String, Double> rates;

    // Tarifas iniciales (las mismas que tenían las clases antes)
    public Tariff() {
        rates = new HashMap<>();
        rates.put("Car", 2.0);
        rates.put("ElectricCar", 3.0);
        rates.put("Motorcycle", 1.5);
        rates.put("Scooter", 1.0);
        rates.put("Truck", 3.5);
    }

    // Consultar la tarifa de un tipo. Devuelve -1 si el tipo no existe.
    public double getRate(String vehicleType) {
        if (rates.containsKey(vehicleType)) {
            return rates.get(vehicleType);
        }
        return -1;
    }

    // Modificar la tarifa de un tipo (debe ser mayor que 0)
    public boolean setRate(String vehicleType, double newRate) {
        if (rates.containsKey(vehicleType) && newRate > 0) {
            rates.put(vehicleType, newRate);
            return true;
        }
        return false;
    }

    // Listar todas las tarifas
    public HashMap<String, Double> getAllRates() {
        return new HashMap<>(rates); // copia, para que nadie dañe la original
    }
}
