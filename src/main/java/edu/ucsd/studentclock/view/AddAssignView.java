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

public class AddAssignView extends GridPane {
    private Button addBtn = new Button("Add assignment");
    private Button cancelBtn = new Button("Cancel");
    private Label errorLabel = new Label("Error: Invalid start or end date");

    // made a private member variable for stage
    private Stage stage;
    private TextField txtAssignName;
      private TextField txtEstimatedHours;
    private ComboBox<Course> courseComboBox;
    private ComboBox<Series> seriesComboBox;
    private DatePicker startDate;
    private ComboBox<String> startHour;
    private ComboBox<String> startMin;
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
        ObservableList<String> hours = FXCollections.observableArrayList();
        for (int i = 0; i < 24; i++){
            hours.add(String.format("%02d", i));
        }
        Text lblStartHour = new Text("Hour");
        startHour = new ComboBox<>(hours);
        ObservableList<String> mins = FXCollections.observableArrayList();
        for (int i = 0; i < 60; i++){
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

        this.setMinSize(400, 200);
        this.setAlignment(Pos.CENTER);
        this.setHgap(10);
        this.setVgap(10);
        this.setPadding(new Insets(25, 25, 25, 25));

        this.add(lblAssignName, 0, 0);
        this.add(txtAssignName, 1, 0);

        this.add(lblClassName, 0, 1);
        this.add(courseComboBox, 1, 1);

        this.add(lblSeriesName, 0, 2);
        this.add(seriesComboBox, 1, 2);

        this.add(lblStartDate, 0, 3);
        this.add(startDate, 1, 3);
        this.add(lblStartHour, 2, 3);
        this.add(startHour, 3, 3);
        this.add(lblStartMin, 4, 3);
        this.add(startMin, 5, 3);

        this.add(lblEndDate, 0, 4);
        this.add(endDate, 1, 4);
        this.add(lblEndHour, 2, 4);
        this.add(endHour, 3, 4);
        this.add(lblEndMin, 4, 4);
        this.add(endMin, 5, 4);

        this.add(lblEstimatedHours, 0, 5);
        this.add(txtEstimatedHours, 1, 5);

        this.add(errorLabel, 0, 6);   // was row 5
        errorLabel.setVisible(false);
        this.add(btnBar, 1, 7);       // was row 6

        Scene scene = new Scene(this);
        stage.setTitle("Add Assignment");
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

    public String getAssignName(){
        return txtAssignName.getText();
    }

      public int getEstimatedHours() {
      try {
          return Integer.parseInt(txtEstimatedHours.getText());
      } catch (NumberFormatException e) {
          return 10; // default if blank/invalid
      }
    }


    public String getStartDate(){
        if (startDate.getValue() == null) return "";
        return startDate.getValue().toString();
    }

    public String getDueDate(){
        if (endDate.getValue() == null) return "";
        return endDate.getValue().toString();
    }

    public String constructStartDate() {
        return getStartDate() + "T" + startHour.getValue() + ":" + startMin.getValue() + ":00Z";
    }

    public String constructDueDate() {
        return getDueDate() + "T" + endHour.getValue() + ":" + endMin.getValue() + ":00Z";
    }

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

    public Course getSelectedCourse() {
      return courseComboBox.getValue();
    }

    public int getSelectedCourseId() {
      Course course = courseComboBox.getValue();
      return course != null ? course.getId() : -1;
    }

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

    public Series getSelectedSeries() {
        return seriesComboBox.getValue();
    }

    public Integer getSelectedSeriesId() {
        Series series = seriesComboBox.getValue();
        return series != null ? series.getId() : null;
    }

}
