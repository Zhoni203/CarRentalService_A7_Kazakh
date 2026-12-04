
package kz.iitu.carrental.service;

import kz.iitu.carrental.model.Vehicle;

public class StandardPricingStrategy implements PricingStrategy {
    @Override public double calculatePrice(Vehicle vehicle, int days) {
        return vehicle.calculateBasePrice(days);
    }
}
