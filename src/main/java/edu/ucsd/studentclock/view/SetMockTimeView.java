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
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class SetMockTimeView extends GridPane{
    private Stage stage;
    private Button currTimeBtn = new Button("Current Time");
    private Button setMockTimeBtn = new Button("Set Mock Time");

    private DatePicker date;
    private ComboBox<String> hour;
    private ComboBox<String> min;

    public SetMockTimeView(Stage stage) {
        this.stage = stage;

        ObservableList<String> hours = FXCollections.observableArrayList();
        for (int i = 0; i < 24; i++){
            hours.add(String.format("%02d", i));
        }

        ObservableList<String> mins = FXCollections.observableArrayList();
        for (int i = 0; i < 60; i++){
            mins.add(String.format("%02d", i));
        }

        date = new DatePicker();
        hour = new ComboBox<>(hours);
        min = new ComboBox<>(mins);

        ButtonBar btnBar = new ButtonBar();
        btnBar.getButtons().addAll(currTimeBtn, setMockTimeBtn);

        this.setStyle("-fx-background-color: #FFFFFF;");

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

    public void show() {
        stage.show();
    }

    public void hide() {
        stage.hide();
    }

    public void clearFields() {
        date.setValue(null);
        hour.setValue(null);
        min.setValue(null);
    }

    public String getDateString() {
        if (date.getValue() == null) return "";
        return date.getValue().toString();
    }

    //moved time stamp logic to presenter

    public Button getCurrTimeBtn() {
        return currTimeBtn;
    }

    public Button getSetMockTimeBtn() {
        return setMockTimeBtn;
    }

    public String getHour() {
        return hour.getValue();
    }

    public String getMinute() {
        return min.getValue();
    }

}

