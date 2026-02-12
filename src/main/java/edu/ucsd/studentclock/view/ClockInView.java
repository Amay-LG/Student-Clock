package edu.ucsd.studentclock.view;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.control.Button;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;

public class ClockInView extends GridPane {
    private Button startClockBtn = new Button ("Start");
    private Button stopClockBtn = new Button ("Stop");
    private Button pauseClockBtn = new Button ("Pause");
    private Button cancelClockBtn = new Button ("Cancel");
    private Button resumeClockBtn = new Button ("Resume");

    private Text clockText = new Text("00:00:00");

    private Text title = new Text();
    
    private String timeEntry;

    private Timeline time;
    private int elapsedMilliseconds = 0;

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

        add(clockText, 0, 1, 4, 1);

        add(startClockBtn, 0, 2);

        add(resumeClockBtn, 0, 2);

        resumeClockBtn.setVisible(false);
        resumeClockBtn.setManaged(false);

        add(pauseClockBtn, 1, 2);

        add(stopClockBtn, 2, 2);

        add(cancelClockBtn, 3, 2);

        startClockBtn.setMinWidth(90);
        pauseClockBtn.setMinWidth(90);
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

        time.setCycleCount(Timeline.INDEFINITE); //sound keeps going until stopped

        startClockBtn.setOnAction(e -> { // reset/begin
            elapsedMilliseconds = 0;
            updateClockText();
            time.play(); 
         }); 

        resumeClockBtn.setOnAction(e -> { //resume
            startClockBtn.setVisible(true);
            time.play(); 
        }); 

        pauseClockBtn.setOnAction (e -> { //pause
            time.pause();
            resumeClockBtn.setVisible(true);
            resumeClockBtn.setManaged(true);
            startClockBtn.setVisible(false);
            startClockBtn.setManaged(false);
        }); 

        stopClockBtn.setOnAction(e -> { //stop
            timeEntry = formattedTime(elapsedMilliseconds);
            //print the time
            System.out.println("Saved Time: " + timeEntry);
            startClockBtn.setVisible(true);
            startClockBtn.setManaged(true);

            resumeClockBtn.setVisible(false);
            resumeClockBtn.setManaged(false);
            time.stop();
        });

    }

    //update the other parts
     private void updateClockText() {
        int hours = elapsedMilliseconds / 3600000;
        int minutes = elapsedMilliseconds / 60000;
        int seconds = (elapsedMilliseconds / 1000) % 60;
        clockText.setText(String.format("%02d:%02d:%02d", hours, minutes, seconds));
    }

    public void hide() {
        stage.hide();
    }

    public void show() {
        stage.show();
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

    public int getElapsedMilliseconds() {
        return elapsedMilliseconds;
    }

    public String formattedTime(int elapsedMilliseconds) {
        int hours = elapsedMilliseconds / 3600000;
        int minutes = elapsedMilliseconds / 60000;
        int seconds = (elapsedMilliseconds / 1000) % 60;
        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }
}
