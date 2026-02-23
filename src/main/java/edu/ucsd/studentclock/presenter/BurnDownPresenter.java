package edu.ucsd.studentclock.presenter;

import edu.ucsd.studentclock.view.BurnDownView;
import edu.ucsd.studentclock.model.Model;
import edu.ucsd.studentclock.model.Assignment;
import edu.ucsd.studentclock.model.ChartPoint;
import javafx.scene.chart.XYChart;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class BurnDownPresenter extends AbstractPresenter<BurnDownView> {
    private Runnable onSwitch;
    XYChart.Series<Number, Number> idealSeries;
    XYChart.Series<Number, Number> actualSeries;
    private LocalDateTime startDate;

    public BurnDownPresenter(Model model, BurnDownView view) {
        super(model, view);
        this.view.getSwitchButton().setOnAction(e -> {
            if (onSwitch != null) {
                onSwitch.run();
            }
        });
    }

    public void setOnSwitch(Runnable action) {
        this.onSwitch = action;
    }

    @Override
    public String getViewTitle() {
        return "Burn Down View";
    }

    public void updateView() {
        // Clear existing data
        view.getBurnDownChart().getData().clear();

        // getting data from model
        
        List<ChartPoint> idealPoints = model.getExpChartPoints();
        List<ChartPoint> actualPoints = model.getChartPoints();

        if (idealPoints == null || actualPoints == null) {
            return;
        }

        // Set the start date for the view (for axis label formatting)
        startDate = idealPoints.get(0).getDate();
        view.setStartDate(startDate);

        idealSeries = new XYChart.Series<>();
        idealSeries.setName("Ideal rate of progression");
        actualSeries = new XYChart.Series<>();
        actualSeries.setName("Actual rate of progression");

        System.out.println("=== IDEAL POINTS ===");
        System.out.println("Start date: " + startDate);
        for (ChartPoint point : idealPoints) {
            LocalDateTime date = point.getDate();
            double dayOffset = getDayOffset(date);
            double hours = point.getHours();

            System.out.println("Ideal: Day " + dayOffset + " (" + dateTimeFormatter(date) + " @ " + date.toLocalTime() + ") = " + hours + " hrs");
            idealSeries.getData().add(new XYChart.Data<>(dayOffset, hours));
        }

        System.out.println("\n=== ACTUAL POINTS ===");
        for (ChartPoint point : actualPoints) {
            LocalDateTime date = point.getDate();
            double dayOffset = getDayOffset(date);
            double hours = point.getHours();

            System.out.println("Actual: Day " + dayOffset + " (" + dateTimeFormatter(date) + " @ " + date.toLocalTime() + ") = " + hours + " hrs (course " + point.getCourseId() + ", start=" + point.getStart() + ")");
            actualSeries.getData().add(new XYChart.Data<>(dayOffset, hours));
        }

        view.getBurnDownChart().getData().add(actualSeries);
        view.getBurnDownChart().getData().add(idealSeries);
    }

    private double getDayOffset(LocalDateTime date) {
        if (startDate == null) return 0;
        return ChronoUnit.HOURS.between(startDate, date) / 24.0;
    }

    private Instant parseDate(String date) {
        if (!date.endsWith("Z")) {
            date = date + "Z";
        }
        return Instant.parse(date);
    }

    private String dateTimeFormatter(LocalDateTime date) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd");
        return formatter.format(date);
    }
}
