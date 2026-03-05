package edu.ucsd.studentclock.presenter;

import java.util.ArrayList;
import java.util.List;

import edu.ucsd.studentclock.model.*;
import edu.ucsd.studentclock.presenter.ObserverSubjectInterfaces.Observer;
import edu.ucsd.studentclock.presenter.ObserverSubjectInterfaces.Subject;
import edu.ucsd.studentclock.util.TimeFormatter;
import edu.ucsd.studentclock.view.SetMockTimeView;

public class SetMockTimePresenter extends AbstractPresenter<SetMockTimeView> implements Subject {
    private List<Observer> observers = new ArrayList<>();

    public SetMockTimePresenter(Model model, SetMockTimeView view) {
        super(model, view);

        view.getCurrTimeBtn().setOnAction(e -> {
            model.setCurrTime();
            notifyObservers();
        });

        view.getSetMockTimeBtn().setOnAction(e -> {
            String mockTimeStr = view.constructTimestamp();
            mockTimeStr = TimeFormatter.formatTimeFullToUTC(mockTimeStr);
            model.setMockTime(mockTimeStr);
            System.out.println("Setting mock time");
            notifyObservers();
        });
    }

    @Override
        public String getViewTitle() {
            return "Set Mock Time";
        }

    @Override
    public void updateView() {
        // Auto-generated method stub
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
            System.out.println("DEBUG: Mock time presenter notifying observers");
            o.update2();
        }
    }
    
}
