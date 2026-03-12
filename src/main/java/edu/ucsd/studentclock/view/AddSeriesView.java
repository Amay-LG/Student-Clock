package edu.ucsd.studentclock.view;

import java.time.LocalDate;
import java.util.List;

import edu.ucsd.studentclock.model.Course;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.ListCell;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class AddSeriesView extends GridPane {

    private Button addBtn = new Button("Add series");
    private Button cancelBtn = new Button("Cancel");

    private Stage stage;

    private TextField txtSeriesName;
    private TextField txtLateDays;

    private ComboBox<Course> courseComboBox;

    private DatePicker startDate;
    private DatePicker endDate;
    private ComboBox<Integer> frequency;
    private TextField numAssignments;
    private TextField estimatedHours;

    public AddSeriesView(Stage stage) {

        this.stage = stage;

        Text lblSeriesName = new Text("Series name");
        txtSeriesName = new TextField();

        Text lblClassName = new Text("Class name");
        courseComboBox = new ComboBox<>();

        Text lblLateDays = new Text("Late days allowed");
        txtLateDays = new TextField();

        Text lblStartDate = new Text("Start date");
        startDate = new DatePicker();

        Text lblEndDate = new Text("End date (first assignment)");
        endDate = new DatePicker();

        Text lblFrequency = new Text("Frequency (days)");
        frequency = new ComboBox<>();
        frequency.getItems().addAll(1, 3, 7, 14);

        Text lblNumAssignments = new Text("Number of assignments");
        numAssignments = new TextField();

        Text lblEstimatedHours = new Text("Estimated hours per assignment");
        estimatedHours = new TextField();

        ButtonBar btnBar = new ButtonBar();
        btnBar.getButtons().addAll(addBtn, cancelBtn);

        cancelBtn.setOnAction(e -> {
            this.hide();
        });

        this.setStyle("-fx-background-color: #FFFFFF;");

        GridPane grid = new GridPane();
        grid.setMinSize(450, 350);
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(25, 25, 25, 25));

        grid.add(lblSeriesName, 0, 0);
        grid.add(txtSeriesName, 1, 0);

        grid.add(lblClassName, 0, 1);
        grid.add(courseComboBox, 1, 1);

        grid.add(lblLateDays, 0, 2);
        grid.add(txtLateDays, 1, 2);

        grid.add(lblStartDate, 0, 3);
        grid.add(startDate, 1, 3);

        grid.add(lblEndDate, 0, 4);
        grid.add(endDate, 1, 4);

        grid.add(lblFrequency, 0, 5);
        grid.add(frequency, 1, 5);

        grid.add(lblNumAssignments, 0, 6);
        grid.add(numAssignments, 1, 6);

        grid.add(lblEstimatedHours, 0, 7);
        grid.add(estimatedHours, 1, 7);

        grid.add(btnBar, 1, 8);

        Scene scene = new Scene(grid);
        stage.setTitle("Add Series");
        stage.setScene(scene);
    }

    public void show() {
        stage.show();
    }

    public void hide() {
        stage.hide();
    }

    public void setCourses(List<Course> courses) {

        courseComboBox.getItems().clear();
        courseComboBox.getItems().addAll(courses);

        courseComboBox.setCellFactory(param -> new ListCell<Course>() {
            @Override
            protected void updateItem(Course course, boolean empty) {
                super.updateItem(course, empty);
                if (empty || course == null) {
                    setText("");
                } else {
                    setText(course.getName());
                }
            }
        });

        courseComboBox.setButtonCell(new ListCell<Course>() {
            @Override
            protected void updateItem(Course course, boolean empty) {
                super.updateItem(course, empty);
                if (empty || course == null) {
                    setText("");
                } else {
                    setText(course.getName());
                }
            }
        });
    }

    public LocalDate getStartDate() {
        return startDate.getValue();
    }

    public LocalDate getEndDate() {
        return endDate.getValue();
    }

    public int getFrequency() {

        Integer value = frequency.getValue();

        if (value == null) {
            return 0;
        }

        return value;
    }

    public int getNumAssignments() {

        try {
            return Integer.parseInt(numAssignments.getText());
        } catch (Exception e) {
            return 0;
        }
    }

    public int getEstimatedHours() {

        try {
            return Integer.parseInt(estimatedHours.getText());
        } catch (Exception e) {
            return 0;
        }
    }

    public Course getSelectedCourse() {
        return courseComboBox.getValue();
    }

    public int getSelectedCourseId() {

        Course course = courseComboBox.getValue();

        if (course == null) {
            return -1;
        }

        return course.getId();
    }

    public String getSeriesName() {
        return txtSeriesName.getText();
    }

    public int getLateDays() {

        try {
            return Integer.parseInt(txtLateDays.getText());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public void eraseText() {

        txtSeriesName.setText("");
        txtLateDays.setText("");
        numAssignments.setText("");
        estimatedHours.setText("");

        startDate.setValue(null);
        endDate.setValue(null);
        frequency.setValue(null);
        courseComboBox.setValue(null);
    }

    public Button getAddBtn() {
        return addBtn;
    }

    public Button getCancelBtn() {
        return cancelBtn;
    }
}
