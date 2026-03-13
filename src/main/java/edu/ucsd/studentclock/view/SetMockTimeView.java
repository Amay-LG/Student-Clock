package edu.ucsd.studentclock.view;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Text;
import javafx.stage.Stage;

/**
 * View used to configure a mock system time.
 *
 * The mock time feature allows developers or testers to simulate
 * different points in time for validating application behavior
 * without changing the system clock.
 *
 * This class only collects user input and exposes it to the presenter.
 */
public class SetMockTimeView extends GridPane {

    /** Window containing the mock time configuration form */
    private Stage stage;

    /** Button to reset the application time to the current system time */
    private Button currTimeBtn = new Button("Current Time");

    /** Button to apply the selected mock time */
    private Button setMockTimeBtn = new Button("Set Mock Time");

    /** Date and time input controls */
    private DatePicker date;
    private ComboBox<String> hour;
    private ComboBox<String> min;

    public SetMockTimeView(Stage stage) {
        this.stage = stage;

        /**
         * Generate selectable hour values (00–23).
         * Restricting input prevents invalid time entries.
         */
        ObservableList<String> hours = FXCollections.observableArrayList();
        for (int i = 0; i < 24; i++){
            hours.add(String.format("%02d", i));
        }

        /**
         * Generate selectable minute values (00–59).
         */
        ObservableList<String> mins = FXCollections.observableArrayList();
        for (int i = 0; i < 60; i++){
            mins.add(String.format("%02d", i));
        }

        date = new DatePicker();
        hour = new ComboBox<>(hours);
        min = new ComboBox<>(mins);

        /**
         * ButtonBar groups action buttons and keeps
         * the layout consistent across platforms.
         */
        ButtonBar btnBar = new ButtonBar();
        btnBar.getButtons().addAll(currTimeBtn, setMockTimeBtn);

        this.setStyle("-fx-background-color: #FFFFFF;");

        /**
         * GridPane organizes form inputs into a structured layout.
         */
        GridPane grid = new GridPane();
        grid.setMinSize(550, 200);
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(25, 25, 25, 25));

        grid.add(new Text("Start date"), 0, 0);
        grid.add(date, 1, 0);

        grid.add(new Text("Hour"), 2, 0);
        grid.add(hour, 3, 0);

        grid.add(new Text("Min"), 4, 0);
        grid.add(min, 5, 0);

        grid.add(btnBar, 1, 3, 5, 1);

        Scene scene = new Scene(grid);
        stage.setTitle("Set Mock Time");
        stage.setScene(scene);
    }

    /** Displays the mock time configuration window */
    public void show() {
        stage.show();
    }

    /** Hides the mock time configuration window */
    public void hide() {
        stage.hide();
    }

    /**
     * Clears all input fields so the form can be reused
     * after setting or resetting the mock time.
     */
    public void clearFields() {
        date.setValue(null);
        hour.setValue(null);
        min.setValue(null);
    }

    /**
     * Returns the selected date as a string.
     * Returns an empty string if no date was chosen.
     */
    public String getDateString() {
        if (date.getValue() == null) return "";
        return date.getValue().toString();
    }

    /** Provides access to the button that resets time to the system clock */
    public Button getCurrTimeBtn() {
        return currTimeBtn;
    }

    /** Provides access to the button that applies the mock time */
    public Button getSetMockTimeBtn() {
        return setMockTimeBtn;
    }

    /** Returns the selected hour value */
    public String getHour() {
        return hour.getValue();
    }

    /** Returns the selected minute value */
    public String getMinute() {
        return min.getValue();
    }
}

