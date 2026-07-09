package org.example.ui.dashboard;

import java.util.Map;

/** MVP View contract for the dashboard (read-only analytics screen). */
public interface DashboardView {

    void showKpis(long customers, long vehicles, long bookings, double revenue, String topVehicle);

    void showRevenuePerCategory(Map<String, Double> data);

    void showBookingsPerCategory(Map<String, Double> data);

    void showFleetStatus(Map<String, Double> data);
}
