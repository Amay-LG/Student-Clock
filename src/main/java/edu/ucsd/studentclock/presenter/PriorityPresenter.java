package edu.ucsd.studentclock.presenter;

import edu.ucsd.studentclock.model.*;
import edu.ucsd.studentclock.view.AssignmentView;
import edu.ucsd.studentclock.view.PriorityView;
import edu.ucsd.studentclock.view.SettingsView;
import edu.ucsd.studentclock.view.SetMockTimeView;
import edu.ucsd.studentclock.presenter.ObserverSubjectInterfaces.*;
import javafx.application.Platform;
import javafx.stage.Stage;
import java.util.List;
import java.util.Set;
import java.util.ArrayList;
import java.util.Comparator;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

public class PriorityPresenter extends AbstractPresenter<PriorityView> implements Observer{
    private Runnable onBack;
    private Runnable onSwitchBD;
    private SettingsView settingsView;
    private SettingsPresenter settingsPresenter;
    private SetMockTimeView setMockTimeView;
    private SetMockTimePresenter setMockTimePresenter;
    private List<AssignmentPresenter> assignmentPresenters;

    // clock used to update the display every second
    private Timeline clock;

    public PriorityPresenter(Model model, PriorityView view) {
        super(model, view);
        model.addObserver(this);
        assignmentPresenters = new ArrayList<>();
        // This is a duplicate SettingsView - should only have one (future me problem)
        Stage popupSettings = new Stage();
        // Violating srp, probably will refactor later
        settingsView = new SettingsView(popupSettings);
        settingsPresenter = new SettingsPresenter(model, settingsView);
        settingsPresenter.setOnSave(() -> {
            settingsView.disableText();
            String studyHours = settingsView.getStudyHours();
            int hrs = Integer.parseInt(studyHours);
            System.out.println("Setting hours to: " + hrs);
            model.setWeeklyHours(hrs); 
            updateStudyHrs();
        });

        Stage popupSetMockTime = new Stage();
        setMockTimeView = new SetMockTimeView(popupSetMockTime);
        setMockTimePresenter = new SetMockTimePresenter(model, setMockTimeView);
        setMockTimePresenter.addObserver(this);

        this.view.getBackButton().setOnAction(e -> {
            if (onBack != null)
                onBack.run();
        });

        this.view.getSettingsButton().setOnAction(e -> {
            settingsView.show();
        });

        this.view.getBigPictureButton().setOnAction(e -> {
            if (onSwitchBD != null) {
                onSwitchBD.run();
            }
        });

        this.view.getSetMockTimeButton().setOnAction(e -> {
            setMockTimeView.show();
        });

        clock = new Timeline(new KeyFrame(Duration.seconds(1), e -> updateTimeLabel()));
        clock.setCycleCount(Timeline.INDEFINITE);
        clock.play();
        updateView();
    

        updateTimeLabel();
    }

    public void update2() {
        for (AssignmentPresenter av : assignmentPresenters) {
            av.update();
        }
    }

    @Override
    public void update() {
        System.out.println("DEBUG: Updating priority presenter------");
        //updateView();
        updateStudyStatus();
        updateStudyHrs();
    }

    public void setOnBack(Runnable action) {
        this.onBack = action;
    }

    public void setOnSwitchBD(Runnable action) {
        this.onSwitchBD = action;
    }

    @Override
    public void updateView() {
        //get data from model
        updateStudyHrs();
        updateAssignments();
        updateTimeLabel();
        //TODO 
        updateStudyStatus();
    }

    
    public void updateStudyStatus(){
        List<Course> courses = model.getCourses();

        double sumOfPercents = 0;
        double totalAssignments = 0;
        int status = 0;
        String studyStatus = "On track";

        if (courses != null) {
            for (Course c : courses) {
                List<Assignment> assignments = c.getAssignments();
                if (assignments != null) {
                    for(Assignment a: assignments){
                        long daysToComplete = model.subtractDate(a.getStartDate(), a.getEndDate());
                        double totalDailyHrsNeeded = model.getTotalDailyHrsNeeded();
                        double assignmentWeight = (double) a.getEstimatedHours() / (totalDailyHrsNeeded * daysToComplete);
                        sumOfPercents += model.getPriorityPercent(a)*assignmentWeight;
                        totalAssignments += 1;
                    }
                }
            }
            if(totalAssignments != 0){
                status = (int) Math.round(sumOfPercents);
            }
        }
        if(status == 0){
            studyStatus = "On track";
        }
        else if(status < 0){
            studyStatus = -status + "% ahead";
        }
        else{
            studyStatus = status + "% behind";
        }
        view.updateOverallStudyStatus(studyStatus);
    }
    

    public void updateStudyHrs() {
        int mins = model.studyHrsRemaining();
        view.updateStudyHrs(mins);
    }

    private void updateAssignments() {
        System.out.println("DEBUG: PriorityView: Updating assignments");

        view.clearAssignments();
        assignmentPresenters.clear();

        List<Assignment> allAssignments = new ArrayList<>();
        List<Course> courses = model.getCourses();

        if (courses != null) {
            for (Course c : courses) {
                List<Assignment> assignments = c.getAssignments();
                if (assignments != null) {
                    allAssignments.addAll(assignments);
                }
            }
        }


        allAssignments.sort(new Comparator<Assignment>() {
            @Override
            public int compare(Assignment a1, Assignment a2) {
                // Sort descending by % behind (highest priority first)
                return Double.compare(calcPercent(a2), calcPercent(a1));
            }
        });

        for (Assignment a : allAssignments) {
            double priorityPercent = calcPercent(a);

            // Create AssignmentView with calculated priority
            AssignmentView assignView = new AssignmentView(
                a,
                a.getName(),
                a.getEndDate(),
                a.getEstimatedHours(),
                priorityPercent
            );

            // Create AssignmentPresenter to wire everything up
            // Edit: added PriorityPresenter as an Observer, 
            // Assignment is added as a Subject to the SetMockTimePresenter
            
            // AssignmentPresenter ap = new AssignmentPresenter(model, assignView, a);
            // ap.addObserver(this);
            // setMockTimePresenter.addObserver(ap);

            AssignmentPresenter ap = new AssignmentPresenter(model, assignView, a);
            ap.addObserver(this);
            assignmentPresenters.add(ap);

            // Add to view
            view.addAssignmentView(assignView);
        }
    }

    private double calcPercent(Assignment a) {
        return model.getPriorityPercent(a);
    }

    /**
     * Read current value from model and update view label with formatted string.
     */
    private void updateTimeLabel() {
        String raw = model.getTime();
        String formatted = Model.formatTime(raw, model.isUsingMockTime());
        view.setTimeLabel(formatted);
        // If mock time is active, the label should be static; stop the timeline.
        if (model.isUsingMockTime()) {
            if (clock != null && clock.getStatus() == javafx.animation.Animation.Status.RUNNING) {
                clock.stop();
            }
        } else {
            // Ensure the live clock is running when not using mock time.
            if (clock != null && clock.getStatus() != javafx.animation.Animation.Status.RUNNING) {
                clock.play();
            }
        }
    }

    @Override
    public String getViewTitle() {
        return "Priority View";
    }
}