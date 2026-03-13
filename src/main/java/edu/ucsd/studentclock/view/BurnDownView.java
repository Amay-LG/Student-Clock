package edu.ucsd.studentclock.view;

import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.util.StringConverter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * View responsible for displaying the Burn Down chart.
 *
 * The chart visualizes how many hours remain over time relative to
 * the expected work schedule. The x-axis represents time progression,
 * while the y-axis represents remaining hours.
 *
 * This class focuses only on rendering the chart and exposing UI
 * controls for the presenter to manipulate.
 */
public class BurnDownView extends BorderPane {

    /** Button used to switch between burn-down and priority views */
    private Button switchButton;

    /** Chart that visualizes remaining work over time */
    private LineChart<Number, Number> burnDownChart;

    /**
     * X-axis represents days elapsed since the starting date.
     * A custom formatter converts numeric offsets into readable dates.
     */
    private NumberAxis xAxis;

    /** Reference start date used to compute axis label formatting */
    private LocalDateTime startDate;

    public BurnDownView() {

        /**
         * Header container holding navigation controls.
         * Positioned at the top of the BorderPane.
         */
        HBox headerBox = new HBox(10);
        headerBox.setAlignment(Pos.CENTER);
        headerBox.setPadding(new Insets(20));

        switchButton = new Button("Show Priority");
        headerBox.getChildren().add(switchButton);

        /**
         * X-axis tracks days relative to the start date.
         * Auto-ranging allows the chart to dynamically scale
         * as new data points are added.
         */
        xAxis = new NumberAxis();
        xAxis.setLabel("Date");
        xAxis.setAutoRanging(true);

        /**
         * Y-axis tracks remaining hours for assignments.
         */
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Hours Remaining");
        yAxis.setAutoRanging(true);

        /**
         * Line chart visualizing the burn-down progression.
         * Symbols are enabled so individual data points are visible.
         */
        burnDownChart = new LineChart<>(xAxis, yAxis);
        burnDownChart.setTitle("Burn Down Chart - Big Picture");
        burnDownChart.setCreateSymbols(true);
        burnDownChart.setLegendVisible(true);

        this.setTop(headerBox);
        this.setCenter(burnDownChart);
    }

    /**
     * Sets the start date used for x-axis label formatting.
     *
     * The chart internally stores numeric values (day offsets),
     * but this formatter converts them into readable dates
     * relative to the provided start date.
     */
    public void setStartDate(LocalDateTime start) {
        this.startDate = start;

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd");

        /**
         * Custom formatter converts numeric axis values into
         * calendar dates relative to the start date.
         */
        xAxis.setTickLabelFormatter(new StringConverter<Number>() {

            @Override
            public String toString(Number dayOffset) {

                if (startDate == null) {
                    return dayOffset.toString();
                }

                LocalDateTime date =
                    startDate.plusDays(dayOffset.longValue());

                return formatter.format(date);
            }

            /**
             * Reverse conversion is not needed because the axis
             * only displays formatted labels and does not parse input.
             */
            @Override
            public Number fromString(String string) {
                return null;
            }
        });
    }

    /** Provides access to the view-switching button */
    public Button getSwitchButton() {
        return switchButton;
    }

    /** Provides access to the burn-down chart for data updates */
    public LineChart<Number, Number> getBurnDownChart() {
        return burnDownChart;
    }
}