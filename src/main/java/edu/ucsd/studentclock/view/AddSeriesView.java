package edu.ucsd.studentclock.view;

import java.util.List;

import edu.ucsd.studentclock.model.Course;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListCell;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class AddSeriesView extends GridPane {
    private Button addBtn = new Button("Add series");
    private Button cancelBtn = new Button("Cancel");
    // made a private member variable for stage
    private Stage stage;
    private TextField txtSeriesName;
    private TextField txtLateDays;
    private ComboBox<Course> courseComboBox;

    public AddSeriesView(Stage stage) {
        this.stage = stage;

        Text lblSeriesName = new Text("Series name");
        txtSeriesName = new TextField();
        Text lblClassName = new Text("Class name");
        courseComboBox = new ComboBox<>();
        Text lblLateDays = new Text("Late days allowed");
        txtLateDays = new TextField();

        ButtonBar btnBar = new ButtonBar();
        btnBar.getButtons().addAll(addBtn, cancelBtn);

        cancelBtn.setOnAction(e->{
            this.hide();
        });

        this.setStyle("-fx-background-color: #FFFFFF;");

        GridPane grid = new GridPane();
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
        grid.add(btnBar, 1, 3);

        Scene scene = new Scene(grid);
        stage.setTitle("Add Series");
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

    public String getSeriesName(){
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
        courseComboBox.setValue(null);
    }

    public Button getAddBtn() {
        return addBtn;
    }

    public Button getCancelBtn() {
        return cancelBtn;
    }

}
