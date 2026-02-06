package edu.ucsd.studentclock.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class ExampleView1 extends BorderPane {
    private Button switchButton;
    private Button addCourseButton;
    private Button settingsButton;


    public ExampleView1() {
        //settings image for the settings button
        Image image = new Image(getClass().getResourceAsStream("/images/settings-image.png"));
        ImageView imageView = new ImageView(image);
        imageView.setFitWidth(24); //set the image size
        imageView.setFitHeight(24);
        imageView.setPreserveRatio(true);

        //headerbox for the switch view
        VBox headerBox = new VBox(10);
        headerBox.setAlignment(Pos.BOTTOM_RIGHT);
        headerBox.setPadding(new Insets(20));

        //header box for the settings and add course
        VBox headerBoxSettings = new VBox(10);
        headerBoxSettings.setAlignment(Pos.TOP_RIGHT);
        headerBoxSettings.setPadding(new Insets(20));

        //adding switch button into the hbox 
        switchButton = new Button("Switch Views");
        headerBox.getChildren().addAll(switchButton);
        this.setBottom(headerBox);

        //adding course button into the hbox
        addCourseButton = new Button("Add course");
        headerBoxSettings.getChildren().addAll(addCourseButton);
        HBox.setMargin(addCourseButton, new Insets(60));
        this.setLeft(addCourseButton);

        //adding the settings button into the hbox
        settingsButton = new Button();
        settingsButton.setGraphic(imageView);
        headerBoxSettings.getChildren().addAll(settingsButton);
        this.setRight(headerBoxSettings);

    }

    public Button getAddCourseButton() { 
        return addCourseButton;
    }
    public Button getSwitchButton() {
        return switchButton;
    }
}
