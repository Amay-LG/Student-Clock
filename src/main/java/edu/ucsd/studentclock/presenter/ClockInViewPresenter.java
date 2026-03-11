package edu.ucsd.studentclock.presenter;

import java.time.LocalDateTime;
import java.time.ZoneId;

import edu.ucsd.studentclock.model.Assignment;
import edu.ucsd.studentclock.model.Model;
import edu.ucsd.studentclock.model.TimeEntry;
import edu.ucsd.studentclock.view.ClockInView;

public class ClockInViewPresenter extends AbstractPresenter<ClockInView> {
    private Runnable onStart;
    private Runnable onPause;
    private Runnable onStop;
    private Runnable onCancel;
    private String startTime;
    private String endTime;
    private Assignment assignment;

    public ClockInViewPresenter(Model model, ClockInView view) {
        super(model, view);
        //view.hidePauseButton();

        this.view.getStartClockBtn().setOnAction(e -> {
            view.startTimer();
            startTime = LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant().toString();
                
            if (onStart != null)
                onStart.run();
        });

        this.view.getResumeClockBtn().setOnAction(e -> {
            view.resumeTimer();
            view.hideResumeButton();
            view.showStartButton();

            if (onStart != null)
                onStart.run();
        });

        this.view.getPauseClockBtn().setOnAction(e -> {
            view.pauseTimer();
            view.hideStartButton();
            view.showResumeButton();

            if (onPause != null)
                onPause.run();
        });

        this.view.getStopClockBtn().setOnAction(e -> {
            view.stopTimer();
            endTime = LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant().toString();

            // Only create time entry if start was clicked
            if (startTime != null) {
                double elapsedMinutes = view.getElapsedMinutes();
                Assignment assignment = this.assignment;

                TimeEntry newEntry = new TimeEntry(
                    0,
                    assignment,
                    elapsedMinutes,
                    LocalDateTime.now().toString(),
                    0,
                    startTime,
                    endTime
                );

                model.addTimeEntry(newEntry);
            }


            // reset
            view.restartTimer();
            view.showStartButton();
            view.hideResumeButton();
            startTime = null;
            endTime = null;

            if (onStop != null)
                onStop.run();
        });
        
        // stop timer and close window
        this.view.getCancelClockBtn().setOnAction(e -> {
            view.stopTimer(); 
            view.restartTimer();
            view.showStartButton();
            view.hideResumeButton();
            view.hide();
            startTime = null;
            endTime = null;

            if (onCancel != null)
                onCancel.run();
        });
    }
    @Override
    public String getViewTitle() {
        return "Clock In";
    }

    @Override
    public void updateView() {
        // TODO: not quite sure if this function has any use, no op?
    }


    public void setOnStart(Runnable action) {
        this.onStart = action;
    }

    public void setOnPause(Runnable action) {
        this.onPause = action;
    }

    public void setOnStop(Runnable action) {
        this.onStop = action;
    }

    public void setOnCancel(Runnable action) {
        this.onCancel = action;
    }

    public void setAssignment(Assignment assignment) {
        this.assignment = assignment;
    }
}