package edu.ucsd.studentclock.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;

/**
 * View responsible for displaying the Priority view of assignments.
 *
 * The PriorityView highlights assignments that require attention and
 * provides quick access to study metrics, navigation controls, and
 * time-related information.
 *
 * This class only handles UI rendering and exposes controls for
 * presenters to manipulate.
 */
public class PriorityView extends BorderPane {

    /** Navigation and configuration buttons */
    private Button backButton;
    private Button settingsBtn;
    private Button bigPictureBtn;
    private Button setMockTimeBtn;

    /** Labels displaying study progress and system time */
    private Label studyStatus;
    private Label studyHrsLeft;
    private Label timeLabel;

    /**
     * Container holding assignment cards ordered by priority.
     * Wrapped in a ScrollPane to support long assignment lists.
     */
    private VBox assignmentsContainer;
    private ScrollPane assignmentsScroller;

    public PriorityView() {

        backButton = new Button("Show Open");
        settingsBtn = new Button("Settings");
        studyHrsLeft = new Label("Study Hours Left: 0");
        studyStatus = new Label("Study Status");
        bigPictureBtn = new Button("Big Picture");
        setMockTimeBtn = new Button("Set Mock Time");
        timeLabel = new Label();

        /**
         * Header section containing navigation buttons and study metrics.
         */
        HBox headerBox = new HBox(10);
        headerBox.setAlignment(Pos.CENTER);
        headerBox.setPadding(new Insets(20));

        /**
         * Spacer pushes the time label to the far right side
         * of the header for a cleaner layout.
         */
        javafx.scene.layout.Region spacer = new javafx.scene.layout.Region();
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

        headerBox.getChildren().addAll(
            settingsBtn,
            studyHrsLeft,
            studyStatus,
            bigPictureBtn,
            backButton,
            setMockTimeBtn,
            spacer,
            timeLabel
        );

        headerBox.setSpacing(20);
        this.setTop(headerBox);

        /**
         * Container displaying assignment views sorted by priority.
         * A ScrollPane ensures the interface remains usable
         * even when many assignments exist.
         */
        assignmentsContainer = new VBox();

        assignmentsScroller = new ScrollPane();
        assignmentsScroller.setContent(assignmentsContainer);

        this.setCenter(assignmentsScroller);
    }

    /** Provides access to the button used to return to the open assignments view */
    public Button getBackButton() {
        return backButton;
    }

    /** Provides access to the settings button */
    public Button getSettingsButton() {
        return settingsBtn;
    }

    /** Returns the label displaying the current study status */
    public Label getStudyStatusLabel() {
        return studyStatus;
    }

    /** Provides access to the button used to view the burn-down chart */
    public Button getBigPictureButton() {
        return bigPictureBtn;
    }

    /** Provides access to the mock time configuration button */
    public Button getSetMockTimeButton() {
        return setMockTimeBtn;
    }

    /**
     * Updates the time label displayed in the header.
     * Typically called by the presenter when the clock updates.
     */
    public void setTimeLabel(String text) {
        timeLabel.setText(text);
    }

    /**
     * Updates the "Study Hours Left" label.
     * Converts total minutes into HH:MM format for readability.
     */
    public void updateStudyHrs(int minutes) {
        int hours = minutes / 60;
        int mins = minutes % 60;

        studyHrsLeft.setText(
            "Study Hours Left: " +
            String.format("%02d:%02d", hours, mins)
        );
    }

    /**
     * Removes all assignment views from the container.
     * Used when refreshing the UI after model updates.
     */
    public void clearAssignments() {
        assignmentsContainer.getChildren().clear();
    }

    /**
     * Adds an AssignmentView to the priority list.
     *
     * The view receives pre-built AssignmentView components from
     * the presenter to keep UI logic separated from model logic.
     */
    public void addAssignmentView(AssignmentView assignmentView) {
        assignmentsContainer.getChildren().add(assignmentView);
    }
}