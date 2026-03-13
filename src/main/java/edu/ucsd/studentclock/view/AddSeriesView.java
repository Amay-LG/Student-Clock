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

/**
 * View responsible for collecting input to create a new Series.
 *
 * A Series represents a recurring assignment pattern (e.g., weekly homework).
 * This view gathers the parameters required to generate those assignments,
 * while keeping business logic in the Presenter/Model layers.
 */
public class AddSeriesView extends GridPane {

    /** Primary form actions */
    private Button addBtn = new Button("Add series");
    private Button cancelBtn = new Button("Cancel");

    /** Window that contains this form */
    private Stage stage;

    /** Input fields for series metadata */
    private TextField txtSeriesName;
    private TextField txtLateDays;

    /** Course selector for associating the series with a course */
    private ComboBox<Course> courseComboBox;

    /** Date inputs controlling the series scheduling */
    private DatePicker startDate;
    private DatePicker endDate;

    /** Frequency (in days) between assignments in the series */
    private ComboBox<Integer> frequency;

    /** Additional configuration for assignment generation */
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

        /**
         * Predefined frequency options simplify scheduling and avoid
         * invalid inputs. These represent common assignment intervals.
         */
        frequency.getItems().addAll(1, 3, 7, 14);

        Text lblNumAssignments = new Text("Number of assignments");
        numAssignments = new TextField();

        Text lblEstimatedHours = new Text("Estimated hours per assignment");
        estimatedHours = new TextField();

        /**
         * ButtonBar groups action buttons and provides consistent
         * platform-specific layout behavior.
         */
        ButtonBar btnBar = new ButtonBar();
        btnBar.getButtons().addAll(addBtn, cancelBtn);

        /**
         * GridPane organizes the form inputs into a structured layout
         * while keeping the interface clean and readable.
         */
        GridPane grid = new GridPane();

        grid.setStyle("-fx-background-color: #FFFFFF;");
        grid.setMinSize(400, 200);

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

    /** Displays the window containing the series creation form */
    public void show() {
        stage.show();
    }

    /** Hides the window */
    public void hide() {
        stage.hide();
    }

    /**
     * Populates the course dropdown.
     *
     * A custom ListCell ensures that the ComboBox displays the
     * course name instead of the object's default toString().
     */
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

    /** Returns the selected series start date */
    public LocalDate getStartDate() {
        return startDate.getValue();
    }

    /** Returns the selected end date */
    public LocalDate getEndDate() {
        return endDate.getValue();
    }

    /**
     * Returns the selected assignment frequency in days.
     * If no value is selected, 0 is returned to indicate
     * that scheduling information is incomplete.
     */
    public int getFrequency() {

        Integer value = frequency.getValue();

        if (value == null) {
            return 0;
        }

        return value;
    }

    /**
     * Parses the number of assignments.
     * Returns 0 if the input is invalid to prevent runtime errors.
     */
    public int getNumAssignments() {

        try {
            return Integer.parseInt(numAssignments.getText());
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Parses the estimated hours per assignment.
     * Returns 0 when input is invalid or missing.
     */
    public int getEstimatedHours() {

        try {
            return Integer.parseInt(estimatedHours.getText());
        } catch (Exception e) {
            return 0;
        }
    }

    /** Returns the selected Course object */
    public Course getSelectedCourse() {
        return courseComboBox.getValue();
    }

    /**
     * Returns the selected course ID.
     * Returns -1 if no course has been selected.
     */
    public int getSelectedCourseId() {

        Course course = courseComboBox.getValue();

        if (course == null) {
            return -1;
        }

        return course.getId();
    }

    /** Returns the series name entered by the user */
    public String getSeriesName() {
        return txtSeriesName.getText();
    }

    /**
     * Parses the number of late days allowed.
     * Defaults to 0 if input cannot be parsed.
     */
    public int getLateDays() {

        try {
            return Integer.parseInt(txtLateDays.getText());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * Clears all input fields so the form can be reused
     * after a successful series creation.
     */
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

    /** Provides access to the Add button for attaching event handlers */
    public Button getAddBtn() {
        return addBtn;
    }

    /** Provides access to the Cancel button */
    public Button getCancelBtn() {
        return cancelBtn;
    }
}
