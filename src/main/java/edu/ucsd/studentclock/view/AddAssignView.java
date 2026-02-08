package edu.ucsd.studentclock.view;

import java.util.List;

import edu.ucsd.studentclock.model.Course;
import edu.ucsd.studentclock.model.Series;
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
import javafx.scene.control.ListCell;

public class AddAssignView extends GridPane {
    private Button addBtn = new Button("Add assignment");
    private Button cancelBtn = new Button("Cancel");
    // made a private member variable for stage
    private Stage stage;
    private TextField txtAssignName;
    private ComboBox<Course> courseComboBox;
    private ComboBox<Series> seriesComboBox;
    private TextField txtStartDate;
    private TextField txtEndDate;

    public AddAssignView(Stage stage) {
        this.stage = stage;

        Text lblAssignName = new Text("Assignment name");
        txtAssignName = new TextField();
        Text lblClassName = new Text("Class name");
        courseComboBox = new ComboBox<>();
        Text lblSeriesName = new Text("Series (optional)");
        seriesComboBox = new ComboBox<>();
        Text lblStartDate = new Text("Start date");
        txtStartDate = new TextField();
        Text lblEndDate = new Text("Due date");
        txtEndDate = new TextField();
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

        grid.add(lblAssignName, 0, 0);
        grid.add(txtAssignName, 1, 0);
        grid.add(lblClassName, 0, 1);
        grid.add(courseComboBox, 1, 1);
        grid.add(lblSeriesName, 0, 2);
        grid.add(seriesComboBox, 1, 2);
        grid.add(lblStartDate, 0, 3);
        grid.add(txtStartDate, 1, 3);
        grid.add(lblEndDate, 0, 4);
        grid.add(txtEndDate, 1, 4);
        grid.add(btnBar, 1, 5);

        Scene scene = new Scene(grid);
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

    public Button getAddBtn() {
        return addBtn;
    }

    public Button getCancelBtn() {
        return cancelBtn;
    }

    public String getAssignName(){
        return txtAssignName.getText();
    }


    public String getStartDate(){
        return txtStartDate.getText();
    }

    public String getDueDate(){
        return txtEndDate.getText();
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
        txtStartDate.setText("");
        txtEndDate.setText("");
        courseComboBox.setValue(null);
        seriesComboBox.setValue(null);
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
