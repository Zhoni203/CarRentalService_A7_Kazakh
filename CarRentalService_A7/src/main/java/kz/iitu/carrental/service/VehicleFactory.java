
package kz.iitu.carrental.service;

import kz.iitu.carrental.model.*;

public class VehicleFactory {
    private VehicleFactory() { }
    public static Vehicle create(String type, String id, String brand, String model,
                                 int year, double rate) {
        return switch (type.toLowerCase()) {
            case "car" -> new Car(id, brand, model, year, rate, "Petrol", 5);
            case "truck" -> new Truck(id, brand, model, year, rate, "Diesel", 3.0);
            case "motorcycle" -> new Motorcycle(id, brand, model, year, rate, "Petrol", 600);
            default -> throw new IllegalArgumentException("Белгісіз көлік түрі: " + type);
        };
    }
}
