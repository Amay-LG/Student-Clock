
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

public class AddTimeEntryView extends GridPane {

    private Stage stage;
    private Button addBtn = new Button("Add");
    private Button cancelBtn = new Button("Cancel");
    private Label errorLabel = new Label("Error: Invalid date or time");

    private DatePicker startDate;
    private ComboBox<String> startHour;
    private ComboBox<String> startMin;
    private DatePicker endDate;
    private ComboBox<String> endHour;
    private ComboBox<String> endMin;

    public AddTimeEntryView(Stage stage) {
        this.stage = stage;

        ObservableList<String> hours = FXCollections.observableArrayList();
        for (int i = 0; i < 24; i++){
            hours.add(String.format("%02d", i));
        } 
        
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

        errorLabel.setVisible(false);

        ButtonBar btnBar = new ButtonBar();
        btnBar.getButtons().addAll(addBtn, cancelBtn);

        this.setStyle("-fx-background-color: #FFFFFF;");

        this.setMinSize(550, 200); 
        this.setAlignment(Pos.CENTER);
        this.setHgap(10);
        this.setVgap(10);
        this.setPadding(new Insets(25, 25, 25, 25));

        this.add(new Text("Start date"), 0, 0);
        this.add(startDate, 1, 0);
        this.add(new Text("Hour"), 2, 0);
        this.add(startHour, 3, 0);
        this.add(new Text("Min"), 4, 0);
        this.add(startMin, 5, 0);

        this.add(new Text("End date"), 0, 1);
        this.add(endDate, 1, 1);
        this.add(new Text("Hour"), 2, 1);
        this.add(endHour, 3, 1);
        this.add(new Text("Min"), 4, 1);
        this.add(endMin, 5, 1);

        this.add(errorLabel, 0, 2, 2, 1);
        this.add(btnBar, 1, 3, 5, 1);

        Scene scene = new Scene(this);
        stage.setTitle("Add Time Manually");
        stage.setScene(scene);
    }

    public void show() {
        stage.show();
    }

    public void hide() {
        stage.hide();
    }

    public void showErrorMsg() {
        errorLabel.setVisible(true);
    }

    public void hideErrorMsg() {
        errorLabel.setVisible(false);
    }

    public void clearFields() {
        startDate.setValue(null);
        endDate.setValue(null);
        startHour.setValue(null);
        startMin.setValue(null);
        endHour.setValue(null);
        endMin.setValue(null);
    }

    public String getStartDateString() {
        if (startDate.getValue() == null) {
            System.out.println("DEBUG: View: Start date value null");
            return "";
        }
        return startDate.getValue().toString();
    }

    public String getEndDateString() {
        if (endDate.getValue() == null) return "";
        return endDate.getValue().toString();
    }

    public String constructStartTimestamp() {
        System.out.println("DEBUG: View construct start timestamp: " + getStartDateString());
        if (startHour.getValue() == null || startMin.getValue() == null) {
            return "";
        }
        return getStartDateString() + "T" + startHour.getValue() + ":" + startMin.getValue() + ":00Z";
    }

    public String constructEndTimestamp() {
        return getEndDateString() + "T" + endHour.getValue() + ":" + endMin.getValue() + ":00Z";
    }
 
    public Button getAddBtn() {
        return addBtn;
    }

    public Button getCancelBtn() {
        return cancelBtn;
    }

    public double getDurationMinutes() {
        try {
            if (startDate.getValue() == null || endDate.getValue() == null || 
                startHour.getValue() == null || startMin.getValue() == null ||
                endHour.getValue() == null || endMin.getValue() == null) {
                return -1;
            }

            LocalDateTime start = LocalDateTime.of(
                startDate.getValue(), 
                LocalTime.of(Integer.parseInt(startHour.getValue()), Integer.parseInt(startMin.getValue()))
            );

            LocalDateTime end = LocalDateTime.of(
                endDate.getValue(), 
                LocalTime.of(Integer.parseInt(endHour.getValue()), Integer.parseInt(endMin.getValue()))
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