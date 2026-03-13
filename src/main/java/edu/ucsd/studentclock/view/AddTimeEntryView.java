
package edu.ucsd.studentclock.view;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Text;
import javafx.stage.Stage;

/**
 * View responsible for manually adding a time entry.
 *
 * This form allows users to specify a start and end timestamp using
 * separate date and time inputs. The view exposes getters so the
 * Presenter can retrieve values and perform validation without
 * embedding business logic in the UI layer.
 */
public class AddTimeEntryView extends GridPane {

    /** Window that contains this form */
    private Stage stage;

    /** Primary actions available in the form */
    private Button addBtn = new Button("Add");
    private Button cancelBtn = new Button("Cancel");

    /**
     * Error label shown when the selected timestamps are invalid
     * (e.g., missing values or negative duration).
     */
    private Label errorLabel = new Label("Error: Invalid date or time");

    /** Start timestamp components */
    private DatePicker startDate;
    private ComboBox<String> startHour;
    private ComboBox<String> startMin;

    /** End timestamp components */
    private DatePicker endDate;
    private ComboBox<String> endHour;
    private ComboBox<String> endMin;

    public AddTimeEntryView(Stage stage) {
        this.stage = stage;

        /**
         * Generate selectable hour values (00–23).
         * Using formatted strings ensures consistent two-digit display.
         */
        ObservableList<String> hours = FXCollections.observableArrayList();
        for (int i = 0; i < 24; i++){
            hours.add(String.format("%02d", i));
        } 
        
        /**
         * Generate selectable minute values (00–59).
         * Restricting input prevents invalid manual entry.
         */
        ObservableList<String> mins = FXCollections.observableArrayList();
        for (int i = 0; i < 60; i++){
            mins.add(String.format("%02d", i));
        }

        startDate = new DatePicker();
        startHour = new ComboBox<>(hours);
        startMin = new ComboBox<>(mins);

        endDate = new DatePicker();
        endHour = new ComboBox<>(hours);
        endMin = new ComboBox<>(mins);

        /** Error message hidden until validation fails */
        errorLabel.setVisible(false);

        /**
         * ButtonBar ensures consistent button alignment across
         * different operating systems.
         */
        ButtonBar btnBar = new ButtonBar();
        btnBar.getButtons().addAll(addBtn, cancelBtn);

        /**
         * GridPane organizes the form inputs into rows and columns,
         * providing a structured and readable layout.
         */
        GridPane grid = new GridPane();
        grid.setStyle("-fx-background-color: #FFFFFF;");

        grid.setMinSize(550, 200); 
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(25, 25, 25, 25));

        grid.add(new Text("Start date"), 0, 0);
        grid.add(startDate, 1, 0);
        grid.add(new Text("Hour"), 2, 0);
        grid.add(startHour, 3, 0);
        grid.add(new Text("Min"), 4, 0);
        grid.add(startMin, 5, 0);

        grid.add(new Text("End date"), 0, 1);
        grid.add(endDate, 1, 1);
        grid.add(new Text("Hour"), 2, 1);
        grid.add(endHour, 3, 1);
        grid.add(new Text("Min"), 4, 1);
        grid.add(endMin, 5, 1);

        grid.add(errorLabel, 0, 2, 2, 1);
        grid.add(btnBar, 1, 3, 5, 1);

        Scene scene = new Scene(grid);
        stage.setTitle("Add Time Manually");
        stage.setScene(scene);
    }

    /** Displays the window containing the form */
    public void show() {
        stage.show();
    }

    /** Hides the window */
    public void hide() {
        stage.hide();
    }

    /** Displays the validation error message */
    public void showErrorMsg() {
        errorLabel.setVisible(true);
    }

    /** Hides the validation error message */
    public void hideErrorMsg() {
        errorLabel.setVisible(false);
    }

    /**
     * Clears all user input fields.
     * Typically called after successfully creating a time entry.
     */
    public void clearFields() {
        startDate.setValue(null);
        endDate.setValue(null);
        startHour.setValue(null);
        startMin.setValue(null);
        endHour.setValue(null);
        endMin.setValue(null);
    }

    /**
     * Returns the selected start date as a string.
     * Returns an empty string if no date was selected.
     */
    public String getStartDateString() {
        if (startDate.getValue() == null) {
            return "";
        }
        return startDate.getValue().toString();
    }

    /**
     * Returns the selected end date as a string.
     * Returns an empty string if no date was selected.
     */
    public String getEndDateString() {
        if (endDate.getValue() == null) return "";
        return endDate.getValue().toString();
    }

    /**
     * Constructs a full ISO-8601 timestamp string for the start time.
     * If any time component is missing, an empty string is returned.
     */
    public String constructStartTimestamp() {
        if (startHour.getValue() == null || startMin.getValue() == null) {
            return "";
        }
        return getStartDateString() + "T" + startHour.getValue() + ":" +
               startMin.getValue() + ":00Z";
    }

    /** Constructs a full ISO-8601 timestamp string for the end time */
    public String constructEndTimestamp() {
        return getEndDateString() + "T" + endHour.getValue() + ":" +
               endMin.getValue() + ":00Z";
    }
 
    /** Provides access to the Add button for attaching event handlers */
    public Button getAddBtn() {
        return addBtn;
    }

    /** Provides access to the Cancel button */
    public Button getCancelBtn() {
        return cancelBtn;
    }

    /**
     * Calculates the duration between the selected start and end timestamps.
     *
     * Returns:
     *  - duration in minutes if valid
     *  - -1 if timestamps are missing or the end occurs before the start
     *
     * The Presenter can use this return value to detect invalid input
     * without throwing runtime exceptions.
     */
    public double getDurationMinutes() {
        try {
            if (startDate.getValue() == null || endDate.getValue() == null || 
                startHour.getValue() == null || startMin.getValue() == null ||
                endHour.getValue() == null || endMin.getValue() == null) {
                return -1;
            }

            LocalDateTime start = LocalDateTime.of(
                startDate.getValue(), 
                LocalTime.of(
                    Integer.parseInt(startHour.getValue()),
                    Integer.parseInt(startMin.getValue())
                )
            );

            LocalDateTime end = LocalDateTime.of(
                endDate.getValue(), 
                LocalTime.of(
                    Integer.parseInt(endHour.getValue()),
                    Integer.parseInt(endMin.getValue())
                )
            );

            double diff = (double) ChronoUnit.MINUTES.between(start, end);

            if (diff < 0) {
                return -1;
            }

            return diff;

        } catch (Exception e) {
            return -1;
        }
    }
}