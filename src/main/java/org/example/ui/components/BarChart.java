package org.example.ui.components;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;

import java.util.List;
import java.util.Map;

/**
 * A dependency-free horizontal bar chart built entirely from Vaadin
 * {@link Div}/{@link Span} elements. Each entry becomes a row whose fill width
 * is proportional to the largest value in the set. Bars are coloured from a
 * palette by default, or from an explicit key→colour map.
 * <p>
 * Using plain components (instead of the commercial Vaadin Charts add-on) keeps
 * the project buildable with no extra dependencies while still demonstrating
 * how to compose custom Vaadin components.
 */
public class BarChart extends Div {

    /** Pleasant, high-contrast categorical palette. */
    private static final List<String> PALETTE = List.of(
            "#2563eb", "#0ea5e9", "#14b8a6", "#8b5cf6", "#f59e0b", "#ef4444");

    private final Div rows = new Div();
    private final String unitPrefix;
    private final String unitSuffix;

    public BarChart(String title) {
        this(title, "", "");
    }

    /**
     * @param unitPrefix e.g. {@code "€"} for money
     * @param unitSuffix e.g. {@code " cars"}
     */
    public BarChart(String title, String unitPrefix, String unitSuffix) {
        this.unitPrefix = unitPrefix;
        this.unitSuffix = unitSuffix;
        addClassName("bar-chart");
        Div titleDiv = new Div();
        titleDiv.addClassName("chart-title");
        titleDiv.setText(title);
        add(titleDiv, rows);
    }

    /** Replaces the chart's data, colouring bars from the default palette. */
    public void setData(Map<String, Double> data) {
        setData(data, Map.of());
    }

    /** Replaces the chart's data, using {@code colorByKey} where present. */
    public void setData(Map<String, Double> data, Map<String, String> colorByKey) {
        rows.removeAll();
        if (data.isEmpty()) {
            Span empty = new Span("No data yet.");
            empty.addClassName("bar-label");
            rows.add(empty);
            return;
        }
        double max = data.values().stream().mapToDouble(Double::doubleValue).max().orElse(1);
        if (max <= 0) {
            max = 1;
        }
        int i = 0;
        for (Map.Entry<String, Double> e : data.entrySet()) {
            String color = colorByKey.getOrDefault(e.getKey(), PALETTE.get(i % PALETTE.size()));
            rows.add(row(e.getKey(), e.getValue(), max, color));
            i++;
        }
    }

    private Div row(String label, double value, double max, String color) {
        Div row = new Div();
        row.addClassName("bar-row");

        Span labelSpan = new Span(label);
        labelSpan.addClassName("bar-label");

        Div track = new Div();
        track.addClassName("bar-track");
        Div fill = new Div();
        fill.addClassName("bar-fill");
        int pct = (int) Math.round(value / max * 100.0);
        fill.getStyle().set("width", Math.max(pct, 2) + "%");
        fill.getStyle().set("background-color", color);
        track.add(fill);

        Span valueSpan = new Span(format(value));
        valueSpan.addClassName("bar-value");

        row.add(labelSpan, track, valueSpan);
        return row;
    }

    private String format(double value) {
        String num = (value == Math.floor(value))
                ? String.valueOf((long) value)
                : String.format(java.util.Locale.US, "%.2f", value);
        return unitPrefix + num + unitSuffix;
    }
}
