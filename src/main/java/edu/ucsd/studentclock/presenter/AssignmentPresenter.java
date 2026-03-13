package edu.ucsd.studentclock.presenter;

import java.util.List;
import java.util.ArrayList;

import edu.ucsd.studentclock.model.Assignment;
import edu.ucsd.studentclock.model.Model;
import edu.ucsd.studentclock.view.AddTimeEntryView;
import edu.ucsd.studentclock.view.AssignmentView;
import edu.ucsd.studentclock.view.ClockInView;
import edu.ucsd.studentclock.presenter.ObserverSubjectInterfaces.*;
import javafx.stage.Modality;
import javafx.stage.Stage;


public class AssignmentPresenter implements Subject {

    protected Model model;
    protected AssignmentView view;

    private Runnable onClockInBtn;
    private Runnable onAddTimeBtn;
    private Assignment assignment;
    private ClockInView clockInView;
    private ClockInViewPresenter clockInViewPresenter;
    
    private AddTimeEntryView addTimeEntryView;
    private AddTimeEntryPresenter addTimeEntryPresenter;
    private List<Observer> observers = new ArrayList<>();


    public AssignmentPresenter(Model model, AssignmentView view, Assignment assignment) {
        this.model = model;
        this.view = view;
        this.assignment = assignment;

        this.view.setCheckedStatus(assignment.isDone());

        this.view.getStatusBox().setOnMouseClicked(e -> {
            boolean newCheckedStatus = !this.view.isChecked();
            this.view.setCheckedStatus(newCheckedStatus);
            model.setAssignmentDoneStatus(this.assignment, newCheckedStatus);
        });

        Stage popUpClock = new Stage();
        this.clockInView = new ClockInView(popUpClock);

        clockInViewPresenter = new ClockInViewPresenter(model, this.clockInView);
        clockInViewPresenter.setAssignment(this.assignment);

        clockInViewPresenter.setOnStop(() -> {
            refreshPriority();
            System.out.println("Timer stopped, entry saved");
        });

        popUpClock.setScene(clockInViewPresenter.getView());
        popUpClock.setTitle("Clock In");
        popUpClock.initModality(Modality.APPLICATION_MODAL);


        this.view.getClockInButton().setOnAction(e -> {
            if (popUpClock.getOwner() == null) {
                popUpClock.initOwner(view.getScene().getWindow());
            }

            clockInView.setTitle(assignment.getName());

            clockInView.show();

            if (onClockInBtn != null) {
                onClockInBtn.run();
            }
        });

        Stage popUpAddTime = new Stage();
        this.addTimeEntryView = new AddTimeEntryView(popUpAddTime);
        this.addTimeEntryPresenter = new AddTimeEntryPresenter(model, this.addTimeEntryView, assignment);

        addTimeEntryPresenter.setOnSave(() -> {
            refreshPriority();
            notifyObservers();
        });

        popUpAddTime.initModality(Modality.APPLICATION_MODAL);

        this.view.getAddTimeButton().setOnAction(e -> {
            if (popUpAddTime.getOwner() == null) {
                popUpAddTime.initOwner(view.getScene().getWindow());
            }
            addTimeEntryView.show();

            if (onAddTimeBtn != null)
                onAddTimeBtn.run();
        });
    }

    @Override
    public void addObserver(Observer o){
        observers.add(o);
    }

    @Override
    public void removeObserver(Observer o){
        observers.remove(o);
    }

    @Override
    public void notifyObservers() {
        for (Observer o : observers) {
            o.update();
        }
    }

    public ClockInView getClockInView() {
        return this.clockInView;
    }

    //we will add the implementation for this later
    // @Override
    // public void updateView() {
    //     throw new UnsupportedOperationException("Unimplemented method 'updateView'");
    // }

    public void refreshPriority() { //Changed to public so it can be called in PriorityPresenter
        double priorityPercent = model.getPriorityPercent(assignment);
        view.updateMeta(
            assignment.getTotalHoursWorked(),
            assignment.getRemainingMinutes(),
            priorityPercent
        );
    }

    public void setOnClockIn(Runnable action) {
        this.onClockInBtn = action;
    }

    public void setOnAddTime(Runnable action) {
        this.onAddTimeBtn = action;
    }
}
