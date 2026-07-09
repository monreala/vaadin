package org.example.ui.components;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;

/**
 * A KPI card: a coloured icon chip on the left, then an upper-case title and a
 * big value. Styled by the {@code .stat-card} rules in the theme; the
 * {@code accent} class (e.g. {@code "accent-blue"}) tints the icon chip.
 */
public class StatCard extends Div {

    private final Span value = new Span();

    public StatCard(String title, String initialValue, VaadinIcon icon, String accent) {
        addClassNames("stat-card", accent);

        Div iconChip = new Div(icon.create());
        iconChip.addClassName("stat-icon");

        Span titleSpan = new Span(title);
        titleSpan.addClassName("stat-title");
        value.addClassName("stat-value");
        value.setText(initialValue);

        Div text = new Div(titleSpan, value);
        text.addClassName("stat-text");

        add(iconChip, text);
    }

    public void setValue(String v) {
        value.setText(v);
    }
}
