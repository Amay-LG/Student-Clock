package edu.ucsd.studentclock.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class AddCourseView extends GridPane {
    private Button addBtn = new Button("Add course");
    private Button cancelBtn = new Button("Cancel");
    private Label errorLabel = new Label("Error: Course already exists");
    // made a private member variable for stage
    private Stage stage;
    private TextField txtCourseName;

    public AddCourseView(Stage stage) {
        this.stage = stage;

        Text lblCourseName = new Text("Course name");
        txtCourseName = new TextField();
        ButtonBar btnBar = new ButtonBar();
        btnBar.getButtons().addAll(addBtn, cancelBtn);
        
        this.setStyle("-fx-background-color: #FFFFFF;");

        this.setMinSize(400, 100);
        this.setAlignment(Pos.CENTER);
        this.setHgap(10);
        this.setVgap(10);
        this.setPadding(new Insets(25, 25, 25, 25));

        this.add(lblCourseName, 0, 0);
        this.add(txtCourseName, 1, 0);
        this.add(errorLabel, 1, 1);
        errorLabel.setVisible(false);
        this.add(btnBar, 1, 2);

        Scene scene = new Scene(this);
        stage.setTitle("Add Course");
        stage.setScene(scene);
        // stage.show();
    }

    // made method to explicitly show the stage when we want to
    public void show() {
        stage.show();
    }

    public void hide() {
        stage.hide();
    }

    public String getCourseName(){
        return txtCourseName.getText();
    }

    public void eraseText() {
        txtCourseName.setText("");
    }

    public void showErrorMsg() {
        errorLabel.setVisible(true);
    }

    public void hideErrorMsg() {
        errorLabel.setVisible(false);
    }

    public Button getAddBtn() {
        return addBtn;
    }

    public Button getCancelBtn() {
        return cancelBtn;
    }

}
