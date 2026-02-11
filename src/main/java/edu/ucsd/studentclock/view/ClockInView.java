package edu.ucsd.studentclock.view;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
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

    private Text clockText = new Text("00:00");

    private Timeline time;
    private int elapsedSeconds = 0;

    private Stage stage;

    public ClockInView(Stage stage) {
        this.stage = stage;

        setAlignment(Pos.CENTER);

        setHgap(15); 

        setVgap(20);

        setPadding(new Insets(25));

        clockText.setStyle ("-fx-font-size: 36px; -fx-font-weight: bold;");

        add(clockText, 0, 0, 3, 1);

        add(startClockBtn, 0, 1);

        add(pauseClockBtn, 1, 1);

        add(stopClockBtn, 2, 1);

        KeyFrame oneSecondFrame = new KeyFrame(
            Duration.seconds(1),
            e -> {
                elapsedSeconds++;
                updateClockText();
            }
        );

         time = new Timeline(oneSecondFrame);

        cancelClockBtn.setOnAction(e->{
            this.hide();
        });

        time.setCycleCount(Timeline.INDEFINITE); //sound keeps going until stopped

        startClockBtn.setOnAction(e -> time.play()); // begin/resume

        pauseClockBtn.setOnAction (e -> time.pause()); //pause

        stopClockBtn.setOnAction(e -> { //stop and reset 
            time.stop();
            elapsedSeconds = 0;
            updateClockText();

        });

    }

    //reset
     private void updateClockText() {
        int minutes = elapsedSeconds / 60;
        int seconds = elapsedSeconds % 60;
        clockText.setText(String.format("%02d:%02d", minutes, seconds));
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


}
