package edu.ucsd.studentclock.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import javafx.scene.control.*;
import javafx.scene.text.Text;

/**
 * View responsible for displaying application settings.
 *
 * Currently this view allows the user to configure weekly study hours.
 * Editing is disabled by default and must be explicitly enabled
 * through the Edit button to prevent accidental modifications.
 *
 * The view only manages UI elements and exposes controls to the presenter.
 */
public class SettingsView extends BorderPane {

    /**
     * Optional callback executed when settings are saved.
     * Allows presenters to attach logic without tightly coupling
     * this view to application behavior.
     */
    private Runnable onSave;

    /** Window that contains the settings form */
    private Stage stage;

    /** Action buttons for interacting with the settings form */
    private Button cancelBtn;
    private Button editBtn;
    private Button saveBtn;

    /** Label and input field for weekly study hours */
    private Text weeklyHrsLabel;
    private TextField weeklyHrsText;

    public SettingsView(Stage stage) {
        this.stage = stage;

        weeklyHrsLabel = new Text("Study Hours per Week");

        /**
         * Text field is disabled initially so users must explicitly
         * click Edit before modifying settings.
         */
        weeklyHrsText = new TextField("");
        weeklyHrsText.setDisable(true);

        cancelBtn = new Button("Cancel");
        editBtn = new Button("Edit");
        saveBtn = new Button("Save");

        /**
         * ButtonBar groups form actions and keeps
         * platform-specific button ordering consistent.
         */
        ButtonBar btnBar = new ButtonBar();
        btnBar.getButtons().addAll(cancelBtn, editBtn, saveBtn);

        /**
         * GridPane organizes the settings form elements into
         * a simple and structured layout.
         */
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

    /** Displays the settings window */
    public void show() {
        stage.show();
    }

    /** Hides the settings window */
    public void hide() {
        stage.hide();
    }

    /** Disables editing of the study hours field */
    public void disableText() {
        weeklyHrsText.setDisable(true);
    }

    /** Enables editing of the study hours field */
    public void enableText() {
        weeklyHrsText.setDisable(false);
    }

    /** Returns the value entered for weekly study hours */
    public String getStudyHours() {
        return weeklyHrsText.getText();
    }

    /** Provides access to the Edit button */
    public Button getEditButton() {
        return editBtn;
    }

    /** Provides access to the Cancel button */
    public Button getCancelButton() {
        return cancelBtn;
    }

    /** Provides access to the Save button */
    public Button getSaveButton() {
        return saveBtn;
    }

    /**
     * Registers a callback to be executed when settings are saved.
     * This keeps UI logic separate from application logic.
     */
    public void setOnSave(Runnable action) {
        onSave = action;
    }
}