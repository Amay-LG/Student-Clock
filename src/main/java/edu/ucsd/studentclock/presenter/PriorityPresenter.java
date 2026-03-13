package edu.ucsd.studentclock.presenter;

import edu.ucsd.studentclock.model.*;
import edu.ucsd.studentclock.view.PriorityView;
import edu.ucsd.studentclock.view.SettingsView;
import edu.ucsd.studentclock.view.SetMockTimeView;
import edu.ucsd.studentclock.presenter.ObserverSubjectInterfaces.*;
import edu.ucsd.studentclock.util.TimeFormatter;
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
    private PriorityAssignmentItemFactory assignmentItemFactory;

    // clock used to update the display every second
    private Timeline clock;

    public PriorityPresenter(Model model, PriorityView view) {
        super(model, view);
        assignmentPresenters = new ArrayList<>();
        assignmentItemFactory = new PriorityAssignmentItemFactory(model);
        // This is a duplicate SettingsView - should only have one (future me problem)
        Stage popupSettings = new Stage();
        // Violating srp, probably will refactor later
        
        settingsView = new SettingsView(popupSettings);
        settingsPresenter = new SettingsPresenter(model, settingsView);
        settingsPresenter.addObserver(this);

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

        updateTimeLabel();
    }

    // public void update2() {
        
    // }

    @Override
    public void update() {
        System.out.println("DEBUG: Updating priority presenter------");
        // for (AssignmentPresenter av : assignmentPresenters) {
        //     av.refreshPriority();
        // }
        updateView();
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

            if (priorityPercent < 25) {
                continue;
            }

            PriorityAssignmentItemFactory.PriorityAssignmentItem assignmentItem =
                assignmentItemFactory.create(a, priorityPercent, this);

            AssignmentPresenter ap = assignmentItem.getAssignmentPresenter();
            assignmentPresenters.add(ap);

            // Add to view
            System.out.println("DEBUG: Adding assignment to view: " + a.getName() + " with priority percent: " + priorityPercent);
            view.addAssignmentView(assignmentItem.getAssignmentView());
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
        String formatted = TimeFormatter.formatTimeFullToPst(raw);
        view.setTimeLabel(formatted);
    }

    @Override
    public String getViewTitle() {
        return "Priority View";
    }
}