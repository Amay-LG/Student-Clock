package edu.ucsd.studentclock.presenter;

import edu.ucsd.studentclock.model.*;
import edu.ucsd.studentclock.view.AssignmentView;
import edu.ucsd.studentclock.view.PriorityView;
import edu.ucsd.studentclock.view.SettingsView;
import javafx.stage.Stage;
import java.util.List;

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
      List<Course> courses = model.getCourses();
      if (courses != null) {
          for (Course c : courses) {
              List<Assignment> assignments = c.getAssignments();
              if (assignments != null) {
                  for (Assignment a : assignments) {
                      // Create AssignmentView
                      AssignmentView assignView = new AssignmentView(        
                          a,
                          a.getName(),
                          a.getEndDate(),
                          10,  // dummy hoursEstimated
                          a.getStatus()
                      );

                      // Create AssignmentPresenter to wire everything up    
                      new AssignmentPresenter(model, assignView, a);

                      // Add the wired-up view to the container
                      view.addAssignmentView(assignView);
                  }
              }
          }
      }
  }

    @Override
    public String getViewTitle() {
        return "Priority View";
    }
}