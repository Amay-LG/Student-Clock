package edu.ucsd.studentclock.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Initial view displayed when the application starts.
 *
 * The WelcomeView provides quick access to the most common
 * actions a user might perform when beginning a session:
 * creating courses, assignments, or assignment series.
 *
 * This class focuses solely on presenting navigation controls
 * and exposes the buttons so presenters can attach behavior.
 */
public class WelcomeView extends BorderPane {

    /** Buttons used to navigate to creation dialogs */
    private final Button courseButton;
    private final Button assignmentButton;
    private final Button seriesButton;

    public WelcomeView() {

        /**
         * Vertical container used to center the primary action
         * buttons within the view.
         */
        VBox headerBox = new VBox(10);
        headerBox.setAlignment(Pos.CENTER);
        headerBox.setPadding(new Insets(20));

        courseButton = new Button("Add Course");
        assignmentButton = new Button("Add Assignment");
        seriesButton = new Button("Add Series");

        /**
         * Horizontal container groups the creation buttons so
         * they appear in a single row for easy access.
         */
        HBox buttonRow = new HBox(10);
        buttonRow.setAlignment(Pos.CENTER);
        buttonRow.getChildren().addAll(
            courseButton,
            assignmentButton,
            seriesButton
        );

        headerBox.getChildren().add(buttonRow);

        /**
         * BorderPane center is used so the controls remain
         * visually centered regardless of window resizing.
         */
        this.setCenter(headerBox);
    }

    /** Provides access to the Add Course button */
    public Button getCourseButton() {
        return courseButton;
    }

    /** Provides access to the Add Assignment button */
    public Button getAssignmentButton() {
        return assignmentButton;
    }

    /** Provides access to the Add Series button */
    public Button getSeriesButton() {
        return seriesButton;
    }
}