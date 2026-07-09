package org.example.model;

import java.util.Objects;

/**
 * A vehicle in the fleet.
 * <p>
 * Serialized form in the file database:
 * {@code VEHICLE;<regNumber>;<brand>;<model>;<category>;<baseDailyRate>;<mileageSinceLastService>}
 */
public class Vehicle {

    /** Mileage (km) since last service above which the car must be serviced before it can be rented. */
    public static final int SERVICE_DUE_KM = 15_000;

    private String regNumber;
    private String brand;
    private String model;
    private Category category;
    private double baseDailyRate;
    private int mileageSinceLastService;

    public Vehicle() {
        this.category = Category.ECONOMY;
    }

    public Vehicle(String regNumber, String brand, String model, Category category,
                   double baseDailyRate, int mileageSinceLastService) {
        this.regNumber = regNumber;
        this.brand = brand;
        this.model = model;
        this.category = category;
        this.baseDailyRate = baseDailyRate;
        this.mileageSinceLastService = mileageSinceLastService;
    }

    /** A car is unavailable for booking once it is due for service. */
    public boolean isServiceDue() {
        return mileageSinceLastService >= SERVICE_DUE_KM;
    }

    public String getRegNumber() {
        return regNumber;
    }

    public void setRegNumber(String regNumber) {
        this.regNumber = regNumber;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public double getBaseDailyRate() {
        return baseDailyRate;
    }

    public void setBaseDailyRate(double baseDailyRate) {
        this.baseDailyRate = baseDailyRate;
    }

    public int getMileageSinceLastService() {
        return mileageSinceLastService;
    }

    public void setMileageSinceLastService(int mileageSinceLastService) {
        this.mileageSinceLastService = mileageSinceLastService;
    }

    public Vehicle copy() {
        return new Vehicle(regNumber, brand, model, category, baseDailyRate, mileageSinceLastService);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Vehicle other)) return false;
        return Objects.equals(regNumber, other.regNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(regNumber);
    }

    @Override
    public String toString() {
        return brand + " " + model + " [" + regNumber + "]";
    }
}
