package edu.ucsd.studentclock.view;

import edu.ucsd.studentclock.model.Assignment;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;

public class PriorityView extends BorderPane {
    private Label overallStudyStatus;
    private Button backButton;
    private Button settingsBtn;
    private Label studyStatus;
    private Label studyHrsLeft;
    private Button bigPictureBtn;
    private Button setMockTimeBtn;
    private Label timeLabel;
    private VBox assignmentsContainer;
    private ScrollPane assignmentsScroller;

    public PriorityView() {
        overallStudyStatus = new Label("On track");
        backButton = new Button("Show Open");
        settingsBtn = new Button("Settings");
        studyHrsLeft = new Label("Study Hours Left: 0");
        studyStatus = new Label("Study Status");
        bigPictureBtn = new Button("Big Picture");
        setMockTimeBtn = new Button("Set Mock Time");
        timeLabel = new Label();
        HBox headerBox = new HBox(10);
        headerBox.setAlignment(Pos.CENTER);
        headerBox.setPadding(new Insets(20));
        javafx.scene.layout.Region spacer = new javafx.scene.layout.Region();
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);
        headerBox.getChildren().addAll(overallStudyStatus, settingsBtn, studyHrsLeft, studyStatus, bigPictureBtn, backButton, setMockTimeBtn);
        headerBox.setSpacing(20);
        this.setTop(headerBox);

        assignmentsContainer = new VBox();
        assignmentsScroller = new ScrollPane();
        assignmentsScroller.setContent(assignmentsContainer);
        this.setCenter(assignmentsScroller);
    }

    public Button getBackButton() {
        return backButton;
    }

    public Button getSettingsButton() {
        return settingsBtn;
    }

    public Label getStudyStatusLabel() {
        return studyStatus;
    }

    public Button getBigPictureButton() {
        return bigPictureBtn;
    }

    public Button getSetMockTimeButton() {
        return setMockTimeBtn;
    }

    /**
     * Used by presenters to update the clock text in the UI.
     */
    public void setTimeLabel(String text) {
        timeLabel.setText(text);
    }

    public void updateStudyHrs(int minutes) {
        int hours = minutes / 60;
        int mins = minutes % 60;
        studyHrsLeft.setText("Study Hours Left: " + String.format("%02d:%02d", hours, mins));
    }

    public void updateOverallStudyStatus(String studyStatus){
        overallStudyStatus.setText(studyStatus);
    }


    public void clearAssignments() {
        assignmentsContainer.getChildren().clear();
    }

    // Using Assignment parameter maybe violates srp but we can refactor later
    public void addAssignmentView(AssignmentView assignmentView) {
        this.assignmentsContainer.getChildren().add(assignmentView);
    }
}