package org.example.ui.vehicle;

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
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.validator.StringLengthValidator;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.example.model.Category;
import org.example.model.Vehicle;
import org.example.service.RentalService;
import org.example.ui.MainLayout;

import java.util.List;

/** MVP View implementation for vehicles. */
@Route(value = "vehicles", layout = MainLayout.class)
@PageTitle("Vehicles | Car Rental")
public class VehicleViewImpl extends VerticalLayout implements VehicleView {

    private final VehiclePresenter presenter;

    private final Grid<Vehicle> grid = new Grid<>(Vehicle.class, false);
    private final Binder<Vehicle> binder = new Binder<>(Vehicle.class);

    private final TextField regNumber = new TextField("Reg. number");
    private final TextField brand = new TextField("Brand");
    private final TextField model = new TextField("Model");
    private final ComboBox<Category> category = new ComboBox<>("Category");
    private final NumberField dailyRate = new NumberField("Base daily rate (€)");
    private final IntegerField mileage = new IntegerField("Mileage since service (km)");
    private final VerticalLayout editor = new VerticalLayout();

    private Vehicle current;

    public VehicleViewImpl(RentalService service) {
        this.presenter = new VehiclePresenter(this, service);
        setSizeFull();
        addClassName("view-root");

        H2 title = new H2("Vehicles");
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
        Button add = new Button("Add vehicle", e -> presenter.addNew());
        add.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        return new HorizontalLayout(add);
    }

    private void configureGrid() {
        grid.setSizeFull();
        grid.addColumn(Vehicle::getRegNumber).setHeader("Reg.").setAutoWidth(true);
        grid.addColumn(Vehicle::getBrand).setHeader("Brand").setAutoWidth(true);
        grid.addColumn(Vehicle::getModel).setHeader("Model").setAutoWidth(true);
        grid.addColumn(v -> v.getCategory().getLabel()).setHeader("Category").setAutoWidth(true);
        grid.addColumn(v -> String.format(java.util.Locale.US, "€%,.0f", v.getBaseDailyRate()))
                .setHeader("Daily rate").setAutoWidth(true);
        grid.addColumn(Vehicle::getMileageSinceLastService).setHeader("Mileage").setAutoWidth(true);
        // A status column rendered as a coloured badge component.
        grid.addComponentColumn(v -> {
            Span badge = new Span(v.isServiceDue() ? "Service due" : "Available");
            badge.addClassName(v.isServiceDue() ? "badge-danger" : "badge-ok");
            return badge;
        }).setHeader("Status").setAutoWidth(true);

        grid.asSingleSelect().addValueChangeListener(e -> presenter.edit(e.getValue()));
    }

    private void configureEditor() {
        editor.setPadding(false);
        editor.addClassName("editor-card");
        category.setItems(Category.values());
        category.setItemLabelGenerator(Category::getLabel);
        dailyRate.setStepButtonsVisible(true);
        mileage.setStepButtonsVisible(true);

        binder.forField(regNumber)
                .asRequired("Reg. number is required")
                .withValidator(new StringLengthValidator("2–12 characters", 2, 12))
                .bind(Vehicle::getRegNumber, Vehicle::setRegNumber);
        binder.forField(brand).asRequired("Brand is required")
                .bind(Vehicle::getBrand, Vehicle::setBrand);
        binder.forField(model).asRequired("Model is required")
                .bind(Vehicle::getModel, Vehicle::setModel);
        binder.forField(category).asRequired("Category is required")
                .bind(Vehicle::getCategory, Vehicle::setCategory);
        binder.forField(dailyRate).asRequired("Daily rate is required")
                .withValidator(rate -> rate != null && rate > 0, "Must be positive")
                .bind(Vehicle::getBaseDailyRate, Vehicle::setBaseDailyRate);
        binder.forField(mileage).asRequired("Mileage is required")
                .withValidator(m -> m != null && m >= 0, "Cannot be negative")
                .bind(Vehicle::getMileageSinceLastService, Vehicle::setMileageSinceLastService);

        Button save = new Button("Save", e -> save());
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button delete = new Button("Delete", e -> presenter.delete(current));
        delete.addThemeVariants(ButtonVariant.LUMO_ERROR);
        Button cancel = new Button("Cancel", e -> closeEditor());

        editor.add(regNumber, brand, model, category, dailyRate, mileage,
                new HorizontalLayout(save, delete, cancel));
    }

    private void save() {
        if (binder.writeBeanIfValid(current)) {
            presenter.save(current);
        } else {
            showError("Please fix the highlighted fields.");
        }
    }

    // ---------------------------------------------------- VehicleView contract

    @Override
    public void setVehicles(List<Vehicle> vehicles) {
        grid.setItems(vehicles);
    }

    @Override
    public void editVehicle(Vehicle vehicle) {
        this.current = vehicle;
        // Existing vehicles keep their (immutable) reg number.
        regNumber.setReadOnly(vehicle.getRegNumber() != null && !vehicle.getRegNumber().isBlank());
        binder.readBean(vehicle);
        editor.setVisible(true);
    }

    @Override
    public void closeEditor() {
        this.current = null;
        binder.readBean(null);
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
