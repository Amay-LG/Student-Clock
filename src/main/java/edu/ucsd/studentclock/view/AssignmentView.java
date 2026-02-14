package edu.ucsd.studentclock.view;

import edu.ucsd.studentclock.model.Assignment;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

public class AssignmentView extends HBox {

    private Button clockInButton;
    private Button addTimeButton;

    private Assignment assignment;

    public AssignmentView(Assignment assignment, String dueDate, String progress, String status) {

        this.assignment = assignment;

        //general layout for the labels, buttons etc.
        this.setSpacing(15);
        this.setPadding(new Insets(12));
        this.setAlignment(Pos.CENTER_LEFT);
        this.setStyle("-fx-background-color: white;" + "-fx-border-color: #DDDDDD;" + "-fx-border-radius: 10;" + "-fx-background-radius: 10;");

        // checkbox for if finished or not
        // Status box container
        StackPane statusBox = new StackPane();
        statusBox.setPrefSize(22, 22);   // makes it a square
        statusBox.setMinSize(22, 22);
        statusBox.setMaxSize(22, 22);
        statusBox.setStyle(
                "-fx-border-color: black;" + //color of box
                "-fx-border-width: 2;" //makes border thicker
        );

        // Checkmark image
        Image checkImage = new Image(getClass().getResourceAsStream("/images/checkmark.png"));
        ImageView checkIcon = new ImageView(checkImage);
        checkIcon.setFitWidth(14); //makes the image smaller 
        checkIcon.setFitHeight(14);
        checkIcon.setVisible(true); //makes the button visible (later we will make it so that at default not visible until clicked)

        statusBox.getChildren().add(checkIcon);

        // Title and labels
        VBox textBox = new VBox(4);
        textBox.setAlignment(Pos.BOTTOM_LEFT);

        Label titleLabel = new Label(assignment.getName());
        titleLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;"); //styling of the title

        Label metaLabel = new Label("Due: " + dueDate + "   |   " + progress + "   |   " + status);
        metaLabel.setStyle("-fx-font-size: 10px;-fx-text-fill: gray;"); //styling of the labels on the bottom 

        textBox.getChildren().addAll(titleLabel, metaLabel);

        // clock in and add time manually buttons
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);

        clockInButton = new Button("Clock In");
        addTimeButton = new Button("Add Time Manually");

        clockInButton.setStyle("-fx-font-size: 11px; -fx-background-color: #1E88E5; -fx-text-fill: white;"); //styling of clock in 
        addTimeButton.setStyle("-fx-font-size: 11px; -fx-background-color: #1E88E5; -fx-text-fill: white;"); //styling of manual button

        buttonBox.getChildren().addAll(clockInButton, addTimeButton);

        this.getChildren().addAll(statusBox, textBox, buttonBox);
    }

    public Button getClockInButton() {
        return clockInButton;
    }

    public Button getAddTimeButton() {
        return addTimeButton;
    }

    public Assignment getAssignment() {
        return assignment;
    }
}
