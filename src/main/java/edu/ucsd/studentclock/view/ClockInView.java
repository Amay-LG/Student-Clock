package edu.ucsd.studentclock.view;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.control.Button;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * View responsible for displaying the clock-in timer for an assignment.
 *
 * This view allows the user to start, pause, resume, stop, or cancel
 * time tracking. The timer updates continuously and displays elapsed
 * time in HH:MM:SS format.
 *
 * Business logic for saving time entries is handled elsewhere; this
 * class focuses purely on UI behavior and timer visualization.
 */
public class ClockInView extends GridPane {

    /** Timer control buttons */
    private Button startClockBtn = new Button("Start");
    private Button stopClockBtn = new Button("Stop");
    private Button pauseClockBtn = new Button("Pause");
    private Button cancelClockBtn = new Button("Cancel");
    private Button resumeClockBtn = new Button("Resume");

    /** Text displaying the running timer */
    private Text clockText = new Text("00:00:00");

    /** Title displaying the assignment being tracked */
    private Text title = new Text();

    /**
     * Timeline used to update the timer continuously.
     * The timer increments elapsedMilliseconds each frame.
     */
    private Timeline time;

    /** Tracks total elapsed time for the current session */
    private double elapsedMilliseconds = 0;

    /** Window containing this timer view */
    private Stage stage;

    public ClockInView(Stage stage) {
        this.stage = stage;

        setAlignment(Pos.CENTER);
        setHgap(15);
        setVgap(20);
        setPadding(new Insets(25));

        /** Style the title so it stands out visually */
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        /** Larger font size for the timer display */
        clockText.setStyle("-fx-font-size: 36px; -fx-font-weight: bold;");

        add(title, 0, 0, 4, 1);

        /**
         * Ensures the title stays centered regardless of
         * assignment name length.
         */
        GridPane.setHalignment(title, HPos.CENTER);

        /**
         * Container for all timer control buttons.
         * Using an HBox keeps buttons aligned horizontally.
         */
        HBox buttonContainer = new HBox(15);
        buttonContainer.setAlignment(Pos.CENTER);

        buttonContainer.getChildren().addAll(
            startClockBtn,
            resumeClockBtn,
            stopClockBtn,
            cancelClockBtn
        );

        this.add(buttonContainer, 0, 2, 4, 1);
        GridPane.setHalignment(buttonContainer, HPos.CENTER);

        add(clockText, 0, 1, 4, 1);

        /**
         * Resume button is hidden initially since the timer
         * has not yet been paused.
         */
        resumeClockBtn.setVisible(false);
        resumeClockBtn.setManaged(false);

        /** Ensure consistent button sizing */
        startClockBtn.setMinWidth(90);
        stopClockBtn.setMinWidth(90);
        cancelClockBtn.setMinWidth(90);

        GridPane.setHalignment(clockText, HPos.CENTER);
        GridPane.setValignment(clockText, VPos.CENTER);

        /**
         * Timeline frame that increments elapsed time and updates
         * the display every millisecond.
         */
        KeyFrame oneMillisecondFrame = new KeyFrame(
            Duration.millis(1),
            e -> {
                elapsedMilliseconds++;
                updateClockText();
            }
        );

        time = new Timeline(oneMillisecondFrame);

        /** Timer runs indefinitely until explicitly stopped */
        time.setCycleCount(Timeline.INDEFINITE);
    }

    /**
     * Updates the timer display by converting elapsed milliseconds
     * into hours, minutes, and seconds.
     */
    private void updateClockText() {
        int hours = (int) (elapsedMilliseconds / 3600000);
        int minutes = (int) (elapsedMilliseconds / 60000) % 60;
        int seconds = (int) (elapsedMilliseconds / 1000) % 60;

        clockText.setText(
            String.format("%02d:%02d:%02d", hours, minutes, seconds)
        );
    }

    /** Hides the timer window */
    public void hide() {
        stage.hide();
    }

    /** Displays the timer window */
    public void show() {
        stage.show();
    }

    /**
     * Resets the timer to zero while keeping the UI visible.
     */
    public void restartTimer() {
        elapsedMilliseconds = 0;
        updateClockText();
    }

    /** Starts the timer and updates the display */
    public void startTimer() {
        time.play();
        updateClockText();
    }

    /** Resumes a paused timer */
    public void resumeTimer() {
        time.play();
    }

    /** Temporarily pauses the timer */
    public void pauseTimer() {
        time.pause();
    }

    /** Stops the timer completely */
    public void stopTimer() {
        time.stop();
    }

    /** Shows the start button */
    public void showStartButton() {
        startClockBtn.setVisible(true);
        startClockBtn.setManaged(true);
    }

    /** Hides the start button */
    public void hideStartButton() {
        startClockBtn.setVisible(false);
        startClockBtn.setManaged(false);
    }

    /** Shows the resume button */
    public void showResumeButton() {
        resumeClockBtn.setVisible(true);
        resumeClockBtn.setManaged(true);
    }

    /** Hides the resume button */
    public void hideResumeButton() {
        resumeClockBtn.setVisible(false);
        resumeClockBtn.setManaged(false);
    }

    /** Shows the pause button */
    public void showPauseButton() {
        pauseClockBtn.setVisible(true);
        pauseClockBtn.setManaged(true);
    }

    /** Hides the pause button */
    public void hidePauseButton() {
        pauseClockBtn.setVisible(false);
        pauseClockBtn.setManaged(false);
    }

    /** Accessors used by the Presenter to attach event handlers */

    public Button getResumeClockBtn() {
        return resumeClockBtn;
    }

    public Button getCancelClockBtn() {
        return cancelClockBtn;
    }

    public Button getStartClockBtn() {
        return startClockBtn;
    }

    public Button getPauseClockBtn() {
        return pauseClockBtn;
    }

    public Button getStopClockBtn() {
        return stopClockBtn;
    }

    /**
     * Sets the title showing which assignment
     * the timer is currently tracking.
     */
    public void setTitle(String assignmentName) {
        title.setText("Time spent for " + assignmentName);
    }

    /** Returns elapsed time in milliseconds */
    public double getElapsedMilliseconds() {
        return elapsedMilliseconds;
    }

    /** Returns elapsed time converted to minutes */
    public double getElapsedMinutes() {
        return getElapsedMilliseconds() / 60000;
    }

    /**
     * Utility function for formatting a millisecond value
     * into HH:MM:SS format.
     */
    public String getFormattedTime(int elapsedMilliseconds) {

        int hours = elapsedMilliseconds / 3600000;
        int minutes = (elapsedMilliseconds / 60000) % 60;
        int seconds = (elapsedMilliseconds / 1000) % 60;

        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }
}
