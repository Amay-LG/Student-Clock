package edu.ucsd.studentclock.presenter;

import edu.ucsd.studentclock.model.Model;
import edu.ucsd.studentclock.view.ClockInView;

public class ClockInViewPresenter extends AbstractPresenter<ClockInView> {

    private Runnable onStart;
    private Runnable onPause;
    private Runnable onStop;
    private Runnable onCancel;

    public ClockInViewPresenter(Model model, ClockInView view) {
        super(model, view);

        // When Start is clicked
        this.view.getStartClockBtn().setOnAction(e -> {
            if (onStart != null)
                onStart.run();
        });

        // When Pause is clicked
        this.view.getPauseClockBtn().setOnAction(e -> {
            if (onPause != null)
                onPause.run();
        });

        // When Stop is clicked
        this.view.getStopClockBtn().setOnAction(e -> {
            if (onStop != null)
                onStop.run();
        });

        // Optional: Back button (if you add one to the view later)
        if (this.view.getCancelClockBtn() != null) {
            this.view.getCancelClockBtn().setOnAction(e -> {
                if (onCancel != null)
                    onCancel.run();
            });
        }
    }

    @Override
    public String getViewTitle() {
        return "Clock In";
    }

    @Override
    public void updateView() {
        // Later: update clock display from model if needed
        // For now, no-op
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
}