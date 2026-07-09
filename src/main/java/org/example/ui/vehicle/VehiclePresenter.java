package org.example.ui.vehicle;

import org.example.model.Vehicle;
import org.example.service.RentalService;
import org.example.service.ValidationException;

/** MVP Presenter for the vehicles screen. Contains no Vaadin code. */
public class VehiclePresenter {

    private final VehicleView view;
    private final RentalService service;

    public VehiclePresenter(VehicleView view, RentalService service) {
        this.view = view;
        this.service = service;
    }

    public void init() {
        refresh();
    }

    public void addNew() {
        view.editVehicle(new Vehicle());
    }

    public void edit(Vehicle vehicle) {
        if (vehicle == null) {
            view.closeEditor();
        } else {
            view.editVehicle(vehicle.copy());
        }
    }

    public void save(Vehicle vehicle) {
        try {
            boolean isNew = service.findVehicle(vehicle.getRegNumber()).isEmpty();
            service.saveVehicle(vehicle);
            view.showSuccess(isNew ? "Vehicle added." : "Vehicle updated.");
            view.closeEditor();
            refresh();
        } catch (ValidationException ex) {
            view.showError(ex.getMessage());
        }
    }

    public void delete(Vehicle vehicle) {
        try {
            service.deleteVehicle(vehicle.getRegNumber());
            view.showSuccess("Vehicle deleted.");
            view.closeEditor();
            refresh();
        } catch (ValidationException ex) {
            view.showError(ex.getMessage());
        }
    }

    private void refresh() {
        view.setVehicles(service.findVehicles());
    }
}
