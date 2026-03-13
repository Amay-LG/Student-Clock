package edu.ucsd.studentclock.view;

import java.util.List;

import edu.ucsd.studentclock.model.Course;
import edu.ucsd.studentclock.model.Series;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;

/**
 * View responsible for collecting user input to create a new Assignment.
 *
 * This class builds the UI form and exposes getter methods so the Presenter
 * can retrieve user input without directly manipulating UI elements.
 *
 * The view does not contain business logic — it only gathers input and
 * displays errors. This keeps the MVC architecture clean.
 */
public class AddAssignView extends GridPane {

    /** Primary actions available in the form */
    private Button addBtn = new Button("Add assignment");
    private Button cancelBtn = new Button("Cancel");

    /**
     * Error label displayed when invalid input is detected.
     * Initially hidden and only shown when validation fails.
     */
    private Label errorLabel = new Label("Error: Invalid start or end date");

    /** Window that contains this form */
    private Stage stage;

    /** Input fields for assignment details */
    private TextField txtAssignName;
    private TextField txtEstimatedHours;

    /** Course and optional series selection */
    private ComboBox<Course> courseComboBox;
    private ComboBox<Series> seriesComboBox;

    /** Date and time selectors for assignment start */
    private DatePicker startDate;
    private ComboBox<String> startHour;
    private ComboBox<String> startMin;

    /** Date and time selectors for assignment deadline */
    private DatePicker endDate;
    private ComboBox<String> endHour;
    private ComboBox<String> endMin;

    public AddAssignView(Stage stage) {
        this.stage = stage;

        Text lblAssignName = new Text("Assignment name");
        txtAssignName = new TextField();

        Text lblClassName = new Text("Class name");
        courseComboBox = new ComboBox<>();

        Text lblSeriesName = new Text("Series (optional)");
        seriesComboBox = new ComboBox<>();

        Text lblStartDate = new Text("Start date");
        startDate = new DatePicker();

        /**
         * Populate hour options from 00–23.
         * Stored as formatted strings to ensure consistent display.
         */
        ObservableList<String> hours = FXCollections.observableArrayList();
        for (int i = 0; i < 24; i++) {
            hours.add(String.format("%02d", i));
        }

        Text lblStartHour = new Text("Hour");
        startHour = new ComboBox<>(hours);

        /**
         * Populate minute options from 00–59.
         * Formatting ensures a consistent two-digit representation.
         */
        ObservableList<String> mins = FXCollections.observableArrayList();
        for (int i = 0; i < 60; i++) {
            mins.add(String.format("%02d", i));
        }

        Text lblStartMin = new Text("Minute");
        startMin = new ComboBox<>(mins);

        Text lblEndDate = new Text("Due date");
        endDate = new DatePicker();

        Text lblEndHour = new Text("Hour");
        endHour = new ComboBox<>(hours);

        Text lblEndMin = new Text("Minute");
        endMin = new ComboBox<>(mins);

        Text lblEstimatedHours = new Text("Estimated hours");
        txtEstimatedHours = new TextField();

        ButtonBar btnBar = new ButtonBar();
        btnBar.getButtons().addAll(addBtn, cancelBtn);

        this.setStyle("-fx-background-color: #FFFFFF;");

        /**
         * Layout configuration for the form.
         * A GridPane is used to maintain a structured alignment of labels
         * and inputs while keeping the UI responsive.
         */
        GridPane grid = new GridPane();
        grid.setMinSize(400, 200);
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(25, 25, 25, 25));

        grid.add(lblAssignName, 0, 0);
        grid.add(txtAssignName, 1, 0);

        grid.add(lblClassName, 0, 1);
        grid.add(courseComboBox, 1, 1);

        grid.add(lblSeriesName, 0, 2);
        grid.add(seriesComboBox, 1, 2);

        grid.add(lblStartDate, 0, 3);
        grid.add(startDate, 1, 3);
        grid.add(lblStartHour, 2, 3);
        grid.add(startHour, 3, 3);
        grid.add(lblStartMin, 4, 3);
        grid.add(startMin, 5, 3);

        grid.add(lblEndDate, 0, 4);
        grid.add(endDate, 1, 4);
        grid.add(lblEndHour, 2, 4);
        grid.add(endHour, 3, 4);
        grid.add(lblEndMin, 4, 4);
        grid.add(endMin, 5, 4);

        grid.add(lblEstimatedHours, 0, 5);
        grid.add(txtEstimatedHours, 1, 5);

        grid.add(errorLabel, 0, 6);
        grid.add(btnBar, 1, 7);

        Scene scene = new Scene(grid);
        stage.setTitle("Add Assignment");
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

    /** Makes the error message visible */
    public void showErrorMsg() {
        errorLabel.setVisible(true);
    }

    /** Hides the error message */
    public void hideErrorMsg() {
        errorLabel.setVisible(false);
    }

    /** Accessor for Add button (used by Presenter to attach handlers) */
    public Button getAddBtn() {
        return addBtn;
    }

    /** Accessor for Cancel button */
    public Button getCancelBtn() {
        return cancelBtn;
    }

    /** Returns the assignment name entered by the user */
    public String getAssignName() {
        return txtAssignName.getText();
    }

    /**
     * Parses estimated hours input.
     * If the input is invalid or empty, a default value of 10 is used
     * to prevent application crashes due to invalid numeric parsing.
     */
    public int getEstimatedHours() {
        try {
            return Integer.parseInt(txtEstimatedHours.getText());
        } catch (NumberFormatException e) {
            return 10;
        }
    }

    /** Returns selected start date */
    public String getStartDate() {
        return startDate.getValue().toString();
    }

    /** Returns selected due date */
    public String getDueDate() {
        return endDate.getValue().toString();
    }

    /**
     * Constructs a full ISO-8601 timestamp for the assignment start time.
     *
     * This combines the selected date with hour and minute inputs to
     * produce a standardized timestamp used by the backend.
     */
    public String constructStartDate() {
        return getStartDate() + "T" + startHour.getValue() + ":" +
               startMin.getValue() + ":00Z";
    }

    /** Constructs a full ISO-8601 timestamp for the assignment deadline */
    public String constructDueDate() {
        return getDueDate() + "T" + endHour.getValue() + ":" +
               endMin.getValue() + ":00Z";
    }

    /**
     * Populates the course dropdown with available courses.
     *
     * A custom ListCell is used so that the ComboBox displays the
     * course name rather than the object's default toString().
     */
    public void setCourses(List<Course> courses) {
        courseComboBox.getItems().clear();
        courseComboBox.getItems().addAll(courses);

        courseComboBox.setCellFactory(param -> new ListCell<Course>() {
            @Override
            protected void updateItem(Course course, boolean empty) {
                super.updateItem(course, empty);
                setText(empty || course == null ? "" : course.getName());
            }
        });

        courseComboBox.setButtonCell(new ListCell<Course>() {
            @Override
            protected void updateItem(Course course, boolean empty) {
                super.updateItem(course, empty);
                setText(empty || course == null ? "" : course.getName());
            }
        });
    }

    /** Returns the selected Course object */
    public Course getSelectedCourse() {
        return courseComboBox.getValue();
    }

    /** Returns the selected course ID or -1 if none is selected */
    public int getSelectedCourseId() {
        Course course = courseComboBox.getValue();
        return course != null ? course.getId() : -1;
    }

    /**
     * Clears all input fields.
     *
     * This is typically called after a successful assignment creation
     * to reset the form for the next input.
     */
    public void eraseText() {
        txtAssignName.setText("");
        startDate.setValue(null);
        endDate.setValue(null);
        courseComboBox.setValue(null);
        seriesComboBox.setValue(null);
        startHour.setValue(null);
        endHour.setValue(null);
        startMin.setValue(null);
        endMin.setValue(null);
        txtEstimatedHours.setText("");
    }

    public ComboBox<Course> getCourseComboBox() {
        return courseComboBox;
    }

    /**
     * Populates the optional series dropdown.
     *
     * Uses custom cell rendering to display series names instead of
     * the default object representation.
     */
    public void setSeries(List<Series> series) {
        seriesComboBox.getItems().clear();
        seriesComboBox.getItems().addAll(series);

        seriesComboBox.setCellFactory(param -> new ListCell<Series>() {
            @Override
            protected void updateItem(Series series, boolean empty) {
                super.updateItem(series, empty);
                setText(empty || series == null ? "" : series.getName());
            }
        });

        seriesComboBox.setButtonCell(new ListCell<Series>() {
            @Override
            protected void updateItem(Series series, boolean empty) {
                super.updateItem(series, empty);
                setText(empty || series == null ? "" : series.getName());
            }
        });
    }

    /** Returns the selected series object */
    public Series getSelectedSeries() {
        return seriesComboBox.getValue();
    }

    /** Returns the selected series ID or null if none is selected */
    public Integer getSelectedSeriesId() {
        Series series = seriesComboBox.getValue();
        return series != null ? series.getId() : null;
    }
}
