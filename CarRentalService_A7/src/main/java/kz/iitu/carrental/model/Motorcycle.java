
package kz.iitu.carrental.model;

public class Motorcycle extends MotorVehicle {
    private final int engineCc;

    public Motorcycle(String id, String brand, String model, int year, double rate,
                      String fuelType, int engineCc) {
        super(id, brand, model, year, rate, fuelType);
        if (engineCc < 50) throw new IllegalArgumentException("Қозғалтқыш көлемі кемінде 50 cc болуы керек.");
        this.engineCc = engineCc;
    }
    public int getEngineCc() { return engineCc; }
    @Override public String getType() { return "Motorcycle"; }
    @Override public double getTypeMultiplier() { return 0.7; }
}
