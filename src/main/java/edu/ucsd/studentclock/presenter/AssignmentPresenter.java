package edu.ucsd.studentclock.presenter;

import edu.ucsd.studentclock.model.Model;
import edu.ucsd.studentclock.model.Assignment;
import edu.ucsd.studentclock.view.AssignmentView;
import edu.ucsd.studentclock.view.ClockInView;
import javafx.stage.Stage;

public class AssignmentPresenter extends AbstractPresenter<AssignmentView> {
    
    private Runnable onClockInBtn;
    private Runnable onAddTimeBtn;
    private ClockInView addClockInView;
    private Assignment assignment;

    public AssignmentPresenter(Model model, AssignmentView view, Assignment assignment) {
        super(model, view);
        this.assignment = assignment;

        this.view.setCheckedStatus(assignment.isDone());
        
        this.view.getStatusBox().setOnMouseClicked(e -> {
            boolean newCheckedStatus = !this.view.isChecked();
            this.view.setCheckedStatus(newCheckedStatus);
            model.setAssignmentDoneStatus(this.assignment, newCheckedStatus);
        });

        this.view.getClockInButton().setOnAction(e -> {
            if (onClockInBtn != null) 
                onClockInBtn.run();
        });

        this.view.getAddTimeButton().setOnAction(e -> {
            if (onAddTimeBtn != null) 
                onAddTimeBtn.run();
        });

        Stage popUpClock = new Stage();

        addClockInView = new ClockInView(popUpClock);

        this.view.getClockInButton().setOnAction(e -> {
            addClockInView.show();
        });
        //updateView();
    }

    @Override
    public String getViewTitle() {
        return "Assignment";
    }

    //we will add the implementation for this later
    @Override
    public void updateView() {
        throw new UnsupportedOperationException("Unimplemented method 'updateView'");
    }

    public void setOnClockIn(Runnable action) {
        this.onClockInBtn = action;
    }

    public void setOnAddTime(Runnable action) {
        this.onAddTimeBtn = action;
    }
}
