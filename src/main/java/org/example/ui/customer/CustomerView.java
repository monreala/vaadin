package org.example.ui.customer;

import org.example.model.Customer;

import java.util.List;

/**
 * MVP <b>View</b> contract for the customers screen.
 * <p>
 * This interface is the boundary between the (passive) view and the presenter.
 * The presenter only ever talks to these methods, so it has no compile-time
 * dependency on Vaadin at all — which is exactly what makes the business logic
 * unit-testable with a mock view. The concrete {@link CustomerViewImpl}
 * implements it with real Vaadin components.
 */
public interface CustomerView {

    /** Render the given rows in the grid. */
    void setCustomers(List<Customer> customers);

    /** Open the editor bound to the given customer (a fresh instance for "add new"). */
    void editCustomer(Customer customer);

    /** Hide the editor. */
    void closeEditor();

    void showError(String message);

    void showSuccess(String message);
}
