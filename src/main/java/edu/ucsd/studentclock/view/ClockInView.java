package edu.ucsd.studentclock.view;

import edu.ucsd.studentclock.model.Assignment;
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


public class ClockInView extends GridPane {
    private Button startClockBtn = new Button ("Start");
    private Button stopClockBtn = new Button ("Stop");
    private Button pauseClockBtn = new Button ("Pause");
    private Button cancelClockBtn = new Button ("Cancel");
    private Button resumeClockBtn = new Button ("Resume");

    private Assignment assignment = null;

    private Text clockText = new Text("00:00:00");

    private Text title = new Text();
    
    private Timeline time;
    private double elapsedMilliseconds = 0;

    private Stage stage;

    public ClockInView(Stage stage) {
        this.stage = stage;

        setAlignment(Pos.CENTER);

        setHgap(15); 

        setVgap(20);

        setPadding(new Insets(25));

        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        
        clockText.setStyle ("-fx-font-size: 36px; -fx-font-weight: bold;");
        
        add(title, 0, 0, 4, 1);
        
        //make the title always centered no matter the name of the assignment
        GridPane.setHalignment(title, HPos.CENTER);

        HBox buttonContainer = new HBox(15);
        buttonContainer.setAlignment(Pos.CENTER);

        buttonContainer.getChildren().addAll(
            startClockBtn, 
            resumeClockBtn, 
            //pauseClockBtn, 
            stopClockBtn, 
            cancelClockBtn
        );

        this.add(buttonContainer, 0, 2, 4, 1);
        GridPane.setHalignment(buttonContainer, HPos.CENTER);


        add(clockText, 0, 1, 4, 1);

        /*
        add(startClockBtn, 0, 2);

        add(resumeClockBtn, 0, 2);
        */

        resumeClockBtn.setVisible(false);
        resumeClockBtn.setManaged(false);

        /*
        add(pauseClockBtn, 1, 2);

        add(stopClockBtn, 2, 2);

        add(cancelClockBtn, 3, 2);
        */

        startClockBtn.setMinWidth(90);
        //pauseClockBtn.setMinWidth(90);
        stopClockBtn.setMinWidth(90);
        cancelClockBtn.setMinWidth(90);

        GridPane.setHalignment(clockText, HPos.CENTER);
        GridPane.setValignment(clockText, VPos.CENTER);

        KeyFrame oneMillisecondFrame = new KeyFrame(
            Duration.millis(1),
            e -> {
                elapsedMilliseconds++;
                updateClockText();
            }
        );

         time = new Timeline(oneMillisecondFrame);

        cancelClockBtn.setOnAction(e->{
            this.hide();
        });

        time.setCycleCount(Timeline.INDEFINITE); //time keeps going until stopped


    }

    //update the other parts
     private void updateClockText() {
        int hours = (int) (elapsedMilliseconds / 3600000);
        int minutes = (int) (elapsedMilliseconds / 60000) % 60;
        int seconds = (int) (elapsedMilliseconds / 1000) % 60;
        clockText.setText(String.format("%02d:%02d:%02d", hours, minutes, seconds));
    }

    public void hide() {
        stage.hide();
    }

    public void show() {
        stage.show();
    }

    public void restartTimer () {
        elapsedMilliseconds = 0;
        updateClockText();

    }
    

    public void startTimer() {
        time.play();
        updateClockText();
    }

    public void resumeTimer() {
        time.play();
    }

    public void pauseTimer() {
        time.pause();
    }

    public void stopTimer() {
        time.stop();
    }

    public void showStartButton() {
        startClockBtn.setVisible(true);
        startClockBtn.setManaged(true);
    }

    public void hideStartButton() {
        startClockBtn.setVisible(false);
        startClockBtn.setManaged(false);
    }

    public void showResumeButton() {
        resumeClockBtn.setVisible(true);
        resumeClockBtn.setManaged(true);
    }

    public void hideResumeButton() {
        resumeClockBtn.setVisible(false);
        resumeClockBtn.setManaged(false);
    }

    public void showPauseButton() {
        pauseClockBtn.setVisible(true);
        pauseClockBtn.setManaged(true);
    }

    public void hidePauseButton() {
        pauseClockBtn.setVisible(false);
        pauseClockBtn.setManaged(false);
    }

 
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

    public void setTitle(String assignmentName) {
        title.setText("Time spent for " + assignmentName);
    }

    public double getElapsedMilliseconds() {
        return elapsedMilliseconds;
    }

    public double getElapsedMinutes() {
        return getElapsedMilliseconds()/60000;
    }


    public String getFormattedTime(int elapsedMilliseconds) {
        int hours = elapsedMilliseconds / 3600000;
        int minutes = (elapsedMilliseconds / 60000) % 60;
        int seconds = (elapsedMilliseconds / 1000) % 60;
        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }

    public void setAssignment(Assignment assignment) {
        this.assignment = assignment;
    }
    
    public Assignment getAssignment() {
        return this.assignment;
    }
}
