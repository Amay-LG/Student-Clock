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
    private Button backButton;
    private Button settingsBtn;
    private Label studyStatus;
    private Button bigPictureBtn;
    private VBox assignmentsContainer;
    private ScrollPane assignmentsScroller;

    public PriorityView() {
        backButton = new Button("Show Open");
        settingsBtn = new Button("Settings");
        studyStatus = new Label("Study Status");
        bigPictureBtn = new Button("Big Picture");
        HBox headerBox = new HBox(10);
        headerBox.setAlignment(Pos.CENTER);
        headerBox.setPadding(new Insets(20));
        headerBox.getChildren().addAll(settingsBtn, studyStatus, bigPictureBtn, backButton);
        headerBox.setSpacing(20);
        this.setTop(headerBox);

        assignmentsContainer = new VBox();
        assignmentsScroller = new ScrollPane();
        assignmentsScroller.setContent(assignmentsContainer);
        this.setCenter(assignmentsScroller);

        // this.setStyle("-fx-background-color: #FFFFFF;");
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

    // Violates using Assignment parameter violates srp probably but we can refactor later
    public void addAssignment(Assignment a) {
        String dummyProgress = "2 / 10 hours done";
        String dummyStatus = "30% behind";
        AssignmentView assignView = new AssignmentView(a.getName(), a.getEndDate(), dummyProgress, dummyStatus);
        this.assignmentsContainer.getChildren().add(assignView);
    }
}