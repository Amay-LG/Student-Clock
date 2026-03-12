package edu.ucsd.studentclock.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.scene.control.*;
import javafx.scene.text.Text;

public class SettingsView extends BorderPane{
    private Runnable onSave;
    private Stage stage;
    private Button cancelBtn;
    private Button editBtn;
    private Button saveBtn;
    private Text weeklyHrsLabel;
    private TextField weeklyHrsText;

    public SettingsView(Stage stage) {
        this.stage = stage;

        weeklyHrsLabel = new Text("Study Hours per Week");
        weeklyHrsText = new TextField("");
        weeklyHrsText.setDisable(true);

        cancelBtn = new Button("Cancel");
        // Should maybe have event handlers in the presenter (future me problem)
        // cancelBtn.setOnAction(e -> {
        //     this.hide();
        // });

        editBtn = new Button("Edit");
        // editBtn.setOnAction(e -> {
        //     weeklyHrsText.setDisable(false);
        // });

        saveBtn = new Button("Save");
        // saveBtn.setOnAction(e -> {
        //     if (onSave != null) {
        //         System.out.println("saving");
        //         onSave.run();
        //     }
        // });

        ButtonBar btnBar = new ButtonBar();
        btnBar.getButtons().addAll(cancelBtn, editBtn, saveBtn);

        GridPane grid = new GridPane();
        grid.setMinSize(400, 100);
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(25, 25, 25, 25));

        grid.add(weeklyHrsLabel, 0, 0);
        grid.add(weeklyHrsText, 1, 0);
        grid.add(btnBar, 1, 2);

        Scene scene = new Scene(grid);
        stage.setTitle("Settings");
        stage.setScene(scene);
    }

    public void show() {
        stage.show();
    }

    public void hide() {
        stage.hide();
    }

    public void disableText() {
        weeklyHrsText.setDisable(true);
    }

    public void enableText() {
        weeklyHrsText.setDisable(false);
    }

    public String getStudyHours() {
        return weeklyHrsText.getText();
    }

    public Button getEditButton() {
        return editBtn;
    }

    public Button getCancelButton() {
        return cancelBtn;
    }

    public Button getSaveButton() {
        return saveBtn;
    }

    public void setOnSave(Runnable action) {
        System.out.println("Setting save function");
        onSave = action;
    }
}
