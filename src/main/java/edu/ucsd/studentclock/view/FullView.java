package edu.ucsd.studentclock.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.control.TitledPane;
import javafx.scene.control.Label;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import edu.ucsd.studentclock.model.Course;
import edu.ucsd.studentclock.model.Series;
import edu.ucsd.studentclock.model.Assignment;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.function.Function;

public class FullView extends BorderPane {
    private Button switchButton;
    private Button addCoursesBtn;
    private Button addAssignmentBtn;
    private Button addSeriesBtn;
    private VBox coursesContainer;
    private Consumer<AssignmentView> onAssignmentCreated;


    public FullView() {
        HBox headerBox = new HBox(10);
        headerBox.setAlignment(Pos.CENTER);
        headerBox.setPadding(new Insets(20));

        switchButton = new Button("Show Priority");
        addCoursesBtn = new Button("Add Course");
        addAssignmentBtn = new Button("Add Assignment");
        addSeriesBtn = new Button("Add Series");

        headerBox.getChildren().addAll(addCoursesBtn, addAssignmentBtn, addSeriesBtn, switchButton);

        this.setTop(headerBox);

        coursesContainer = new VBox();
        this.setCenter(coursesContainer);
        
        // hardcoded courses for testing
        // addCoursePane("cse110", Arrays.asList("abc", "def"));
        // addCoursePane("cse120", Arrays.asList("ham", "burger"));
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

    public void clearCourses() {
        coursesContainer.getChildren().clear();
    }

    public void addCoursePane(String courseName, List<String> assignNames) {
        VBox assignContainer = new VBox();
        for (String assignName : assignNames) {
            assignContainer.getChildren().add(new Label(assignName));
        }
        TitledPane coursePane = new TitledPane(courseName, assignContainer);
        coursesContainer.getChildren().add(coursePane);
    }

    public void addCoursePaneWithSeries(Course course, Function<Assignment, AssignmentView> viewFactory) {
        VBox courseContent = new VBox(10);
        courseContent.setPadding(new Insets(10));

        List<Series> seriesList = course.getSeries();
        List<Assignment> allAssignments = course.getAssignments();

        // Group assignments by series
        for (Series series : seriesList) {
            VBox seriesBox = new VBox(5);
            seriesBox.setPadding(new Insets(5, 0, 5, 15));

            Label seriesLabel = new Label("Series: " + series.getName());
            seriesLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
            seriesBox.getChildren().add(seriesLabel);

            // Get assignments for this series
            List<Assignment> seriesAssignments = allAssignments.stream()
                .filter(a -> a.getSeries() != null && a.getSeries().getId() == series.getId())
                .collect(Collectors.toList());

            VBox assignmentsBox = new VBox(3);
            //dummy (temp)
            // String dummyProgress = "2 / 10 hours done";
            // String dummyStatus = "30% behind";
            assignmentsBox.setPadding(new Insets(0, 0, 0, 20));
            for (Assignment assignment : seriesAssignments) {
                // AssignmentView assignmentSeriesView = new AssignmentView(assignment.getName(), assignment.getEndDate(), dummyProgress, dummyStatus);
                AssignmentView assignmentSeriesView = viewFactory.apply(assignment);


                assignmentsBox.getChildren().add(assignmentSeriesView);
            }

            seriesBox.getChildren().add(assignmentsBox);
            courseContent.getChildren().add(seriesBox);
        }

        // Add standalone assignments (not in any series)
        List<Assignment> standaloneAssignments = allAssignments.stream()
            .filter(a -> a.getSeries() == null)
            .collect(Collectors.toList());

        if (!standaloneAssignments.isEmpty()) {
            VBox standaloneBox = new VBox(5);
            standaloneBox.setPadding(new Insets(5, 0, 5, 15));

            Label standaloneLabel = new Label("Standalone Assignments:");
            standaloneLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
            standaloneBox.getChildren().add(standaloneLabel);

            VBox assignmentsBox = new VBox(3);
            assignmentsBox.setPadding(new Insets(0, 0, 0, 20));
            //dummy (temp)

            // String dummyProgress = "2 / 10 hours done";
            // String dummyStatus = "30% behind";
            for (Assignment assignment : standaloneAssignments) {
                // AssignmentView assignmentView = new AssignmentView(assignment.getName(), assignment.getEndDate(), dummyProgress, dummyStatus);
                AssignmentView assignmentView = viewFactory.apply(assignment);


                assignmentsBox.getChildren().add(assignmentView);
            }

            standaloneBox.getChildren().add(assignmentsBox);
            courseContent.getChildren().add(standaloneBox);
        }

        TitledPane coursePane = new TitledPane(course.getName(), courseContent);
        coursePane.setExpanded(true);
        coursesContainer.getChildren().add(coursePane);
    }

    public void setOnAssignmentCreated(Consumer<AssignmentView> handler) {
        this.onAssignmentCreated = handler;
    }
}