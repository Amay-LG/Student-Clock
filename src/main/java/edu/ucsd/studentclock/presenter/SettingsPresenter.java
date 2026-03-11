package edu.ucsd.studentclock.presenter;

import edu.ucsd.studentclock.view.SettingsView;

import java.util.ArrayList;
import java.util.List;

import edu.ucsd.studentclock.model.Model;
import edu.ucsd.studentclock.presenter.ObserverSubjectInterfaces.*;

public class SettingsPresenter extends AbstractPresenter<SettingsView> implements Subject{
    private Runnable onSave;
    private List<Observer> observers = new ArrayList<Observer>();

    public SettingsPresenter(Model model, SettingsView view) {
        super(model, view);
        
        //update the values when save button is pressed
        this.view.setOnSave(() -> {
            view.disableText();
            String studyHours = view.getStudyHours();
            int hrs = Integer.parseInt(studyHours);
            System.out.println("Settings hours to: " + hrs);
            model.setWeeklyHours(hrs);
        });


        //save button 
        this.view.getSaveButton().setOnAction(e -> {
            if (onSave != null) {
                onSave.run();
            }
            notifyObservers();
        });

        // Cancel button
        this.view.getCancelButton().setOnAction(e -> {
            view.hide();
        });

        // Edit button
        this.view.getEditButton().setOnAction(e -> {
            view.enableText();
        });

        updateView();
    }

    // public void setOnCancel(Runnable action) {
    //    this.onCancel = action;
    // } 

    public void setOnSave(Runnable action) {
        onSave = action;
    }

    public void updateView() {

    }

    public String getViewTitle() {
        return "Settings View";
    }

    @Override
    public void addObserver(Observer o) {
        observers.add(o);
    }

    @Override
    public void removeObserver(Observer o) {
        observers.remove(o);
    }

    @Override
    public void notifyObservers() {
        for (Observer o : observers) {
            o.update();
        }
    }
}


