package edu.ucsd.studentclock.presenter;

import edu.ucsd.studentclock.model.*;
import edu.ucsd.studentclock.view.PriorityView;

import java.util.List;

public class PriorityPresenter extends AbstractPresenter<PriorityView> {
    private Runnable onBack;

    public PriorityPresenter(Model model, PriorityView view) {
        super(model, view);

        this.view.getBackButton().setOnAction(e -> {
            if (onBack != null)
                onBack.run();
        });
    }

    public void setOnBack(Runnable action) {
        this.onBack = action;
    }

    @Override
    public void updateView() {
        //get data from model
        updateAssignments();
    }

    private void updateAssignments() {
        List<Course> courses = model.getCourses();
        if (courses != null) {
            for (Course c : courses) {
                List<Assignment> assignments = c.getAssignments();
                if (assignments != null) {
                    for (Assignment a : assignments) {
                        view.addAssignment(a);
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