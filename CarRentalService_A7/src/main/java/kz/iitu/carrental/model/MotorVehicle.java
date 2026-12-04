
package kz.iitu.carrental.model;

public abstract class MotorVehicle extends Vehicle {
    private final String fuelType;

    protected MotorVehicle(String id, String brand, String model, int year,
                           double dailyRate, String fuelType) {
        super(id, brand, model, year, dailyRate);
        if (fuelType == null || fuelType.isBlank()) throw new IllegalArgumentException("Жанармай түрін көрсету қажет.");
        this.fuelType = fuelType;
    }

    public String getFuelType() { return fuelType; }
}
