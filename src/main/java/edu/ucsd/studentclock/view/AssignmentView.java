package edu.ucsd.studentclock.view;

import edu.ucsd.studentclock.model.Assignment;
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

import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;

public class AssignmentView extends HBox {

    private Button clockInButton;
    private Button addTimeButton;
    private StackPane statusBox;
    private ImageView checkIcon;
    private Rectangle rect;

    private final String NORMAL_STYLE = "-fx-background-color: white;" + "-fx-border-color: #DDDDDD;" + "-fx-border-radius: 10;" + "-fx-background-radius: 10;";
    private final String DONE_STYLE = "-fx-background-color: #d5d5d5;" + "-fx-border-color: #DDDDDD;" + "-fx-border-radius: 10;" + "-fx-background-radius: 10;";


        //general layout for the labels, buttons etc.
    private Assignment assignment;

    private Label metaLabel;
    private String dueDate;
    private int hoursEstimated;
    private double status;

    public AssignmentView(Assignment assignment, String title, String dueDate, int hoursEstimated, double status) {

        this.assignment = assignment;
        this.dueDate = dueDate;
        this.hoursEstimated = hoursEstimated;
        this.status = status;

        // general layout
        this.setSpacing(15);
        this.setPadding(new Insets(12));
        this.setAlignment(Pos.CENTER_LEFT);
        this.setStyle(NORMAL_STYLE);

        // checkbox for if finished or not
        // Status box container
        statusBox = new StackPane();
        statusBox.setPrefSize(22, 22);   // makes it a square

        statusBox.setMinSize(22, 22);
        statusBox.setMaxSize(22, 22);
        statusBox.setStyle("-fx-border-color: black;" + "-fx-border-width: 2;");


        statusBox.setCursor(Cursor.HAND);

        // Checkmark image
        Image checkImage = new Image(getClass().getResourceAsStream("/images/checkmark.png"));
        checkIcon = new ImageView(checkImage);
        checkIcon.setFitWidth(14); //makes the image smaller 
        checkIcon.setFitHeight(14);
        checkIcon.setVisible(false);

        checkIcon.setFitWidth(14); //makes the image smaller 
        checkIcon.setFitHeight(14);
        checkIcon.setVisible(true); //makes the button visible (later we will make it so that at default not visible until clicked)

        // initialize priorityColors stuff
        // String[] priorityColors = {"white", "yellow", "orange", "red"};
        Color[] priorityColors = {Color.WHITE, Color.YELLOW, Color.ORANGE, Color.RED};
        int colorIdx = (int) status / 25;
        if (colorIdx == 4) colorIdx = 3;
        if (colorIdx < 0) colorIdx = 0;
        rect = new Rectangle(18, 18);
        rect.setFill(priorityColors[colorIdx]);
        statusBox.getChildren().add(rect);    
        statusBox.getChildren().add(checkIcon);  // checkmark renders ON TOP


        // Title and labels

        VBox textBox = new VBox(4);
        textBox.setAlignment(Pos.BOTTOM_LEFT);

        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");



        //metalabel
        metaLabel = new Label();
        metaLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: gray;");

        updateMetaLabel();  // initialize with correct time

        textBox.getChildren().addAll(titleLabel, metaLabel);

        //buttons
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);

        clockInButton = new Button("Clock In");
        addTimeButton = new Button("Add Time Manually");

        clockInButton.setStyle("-fx-font-size: 11px; -fx-background-color: #1E88E5; -fx-text-fill: white;");
        addTimeButton.setStyle("-fx-font-size: 11px; -fx-background-color: #1E88E5; -fx-text-fill: white;");

        buttonBox.getChildren().addAll(clockInButton, addTimeButton);

        this.getChildren().addAll(statusBox, textBox, buttonBox);
    }

    public Button getClockInButton() {
        return clockInButton;
    }

    public Button getAddTimeButton() {
        return addTimeButton;
    }

    public StackPane getStatusBox() {
        return statusBox;
    }

    public boolean isChecked() {
        return checkIcon.isVisible();
    }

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

    public Assignment getAssignment() {
        return assignment;
    }

    public void refresh() {
        updateMetaLabel();
    }

    public void updateStatus(double newStatus) {
        status = newStatus;
        Color[] priorityColors = {Color.WHITE, Color.YELLOW, Color.ORANGE, Color.RED};
        int colorIdx = (int) status / 25;
        if (colorIdx == 4) colorIdx = 3;
        if (colorIdx < 0) colorIdx = 0;
        rect.setFill(priorityColors[colorIdx]);
        updateMetaLabel();
    }

    private void updateMetaLabel() {
        int hours = assignment.getTotalHoursWorked();
        int minutes = assignment.getRemainingMinutes();

        String hoursDisplay = hours + "h " + minutes + "m / " + hoursEstimated + " hrs";
        String statusDisplay = "";

        if (status < 0) {
            statusDisplay = Math.round(Math.abs(status)) + "% ahead";
        } else if (status > 0) {
            statusDisplay = Math.round(status) + "% behind";
        } else {
            statusDisplay = "On Track";
        }
        System.out.println("Status: " + status);

        metaLabel.setText(
            "Due: " + dueDate +
            "   |   " + hoursDisplay +
            "   |   " + statusDisplay
        );
    }

}
