package edu.ucsd.studentclock.view;

import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

public class BurnDownView extends BorderPane {
    private Button switchButton;

    public BurnDownView() {
        HBox headerBox = new HBox(10);
        headerBox.setAlignment(Pos.CENTER);
        headerBox.setPadding(new Insets(20));
        switchButton = new Button("Show Priority");
        headerBox.getChildren().add(switchButton);

        Label temp = new Label("Burn Down View");

        this.setTop(headerBox);
        this.setCenter(temp);
    }
    
    public Button getSwitchButton() {
        return switchButton;
    }
}
