
package kz.iitu.carrental.model;

public class Truck extends MotorVehicle {
    private final double loadCapacityTons;

    public Truck(String id, String brand, String model, int year, double rate,
                 String fuelType, double loadCapacityTons) {
        super(id, brand, model, year, rate, fuelType);
        if (loadCapacityTons <= 0) throw new IllegalArgumentException("Жүк көтерімділігі нөлден үлкен болуы керек.");
        this.loadCapacityTons = loadCapacityTons;
    }
    public double getLoadCapacityTons() { return loadCapacityTons; }
    @Override public String getType() { return "Truck"; }
    @Override public double getTypeMultiplier() { return 1.5; }
}
