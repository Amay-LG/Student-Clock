package edu.ucsd.studentclock.presenter;

import java.util.List;
import java.util.ArrayList;

import edu.ucsd.studentclock.model.Assignment;
import edu.ucsd.studentclock.model.Model;
import edu.ucsd.studentclock.view.AddTimeEntryView;
import edu.ucsd.studentclock.view.AssignmentView;
import edu.ucsd.studentclock.view.ClockInView;
import edu.ucsd.studentclock.presenter.ObserverSubjectInterfaces.*;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;


public class AssignmentPresenter extends AbstractPresenter<AssignmentView> implements Subject, Observer{
    
    private Runnable onClockInBtn;
    private Runnable onAddTimeBtn;
    private Assignment assignment;
    private ClockInView clockInView;
    private ClockInViewPresenter clockInViewPresenter;
    private AddTimeEntryView addTimeEntryView;
    private AddTimeEntryPresenter addTimeEntryPresenter;
    private List<Observer> observers = new ArrayList<>();


    public AssignmentPresenter(Model model, AssignmentView view, Assignment assignment) {
        super(model, view);
        this.assignment = assignment;

        this.view.setCheckedStatus(assignment.isDone());
        
        this.view.getStatusBox().setOnMouseClicked(e -> {
            boolean newCheckedStatus = !this.view.isChecked();
            this.view.setCheckedStatus(newCheckedStatus);
            model.setAssignmentDoneStatus(this.assignment, newCheckedStatus);
        });
        
        Stage popUpClock = new Stage();
        this.clockInView = new ClockInView(popUpClock);
        this.clockInView.setAssignment(view.getAssignment());



        clockInViewPresenter = new ClockInViewPresenter(model, this.clockInView);

        clockInViewPresenter.setOnStop(() -> {
            refreshPriority();
            System.out.println("Timer stopped, entry saved");
        });


        popUpClock.setScene(clockInViewPresenter.getView()); 
        popUpClock.setTitle("Clock In");
        popUpClock.initOwner(view.getScene().getWindow());
        popUpClock.initModality(Modality.APPLICATION_MODAL);

            
        this.view.getClockInButton().setOnAction(e -> {

            clockInView.setTitle(view.getAssignment().getName());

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
        });

        popUpAddTime.initOwner(view.getScene().getWindow());
        popUpAddTime.initModality(Modality.APPLICATION_MODAL);

        this.view.getAddTimeButton().setOnAction(e -> {
            addTimeEntryView.show();

            if (onAddTimeBtn != null)
                onAddTimeBtn.run();
        });


        //updateView();
    }


    @Override
    public void update() {
        refreshPriority();
        // notifyObservers();
    }

    @Override
    public void update2() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'update2'");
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

    @Override
    public String getViewTitle() {
        return "Assignment";
    }

    public ClockInView getClockInView() {
        return this.clockInView;
    }

    //we will add the implementation for this later
    @Override
    public void updateView() {
        throw new UnsupportedOperationException("Unimplemented method 'updateView'");
    }

    private void refreshPriority() {
        double priorityValue = model.getPriority(assignment);
        double priorityPercent;
        if (priorityValue == Double.POSITIVE_INFINITY) {
            priorityPercent = 100;
        } else if (priorityValue == Double.NEGATIVE_INFINITY) {
            priorityPercent = 0;
        } else {
            priorityPercent = Math.min(100, Math.max(0, priorityValue / assignment.getEstimatedHours() * 100));
        }
        view.updateStatus(priorityPercent);
        // notifyObservers();
    }

    public void setOnClockIn(Runnable action) {
        this.onClockInBtn = action;
    }

    public void setOnAddTime(Runnable action) {
        this.onAddTimeBtn = action;
    }
}
