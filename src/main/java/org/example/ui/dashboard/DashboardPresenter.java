package org.example.ui.dashboard;

import org.example.model.Vehicle;
import org.example.service.RentalService;

/** MVP Presenter for the dashboard. */
public class DashboardPresenter {

    private final DashboardView view;
    private final RentalService service;

    public DashboardPresenter(DashboardView view, RentalService service) {
        this.view = view;
        this.service = service;
    }

    public void init() {
        String topVehicle = service.topEarningVehicle().map(Vehicle::toString).orElse("—");
        view.showKpis(
                service.findCustomers().size(),
                service.findVehicles().size(),
                service.findBookings().size(),
                service.totalRevenue(),
                topVehicle);
        view.showRevenuePerCategory(service.revenuePerCategory());
        view.showBookingsPerCategory(service.bookingsPerCategory());
        view.showFleetStatus(service.fleetStatus());
    }
}
