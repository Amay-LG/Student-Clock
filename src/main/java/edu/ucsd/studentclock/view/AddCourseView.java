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

/**
 * View responsible for collecting input to create a new Course.
 *
 * This class constructs the UI form and exposes methods that allow the
 * Presenter to retrieve user input and attach event handlers. The view
 * intentionally contains no business logic to maintain MVC separation.
 */
public class AddCourseView extends GridPane {

    /** Primary actions available in the form */
    private Button addBtn = new Button("Add course");
    private Button cancelBtn = new Button("Cancel");

    /**
     * Error message shown when the user attempts to create a duplicate course.
     * The label remains hidden until explicitly triggered by validation logic.
     */
    private Label errorLabel = new Label("Error: Course already exists");

    /** Window that contains this form */
    private Stage stage;

    /** Text input where the user enters the course name */
    private TextField txtCourseName;

    public AddCourseView(Stage stage) {
        this.stage = stage;

        Text lblCourseName = new Text("Course name");
        txtCourseName = new TextField();

        /**
         * ButtonBar groups action buttons and keeps UI layout consistent
         * across different operating systems.
         */
        ButtonBar btnBar = new ButtonBar();
        btnBar.getButtons().addAll(addBtn, cancelBtn);

        /**
         * GridPane is used to organize the form elements in a clean,
         * structured layout while keeping the UI responsive.
         */
        GridPane grid = new GridPane();
        grid.setStyle("-fx-background-color: #FFFFFF;");

        grid.setMinSize(400, 100);
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(25, 25, 25, 25));

        grid.add(lblCourseName, 0, 0);
        grid.add(txtCourseName, 1, 0);

        grid.add(errorLabel, 1, 1);

        /**
         * Error message is hidden by default and only shown if validation fails.
         */
        errorLabel.setVisible(false);

        grid.add(btnBar, 1, 2);

        Scene scene = new Scene(grid);
        stage.setTitle("Add Course");
        stage.setScene(scene);
    }

    /** Displays the window containing the course creation form */
    public void show() {
        stage.show();
    }

    /** Hides the window */
    public void hide() {
        stage.hide();
    }

    /** Returns the course name entered by the user */
    public String getCourseName(){
        return txtCourseName.getText();
    }

    /**
     * Clears the text field after a course is successfully added
     * so the form is ready for the next input.
     */
    public void eraseText() {
        txtCourseName.setText("");
    }

    /** Displays the error message */
    public void showErrorMsg() {
        errorLabel.setVisible(true);
    }

    /** Hides the error message */
    public void hideErrorMsg() {
        errorLabel.setVisible(false);
    }

    /** Provides access to the Add button so the Presenter can attach logic */
    public Button getAddBtn() {
        return addBtn;
    }

    /** Provides access to the Cancel button */
    public Button getCancelBtn() {
        return cancelBtn;
    }

}