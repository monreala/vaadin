package org.example.ui.booking;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.validator.IntegerRangeValidator;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.example.model.Booking;
import org.example.model.Customer;
import org.example.model.Vehicle;
import org.example.service.RentalService;
import org.example.ui.MainLayout;

import java.util.ArrayList;
import java.util.List;

/** MVP View implementation for bookings. */
@Route(value = "bookings", layout = MainLayout.class)
@PageTitle("Bookings | Car Rental")
public class BookingViewImpl extends VerticalLayout implements BookingView {

    private final BookingPresenter presenter;

    private final Grid<BookingRow> grid = new Grid<>(BookingRow.class, false);
    private final Binder<Booking> binder = new Binder<>(Booking.class);

    private final ComboBox<Customer> customerBox = new ComboBox<>("Customer");
    private final ComboBox<Vehicle> vehicleBox = new ComboBox<>("Vehicle");
    private final IntegerField rentDays = new IntegerField("Rent days");
    private final Span pricePreview = new Span();
    private final VerticalLayout editor = new VerticalLayout();

    private List<Customer> customers = new ArrayList<>();
    private List<Vehicle> vehicles = new ArrayList<>();
    private Booking current;

    public BookingViewImpl(RentalService service) {
        this.presenter = new BookingPresenter(this, service);
        setSizeFull();
        addClassName("view-root");

        H2 title = new H2("Bookings");
        title.addClassName("page-title");

        add(title, toolbar(), new HorizontalLayout(grid, editor) {{
            setSizeFull();
            setFlexGrow(2, grid);
            setFlexGrow(1, editor);
        }});

        configureGrid();
        configureEditor();
        closeEditor();

        presenter.init();
    }

    private HorizontalLayout toolbar() {
        Button add = new Button("New booking", e -> presenter.addNew());
        add.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        return new HorizontalLayout(add);
    }

    private void configureGrid() {
        grid.setSizeFull();
        grid.addColumn(r -> r.booking().getBookingId()).setHeader("ID").setAutoWidth(true);
        grid.addColumn(BookingRow::customerName).setHeader("Customer").setAutoWidth(true);
        grid.addColumn(BookingRow::vehicleDesc).setHeader("Vehicle").setAutoWidth(true);
        grid.addColumn(BookingRow::category).setHeader("Category").setAutoWidth(true);
        grid.addColumn(BookingRow::rentDays).setHeader("Days").setAutoWidth(true);
        grid.addColumn(r -> String.format(java.util.Locale.US, "€%,.2f", r.totalPrice()))
                .setHeader("Total").setAutoWidth(true);
        grid.asSingleSelect().addValueChangeListener(
                e -> presenter.edit(e.getValue() == null ? null : e.getValue().booking()));
    }

    private void configureEditor() {
        editor.setPadding(false);
        editor.addClassName("editor-card");
        customerBox.setItemLabelGenerator(c -> c.getFullName() + " (#" + c.getId() + ")");
        vehicleBox.setItemLabelGenerator(v -> v + (v.isServiceDue() ? " — service due" : ""));
        rentDays.setStepButtonsVisible(true);
        rentDays.setMin(1);
        rentDays.setMax(60);

        binder.forField(customerBox)
                .asRequired("Choose a customer")
                .withConverter(Customer::getId, this::customerById)
                .bind(Booking::getCustomerId, Booking::setCustomerId);
        binder.forField(vehicleBox)
                .asRequired("Choose a vehicle")
                .withConverter(Vehicle::getRegNumber, this::vehicleByReg)
                .bind(Booking::getVehicleRegNumber, Booking::setVehicleRegNumber);
        binder.forField(rentDays)
                .asRequired("Rent days is required")
                .withValidator(new IntegerRangeValidator("Between 1 and 60", 1, 60))
                .bind(Booking::getRentDays, Booking::setRentDays);

        // Live price preview (delegates the formula to the presenter/service).
        vehicleBox.addValueChangeListener(e -> updatePreview());
        rentDays.addValueChangeListener(e -> updatePreview());
        pricePreview.getStyle().set("font-weight", "600");

        Button save = new Button("Save", e -> save());
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button delete = new Button("Delete", e -> presenter.delete(current));
        delete.addThemeVariants(ButtonVariant.LUMO_ERROR);
        Button cancel = new Button("Cancel", e -> closeEditor());

        editor.add(customerBox, vehicleBox, rentDays, pricePreview,
                new HorizontalLayout(save, delete, cancel));
    }

    private void updatePreview() {
        Vehicle v = vehicleBox.getValue();
        Integer days = rentDays.getValue();
        if (v == null || days == null || days < 1) {
            pricePreview.setText("");
            return;
        }
        pricePreview.setText(String.format(java.util.Locale.US, "Estimated total: €%,.2f",
                presenter.previewPrice(v.getRegNumber(), days)));
    }

    private Customer customerById(Integer id) {
        return customers.stream().filter(c -> c.getId().equals(id)).findFirst().orElse(null);
    }

    private Vehicle vehicleByReg(String reg) {
        return vehicles.stream().filter(v -> v.getRegNumber().equalsIgnoreCase(reg)).findFirst().orElse(null);
    }

    private void save() {
        if (binder.writeBeanIfValid(current)) {
            presenter.save(current);
        } else {
            showError("Please fix the highlighted fields.");
        }
    }

    // ---------------------------------------------------- BookingView contract

    @Override
    public void setBookings(List<BookingRow> rows) {
        grid.setItems(rows);
    }

    @Override
    public void setChoices(List<Customer> customers, List<Vehicle> vehicles) {
        this.customers = customers;
        this.vehicles = vehicles;
        customerBox.setItems(customers);
        vehicleBox.setItems(vehicles);
    }

    @Override
    public void editBooking(Booking booking) {
        this.current = booking;
        binder.readBean(booking);
        updatePreview();
        editor.setVisible(true);
    }

    @Override
    public void closeEditor() {
        this.current = null;
        binder.readBean(null);
        pricePreview.setText("");
        editor.setVisible(false);
        grid.deselectAll();
    }

    @Override
    public void showError(String message) {
        Notification n = Notification.show(message, 4000, Notification.Position.TOP_CENTER);
        n.addThemeVariants(NotificationVariant.LUMO_ERROR);
    }

    @Override
    public void showSuccess(String message) {
        Notification n = Notification.show(message, 2500, Notification.Position.TOP_CENTER);
        n.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }
}
