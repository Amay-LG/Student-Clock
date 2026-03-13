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
import javafx.scene.control.ScrollPane;

import edu.ucsd.studentclock.model.Course;
import edu.ucsd.studentclock.model.Series;
import edu.ucsd.studentclock.model.Assignment;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * View responsible for displaying the "Full View" of assignments.
 *
 * The FullView organizes assignments by course, then optionally by series.
 * Each course appears as a collapsible TitledPane containing all related
 * assignments and series.
 *
 * This class focuses on rendering the hierarchical UI structure and
 * exposing UI elements for the presenter to control.
 */
public class FullView extends BorderPane {

    /** Button used to switch between full and priority views */
    private Button switchButton;

    /** Buttons for creating new objects */
    private Button addCoursesBtn;
    private Button addAssignmentBtn;
    private Button addSeriesBtn;

    /**
     * Container holding all course panes.
     * Each course is represented by a TitledPane containing assignments.
     */
    private VBox coursesContainer;

    /**
     * Optional callback triggered whenever a new AssignmentView
     * is created. This allows the presenter to attach handlers
     * without tightly coupling UI creation to controller logic.
     */
    private Consumer<AssignmentView> onAssignmentCreated;

    public FullView() {

        /**
         * Header containing navigation and creation controls.
         * Positioned at the top of the BorderPane.
         */
        HBox headerBox = new HBox(10);
        headerBox.setAlignment(Pos.CENTER);
        headerBox.setPadding(new Insets(20));

        switchButton = new Button("Show Priority");
        addCoursesBtn = new Button("Add Course");
        addAssignmentBtn = new Button("Add Assignment");
        addSeriesBtn = new Button("Add Series");

        headerBox.getChildren().addAll(
            addCoursesBtn,
            addAssignmentBtn,
            addSeriesBtn,
            switchButton
        );

        this.setTop(headerBox);

        /**
         * Vertical container holding all course sections.
         * Wrapped in a ScrollPane so large course lists
         * remain scrollable.
         */
        coursesContainer = new VBox();

        ScrollPane scrollPane = new ScrollPane(coursesContainer);
        scrollPane.setFitToWidth(true);

        this.setCenter(scrollPane);
    }

    /** Provides access to the view-switching button */
    public Button getSwitchButton() {
        return switchButton;
    }

    /** Provides access to the Add Course button */
    public Button getCoursesBtn() {
        return addCoursesBtn;
    }

    /** Provides access to the Add Series button */
    public Button getSeriesBtn() {
        return addSeriesBtn;
    }

    /** Provides access to the Add Assignment button */
    public Button getAssignmentBtn() {
        return addAssignmentBtn;
    }

    /**
     * Clears all course panes from the view.
     * Typically called before re-rendering the UI
     * after model updates.
     */
    public void clearCourses() {
        coursesContainer.getChildren().clear();
    }

    /**
     * Simple helper method used primarily for testing.
     * Displays a course with a list of assignment names.
     */
    public void addCoursePane(String courseName, List<String> assignNames) {

        VBox assignContainer = new VBox();

        for (String assignName : assignNames) {
            assignContainer.getChildren().add(new Label(assignName));
        }

        TitledPane coursePane =
            new TitledPane(courseName, assignContainer);

        coursesContainer.getChildren().add(coursePane);
    }

    /**
     * Creates a course section containing:
     *  - series of assignments
     *  - standalone assignments
     *
     * The viewFactory function allows the presenter to define
     * how Assignment objects should be converted into UI components.
     */
    public void addCoursePaneWithSeries(
        String courseName,
        List<Series> seriesList,
        List<Assignment> standaloneAssignments,
        Function<Assignment, AssignmentView> viewFactory
    ) {

        VBox courseContent = new VBox(10);
        courseContent.setPadding(new Insets(10));

        /**
         * Render assignment series first.
         * Each series groups its assignments together.
         */
        for (Series series : seriesList) {

            VBox seriesBox = new VBox(5);
            seriesBox.setPadding(new Insets(5, 0, 5, 15));

            Label seriesLabel =
                new Label("Series: " + series.getName());

            seriesLabel.setFont(
                Font.font("System", FontWeight.BOLD, 12)
            );

            seriesBox.getChildren().add(seriesLabel);

            VBox assignmentsBox = new VBox(3);
            assignmentsBox.setPadding(new Insets(0, 0, 0, 20));

            for (Assignment assignment : series.getAssignments()) {

                AssignmentView assignmentView =
                    viewFactory.apply(assignment);

                assignmentsBox.getChildren().add(assignmentView);

                /**
                 * Notify presenter when a new assignment view
                 * has been created.
                 */
                if (onAssignmentCreated != null) {
                    onAssignmentCreated.accept(assignmentView);
                }
            }

            seriesBox.getChildren().add(assignmentsBox);
            courseContent.getChildren().add(seriesBox);
        }

        /**
         * Render assignments that are not part of a series.
         */
        if (!standaloneAssignments.isEmpty()) {

            VBox standaloneBox = new VBox(5);
            standaloneBox.setPadding(new Insets(5, 0, 5, 15));

            Label standaloneLabel =
                new Label("Standalone Assignments:");

            standaloneLabel.setFont(
                Font.font("System", FontWeight.BOLD, 12)
            );

            standaloneBox.getChildren().add(standaloneLabel);

            VBox assignmentsBox = new VBox(3);
            assignmentsBox.setPadding(new Insets(0, 0, 0, 20));

            for (Assignment assignment : standaloneAssignments) {

                AssignmentView assignmentView =
                    viewFactory.apply(assignment);

                assignmentsBox.getChildren().add(assignmentView);

                if (onAssignmentCreated != null) {
                    onAssignmentCreated.accept(assignmentView);
                }
            }

            standaloneBox.getChildren().add(assignmentsBox);
            courseContent.getChildren().add(standaloneBox);
        }

        /**
         * Each course appears as a collapsible section
         * containing all related assignments.
         */
        TitledPane coursePane =
            new TitledPane(courseName, courseContent);

        coursePane.setExpanded(true);

        coursesContainer.getChildren().add(coursePane);
    }

    /**
     * Registers a callback that is triggered whenever
     * an AssignmentView is created.
     *
     * This keeps the view decoupled from presenter logic.
     */
    public void setOnAssignmentCreated(
        Consumer<AssignmentView> handler
    ) {
        this.onAssignmentCreated = handler;
    }
}