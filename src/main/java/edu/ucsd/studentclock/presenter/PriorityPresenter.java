package edu.ucsd.studentclock.presenter;

import edu.ucsd.studentclock.model.*;
import edu.ucsd.studentclock.view.AssignmentView;
import edu.ucsd.studentclock.view.PriorityView;
import edu.ucsd.studentclock.view.SettingsView;
import javafx.stage.Stage;
import java.util.List;

  import java.util.ArrayList;
  import java.util.Comparator;

public class PriorityPresenter extends AbstractPresenter<PriorityView> {
    private Runnable onBack;
    private Runnable onSwitchBD;
    private SettingsView settingsView;
    private SettingsPresenter settingsPresenter;

    public PriorityPresenter(Model model, PriorityView view) {
        super(model, view);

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
            updateView();
        });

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
    }

    public void updateStudyHrs() {
        int hrs = model.getWeeklyHours();
        view.updateStudyHrs(hrs);
    }

    private void updateAssignments() {
        view.clearAssignments();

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
                double priority1 = model.getPriority(a1);
                double priority2 = model.getPriority(a2);

                // Sort descending (highest priority first)
                // Handle POSITIVE_INFINITY and NEGATIVE_INFINITY correctly    
                return Double.compare(priority2, priority1);
            }
        });

        for (Assignment a : allAssignments) {
            // Calculate priority for this assignment
            double priorityValue = model.getPriority(a);

            // Convert to percentage for display (or use as-is)
            // For now, we'll cap it at 100 for the color calculation
            int priorityPercent;
            if (priorityValue == Double.POSITIVE_INFINITY) {
                priorityPercent = 100; // Past due - max priority
            } else if (priorityValue == Double.NEGATIVE_INFINITY) {
                priorityPercent = 0; // Not started - min priority
            } else {
                // Convert to percentage (adjust this formula as needed)       
                priorityPercent = Math.min(100, Math.max(0, (int)(priorityValue / a.getEstimatedHours() * 100)));
            }

            // Create AssignmentView with calculated priority
            AssignmentView assignView = new AssignmentView(
                a,
                a.getName(),
                a.getEndDate(),
                a.getEstimatedHours(),
                priorityPercent
            );

            // Create AssignmentPresenter to wire everything up
            new AssignmentPresenter(model, assignView, a);

            // Add to view
            view.addAssignmentView(assignView);
        }
  }

    @Override
    public String getViewTitle() {
        return "Priority View";
    }
}