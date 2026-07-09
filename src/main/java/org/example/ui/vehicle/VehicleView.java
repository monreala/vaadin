package org.example.ui.vehicle;

import org.example.model.Vehicle;

import java.util.List;

/** MVP View contract for the vehicles screen. See {@code CustomerView} for the rationale. */
public interface VehicleView {

    void setVehicles(List<Vehicle> vehicles);

    void editVehicle(Vehicle vehicle);

    void closeEditor();

    void showError(String message);

    void showSuccess(String message);
}
