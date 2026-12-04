
package kz.iitu.carrental.model;

public class Car extends MotorVehicle {
    private final int seats;

    public Car(String id, String brand, String model, int year, double rate, String fuelType, int seats) {
        super(id, brand, model, year, rate, fuelType);
        if (seats < 2 || seats > 9) throw new IllegalArgumentException("Орын саны 2 мен 9 аралығында болуы керек.");
        this.seats = seats;
    }
    public int getSeats() { return seats; }
    @Override public String getType() { return "Car"; }
    @Override public double getTypeMultiplier() { return 1.0; }
}
