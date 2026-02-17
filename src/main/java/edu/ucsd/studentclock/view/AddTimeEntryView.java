package edu.ucsd.studentclock.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class AddTimeEntryView extends GridPane {

    private Stage stage;
    private TextField txtHours;
    private TextField txtMinutes;
    private Button addBtn = new Button("Add");
    private Button cancelBtn = new Button("Cancel");
    private Label errorLabel = new Label("Error: Please enter valid numbers");

    public AddTimeEntryView(Stage stage) {
        this.stage = stage;

        txtHours = new TextField();
        txtMinutes = new TextField();
        errorLabel.setVisible(false);

        Text lblHours = new Text("Hours worked");
        Text lblMinutes = new Text("Minutes worked");

        ButtonBar btnBar = new ButtonBar();
        btnBar.getButtons().addAll(addBtn, cancelBtn);

        cancelBtn.setOnAction(e -> hide());

        this.setStyle("-fx-background-color: #FFFFFF;");

        GridPane grid = new GridPane();
        grid.setMinSize(300, 150);
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(25, 25, 25, 25));

        grid.add(lblHours, 0, 0);
        grid.add(txtHours, 1, 0);

        grid.add(lblMinutes, 0, 1);
        grid.add(txtMinutes, 1, 1);

        grid.add(errorLabel, 0, 2);
        grid.add(btnBar, 1, 3);

        Scene scene = new Scene(grid);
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
        txtHours.setText("");
        txtMinutes.setText("");
    }

    public Button getAddBtn() {
        return addBtn;
    }

    public Button getCancelBtn() {
        return cancelBtn;
    }

    public double getDurationMinutes() {
        int hours = 0;
        int minutes = 0;
        try {
            if (!txtHours.getText().isBlank()) hours = Integer.parseInt(txtHours.getText().trim());
            if (!txtMinutes.getText().isBlank()) minutes = Integer.parseInt(txtMinutes.getText().trim());
        } catch (NumberFormatException e) {
            return -1; // signals invalid input
        }
        return hours * 60.0 + minutes;
    }
}
