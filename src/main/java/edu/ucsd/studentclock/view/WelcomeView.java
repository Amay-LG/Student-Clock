package edu.ucsd.studentclock.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class WelcomeView extends BorderPane {
    private final Button courseButton;
    private final Button assignmentButton;
    private final Button seriesButton;

    public WelcomeView() {
        VBox headerBox = new VBox(10);
        headerBox.setAlignment(Pos.CENTER);
        headerBox.setPadding(new Insets(20));

        courseButton = new Button("Add Course");
        assignmentButton = new Button("Add Assignment");
        seriesButton = new Button("Add Series");

        HBox buttonRow = new HBox(10);
        buttonRow.setAlignment(Pos.CENTER);
        buttonRow.getChildren().addAll(courseButton, assignmentButton, seriesButton);

        headerBox.getChildren().addAll(buttonRow);

        this.setCenter(headerBox);
    }

    public Button getCourseButton() {
        return courseButton;
    }

    public Button getAssignmentButton() {
        return assignmentButton;
    }

    public Button getSeriesButton() {
        return seriesButton;
    }
}
