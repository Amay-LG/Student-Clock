package edu.ucsd.studentclock.view;

import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.util.StringConverter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class BurnDownView extends BorderPane {
    private Button switchButton;
    private LineChart<Number, Number> burnDownChart;
    private NumberAxis xAxis;
    private LocalDateTime startDate;

    public BurnDownView() {
        HBox headerBox = new HBox(10);
        headerBox.setAlignment(Pos.CENTER);
        headerBox.setPadding(new Insets(20));
        switchButton = new Button("Show Priority");
        headerBox.getChildren().add(switchButton);

        // Create axes
        xAxis = new NumberAxis();
        xAxis.setLabel("Date");
        xAxis.setAutoRanging(true);

        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Hours Remaining");
        yAxis.setAutoRanging(true);

        // Create line chart
        burnDownChart = new LineChart<>(xAxis, yAxis);
        burnDownChart.setTitle("Burn Down Chart - Big Picture");
        burnDownChart.setCreateSymbols(true);
        burnDownChart.setLegendVisible(true);

        this.setTop(headerBox);
        this.setCenter(burnDownChart);
    }

    public void setStartDate(LocalDateTime start) {
        this.startDate = start;

        // Set up date formatter for x-axis labels
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd");
        xAxis.setTickLabelFormatter(new StringConverter<Number>() {
            @Override
            public String toString(Number dayOffset) {
                if (startDate == null) return dayOffset.toString();
                LocalDateTime date = startDate.plusDays(dayOffset.longValue());
                return formatter.format(date);
            }

            @Override
            public Number fromString(String string) {
                return null; // Not needed for display-only
            }
        });
    }

    public Button getSwitchButton() {
        return switchButton;
    }

    public LineChart<Number, Number> getBurnDownChart() {
        return burnDownChart;
    }
}
