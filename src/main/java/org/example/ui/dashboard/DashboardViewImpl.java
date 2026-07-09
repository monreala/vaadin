package org.example.ui.dashboard;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.example.service.RentalService;
import org.example.ui.MainLayout;
import org.example.ui.components.BarChart;
import org.example.ui.components.StatCard;

import java.util.Map;

/**
 * MVP View implementation for the dashboard: a row of KPI cards plus three
 * bar charts. It is read-only, so it exposes only "show…" methods; the
 * presenter fills them once on load.
 */
@Route(value = "", layout = MainLayout.class)
@PageTitle("Dashboard | Car Rental")
public class DashboardViewImpl extends VerticalLayout implements DashboardView {

    private final DashboardPresenter presenter;

    private final StatCard customersCard = new StatCard("Customers", "0", VaadinIcon.USERS, "accent-blue");
    private final StatCard vehiclesCard = new StatCard("Vehicles", "0", VaadinIcon.CAR, "accent-teal");
    private final StatCard bookingsCard = new StatCard("Bookings", "0", VaadinIcon.CALENDAR, "accent-violet");
    private final StatCard revenueCard = new StatCard("Total revenue", "€0", VaadinIcon.WALLET, "accent-green");
    private final StatCard topVehicleCard = new StatCard("Top earner", "—", VaadinIcon.TROPHY, "accent-amber");

    private final BarChart revenueChart = new BarChart("Revenue by category", "€", "");
    private final BarChart bookingsChart = new BarChart("Bookings by category", "", "");
    private final BarChart fleetChart = new BarChart("Fleet status", "", " cars");

    public DashboardViewImpl(RentalService service) {
        this.presenter = new DashboardPresenter(this, service);
        setSizeFull();
        addClassName("view-root");

        H2 title = new H2("Dashboard");
        title.addClassName("page-title");
        Paragraph subtitle = new Paragraph("Overview of customers, fleet and bookings");
        subtitle.addClassName("page-subtitle");
        Div header = new Div(title, subtitle);
        header.addClassName("page-header");
        add(header);

        FlexLayout kpis = new FlexLayout(customersCard, vehiclesCard, bookingsCard,
                revenueCard, topVehicleCard);
        kpis.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        kpis.getStyle().set("gap", "var(--lumo-space-m)");
        kpis.setWidthFull();

        FlexLayout charts = new FlexLayout(revenueChart, bookingsChart, fleetChart);
        charts.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        charts.getStyle().set("gap", "var(--lumo-space-m)");
        charts.setWidthFull();

        add(kpis, charts);

        presenter.init();
    }

    // --------------------------------------------------- DashboardView contract

    @Override
    public void showKpis(long customers, long vehicles, long bookings, double revenue, String topVehicle) {
        customersCard.setValue(String.valueOf(customers));
        vehiclesCard.setValue(String.valueOf(vehicles));
        bookingsCard.setValue(String.valueOf(bookings));
        revenueCard.setValue(String.format(java.util.Locale.US, "€%,.2f", revenue));
        topVehicleCard.setValue(topVehicle);
    }

    @Override
    public void showRevenuePerCategory(Map<String, Double> data) {
        revenueChart.setData(data);
    }

    @Override
    public void showBookingsPerCategory(Map<String, Double> data) {
        bookingsChart.setData(data);
    }

    @Override
    public void showFleetStatus(Map<String, Double> data) {
        fleetChart.setData(data, Map.of(
                "Available", "#16a34a",
                "Service due", "#ef4444"));
    }
}
