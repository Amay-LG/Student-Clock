package edu.ucsd.studentclock.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.control.TitledPane;
import javafx.scene.control.Label;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class FullView extends BorderPane {
    private Button switchButton;
    private Button addCoursesBtn;
    private Button addAssignmentBtn;
    private Button addSeriesBtn;
    private VBox coursesContainer;

    public FullView() {
        HBox headerBox = new HBox(10);
        headerBox.setAlignment(Pos.CENTER);
        headerBox.setPadding(new Insets(20));

        switchButton = new Button("Switch Views");
        addCoursesBtn = new Button("Add Course");
        addAssignmentBtn = new Button("Add Assignment");
        addSeriesBtn = new Button("Add Series");

        headerBox.getChildren().addAll(addCoursesBtn, addAssignmentBtn, addSeriesBtn);
        

        this.setTop(headerBox);

        coursesContainer = new VBox();
        this.setCenter(coursesContainer);
        // TODO: Delete this once we get add assignments working
        addCoursePane("cse110", Arrays.asList("abc", "def"));
        addCoursePane("cse120", Arrays.asList("ham", "burger"));
    }

    public Button getSwitchButton() {
        return switchButton;
    }

    public Button getCoursesBtn() {
        return addCoursesBtn;
    }

    public Button getSeriesBtn() {
        return addSeriesBtn;
    }

    public Button getAssignmentBtn() {
        return addAssignmentBtn;
    }

    public void addCoursePane(String courseName, List<String> assignNames) {
        VBox assignContainer = new VBox();
        for (String assignName : assignNames) {
            assignContainer.getChildren().add(new Label(assignName));
        }
        TitledPane coursePane = new TitledPane(courseName, assignContainer);
        coursesContainer.getChildren().add(coursePane);
    }
}