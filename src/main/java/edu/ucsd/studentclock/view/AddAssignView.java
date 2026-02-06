package edu.ucsd.studentclock.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class AddAssignView extends GridPane {
    private Button addBtn = new Button("Add assignment");
    private Button cancelBtn = new Button("Cancel");
    // made a private member variable for stage
    private Stage stage;

    public AddAssignView(Stage stage) {
        this.stage = stage;

        Text lblAssignName = new Text("Assignment name");
        TextField txtAssignName = new TextField();
        Text lblClassName = new Text("Class name");
        TextField txtClassName = new TextField();
        Text lblStartDate = new Text("Start date");
        TextField txtStartDate = new TextField();
        Text lblEndDate = new Text("Due date");
        TextField txtEndDate = new TextField();
        ButtonBar btnBar = new ButtonBar();
        btnBar.getButtons().addAll(addBtn, cancelBtn);


        cancelBtn.setOnAction(e->{
            this.hide();
        });

        this.setStyle("-fx-background-color: #FFFFFF;");

        GridPane grid = new GridPane();
        grid.setMinSize(400, 200);
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(25, 25, 25, 25));

        grid.add(lblAssignName, 0, 0);
        grid.add(txtAssignName, 1, 0);
        grid.add(lblClassName, 0, 1);
        grid.add(txtClassName, 1, 1);
        grid.add(lblStartDate, 0, 2);
        grid.add(txtStartDate, 1, 2);
        grid.add(lblEndDate, 0, 3);
        grid.add(txtEndDate, 1, 3);
        grid.add(btnBar, 1, 4);

        Scene scene = new Scene(grid);
        stage.setTitle("Add Assignment");
        stage.setScene(scene);
        // stage.show();
    }

    // made method to explicitly show the stage when we want to
    public void show() {
        stage.show();
    }

    public void hide() {
        stage.hide();
    }

    public Button getAddBtn() {
        return addBtn;
    }

    public Button getCancelBtn() {
        return cancelBtn;
    }

}
