package org.example.ui;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.component.icon.VaadinIcon;
import org.example.ui.booking.BookingViewImpl;
import org.example.ui.customer.CustomerViewImpl;
import org.example.ui.dashboard.DashboardViewImpl;
import org.example.ui.vehicle.VehicleViewImpl;

/**
 * The application frame shared by every view. {@link AppLayout} gives us a top
 * navbar with a drawer; each route below renders inside the layout's content
 * area. A view is attached to this layout via {@code @Route(layout = MainLayout.class)}.
 */
public class MainLayout extends AppLayout {

    public MainLayout() {
        setPrimarySection(Section.DRAWER);
        addToNavbar(new DrawerToggle(), brand());
        addToDrawer(new Scroller(nav()));
    }

    /** A simple two-tone wordmark with a square logo mark (no emoji). */
    private Component brand() {
        Span mark = new Span("CR");
        mark.addClassName("logo-mark");
        Span name = new Span("CarRental");
        name.addClassName("logo-text");
        Div logo = new Div(mark, name);
        logo.addClassName("app-logo");
        return logo;
    }

    private SideNav nav() {
        SideNav nav = new SideNav();
        nav.addItem(new SideNavItem("Dashboard", DashboardViewImpl.class,
                VaadinIcon.DASHBOARD.create()));
        nav.addItem(new SideNavItem("Customers", CustomerViewImpl.class,
                VaadinIcon.USERS.create()));
        nav.addItem(new SideNavItem("Vehicles", VehicleViewImpl.class,
                VaadinIcon.CAR.create()));
        nav.addItem(new SideNavItem("Bookings", BookingViewImpl.class,
                VaadinIcon.CALENDAR.create()));
        return nav;
    }
}
