package edu.ucsd.studentclock.presenter;

import java.time.LocalDateTime;

import edu.ucsd.studentclock.model.Assignment;
import edu.ucsd.studentclock.model.Model;
import edu.ucsd.studentclock.model.TimeEntry;
import edu.ucsd.studentclock.view.AddTimeEntryView;

public class AddTimeEntryPresenter extends AbstractPresenter<AddTimeEntryView> {

    private Assignment assignment;
    private Runnable onSave;

    public AddTimeEntryPresenter(Model model, AddTimeEntryView view, Assignment assignment) {
        super(model, view);
        this.assignment = assignment;

        this.view.getAddBtn().setOnAction(e -> {
            double durationMinutes = view.getDurationMinutes();

            if (durationMinutes < 0) {
                view.showErrorMsg();
                return;
            }

            String startTime = view.constructStartTimestamp();
            String endTime = view.constructEndTimestamp();

            view.hideErrorMsg();

            // Get timestamps when button is clicked, not in constructor
            String startTime = view.constructStartTimestamp();
            String endTime = view.constructEndTimestamp();

            TimeEntry newEntry = new TimeEntry(
                0,
                assignment,
                durationMinutes,
                LocalDateTime.now().toString(),
                1,
                startTime,
                endTime
            );

            model.addTimeEntry(newEntry);
            view.clearFields();
            view.hide();

            if (onSave != null) onSave.run();
        });

        this.view.getCancelBtn().setOnAction(e -> {
            view.clearFields();
            view.hide();
        });
    }

    public void setOnSave(Runnable action) {
        this.onSave = action;
    }

    @Override
    public String getViewTitle() {
        return "Add Time Manually";
    }

    @Override
    public void updateView() {
        // no-op
    }
}