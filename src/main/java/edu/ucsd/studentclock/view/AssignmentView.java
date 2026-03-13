package edu.ucsd.studentclock.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

/**
 * UI component representing a single assignment card.
 *
 * Each AssignmentView displays the assignment title, due date,
 * estimated vs worked time, progress status, and actions for
 * clocking time or manually adding time.
 *
 * This class focuses purely on visual representation and user
 * interaction elements. Business logic is handled elsewhere.
 */
public class AssignmentView extends HBox {

    /** Action buttons available for the assignment */
    private Button clockInButton;
    private Button addTimeButton;

    /**
     * Container representing the assignment completion state.
     * A colored rectangle indicates priority/status and a
     * checkmark overlay indicates completion.
     */
    private StackPane statusBox;
    private ImageView checkIcon;
    private Rectangle rect;

    /** Styles used for active vs completed assignments */
    private final String NORMAL_STYLE =
        "-fx-background-color: white;" +
        "-fx-border-color: #DDDDDD;" +
        "-fx-border-radius: 10;" +
        "-fx-background-radius: 10;";

    private final String DONE_STYLE =
        "-fx-background-color: #d5d5d5;" +
        "-fx-border-color: #DDDDDD;" +
        "-fx-border-radius: 10;" +
        "-fx-background-radius: 10;";

    /** Label displaying due date, worked time, and progress status */
    private Label metaLabel;

    /** Assignment metadata used for display */
    private String dueDate;
    private int hoursEstimated;
    private double status;

    /** Tracks time logged for the assignment */
    private int hoursWorked;
    private int minutesWorked;

    public AssignmentView(String title, String dueDate, int hoursEstimated, double status) {

        this.dueDate = dueDate;
        this.hoursEstimated = hoursEstimated;
        this.status = status;

        /**
         * Configure base layout of the assignment card.
         * HBox is used so the status icon, text block,
         * and action buttons appear horizontally.
         */
        this.setSpacing(15);
        this.setPadding(new Insets(12));
        this.setAlignment(Pos.CENTER_LEFT);
        this.setStyle(NORMAL_STYLE);

        /**
         * Container for the status indicator.
         * This box shows both the priority color and
         * an optional checkmark when the assignment
         * is marked as complete.
         */
        statusBox = new StackPane();
        statusBox.setPrefSize(22, 22);
        statusBox.setMinSize(22, 22);
        statusBox.setMaxSize(22, 22);

        statusBox.setStyle(
            "-fx-border-color: black;" +
            "-fx-border-width: 2;"
        );

        statusBox.setCursor(Cursor.HAND);

        /**
         * Load checkmark icon used when an assignment
         * is marked as completed.
         */
        Image checkImage =
            new Image(getClass().getResourceAsStream("/images/checkmark.png"));

        checkIcon = new ImageView(checkImage);
        checkIcon.setFitWidth(14);
        checkIcon.setFitHeight(14);

        /** Hidden by default until the assignment is completed */
        checkIcon.setVisible(false);

        /**
         * Priority color indicates how far ahead or behind
         * the assignment progress is relative to expectation.
         */
        Color[] priorityColors =
            {Color.WHITE, Color.YELLOW, Color.ORANGE, Color.RED};

        int colorIdx = (int) (status / 25);

        if (colorIdx == 4) colorIdx = 3;
        if (colorIdx < 0) colorIdx = 0;

        rect = new Rectangle(18, 18);
        rect.setFill(priorityColors[colorIdx]);

        /** Rectangle renders underneath the checkmark icon */
        statusBox.getChildren().add(rect);
        statusBox.getChildren().add(checkIcon);

        /**
         * Text container showing assignment title
         * and metadata information.
         */
        VBox textBox = new VBox(4);
        textBox.setAlignment(Pos.BOTTOM_LEFT);

        Label titleLabel = new Label(title);
        titleLabel.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;"
        );

        metaLabel = new Label();
        metaLabel.setStyle(
            "-fx-font-size: 10px;" +
            "-fx-text-fill: gray;"
        );

        /** Initialize metadata label with starting values */
        updateMetaLabel(hoursWorked, minutesWorked);

        textBox.getChildren().addAll(titleLabel, metaLabel);

        /**
         * Container for assignment action buttons.
         * Buttons allow the user to start a timer
         * or manually log time for the assignment.
         */
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);

        clockInButton = new Button("Clock In");
        addTimeButton = new Button("Add Time Manually");

        clockInButton.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-background-color: #1E88E5;" +
            "-fx-text-fill: white;"
        );

        addTimeButton.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-background-color: #1E88E5;" +
            "-fx-text-fill: white;"
        );

        buttonBox.getChildren().addAll(clockInButton, addTimeButton);

        /** Assemble all UI components into the assignment card */
        this.getChildren().addAll(statusBox, textBox, buttonBox);
    }

    /** Provides access to the clock-in button */
    public Button getClockInButton() {
        return clockInButton;
    }

    /** Provides access to the manual time entry button */
    public Button getAddTimeButton() {
        return addTimeButton;
    }

    /** Returns the clickable completion status box */
    public StackPane getStatusBox() {
        return statusBox;
    }

    /** Returns whether the assignment is currently marked complete */
    public boolean isChecked() {
        return checkIcon.isVisible();
    }

    /**
     * Updates the completion state of the assignment.
     * Completed assignments appear faded and display a checkmark.
     */
    public void setCheckedStatus(boolean check) {
        checkIcon.setVisible(check);

        if (check) {
            this.setStyle(DONE_STYLE);
            this.setOpacity(0.6);
        } else {
            this.setStyle(NORMAL_STYLE);
            this.setOpacity(1.0);
        }
    }

    /** Refreshes the metadata label using the current time values */
    public void refresh() {
        updateMetaLabel(hoursWorked, minutesWorked);
    }

    /**
     * Updates the assignment status percentage and adjusts
     * the priority color accordingly.
     */
    public void updateStatus(double newStatus) {
        status = newStatus;

        Color[] priorityColors =
            {Color.WHITE, Color.YELLOW, Color.ORANGE, Color.RED};

        int colorIdx = (int) (status / 25);

        if (colorIdx == 4) colorIdx = 3;
        if (colorIdx < 0) colorIdx = 0;

        rect.setFill(priorityColors[colorIdx]);

        updateMetaLabel(hoursWorked, minutesWorked);
    }

    /**
     * Updates the metadata label that displays due date,
     * logged work time, and progress status.
     */
    private void updateMetaLabel(int hours, int minutes) {

        String hoursDisplay =
            hours + "h " + minutes + "m / " + hoursEstimated + " hrs";

        String statusDisplay = "";

        if (status < 0) {
            statusDisplay = Math.round(Math.abs(status)) + "% ahead";
        } else if (status > 0) {
            statusDisplay = Math.round(status) + "% behind";
        } else {
            statusDisplay = "On Track";
        }

        metaLabel.setText(
            "Due: " + dueDate +
            "   |   " + hoursDisplay +
            "   |   " + statusDisplay
        );
    }

    /**
     * Updates tracked work time and recalculates the
     * metadata display.
     */
    public void updateMeta(int hours, int minutes, double newStatus) {

        this.hoursWorked = hours;
        this.minutesWorked = minutes;
        this.status = newStatus;

        updateMetaLabel(hoursWorked, minutesWorked);
    }

}