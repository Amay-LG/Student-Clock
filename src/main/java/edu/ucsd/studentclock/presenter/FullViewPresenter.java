package edu.ucsd.studentclock.presenter;

import edu.ucsd.studentclock.model.Model;
import edu.ucsd.studentclock.view.AddAssignView;
import edu.ucsd.studentclock.view.AddCourseView;
import edu.ucsd.studentclock.view.AddSeriesView;
import edu.ucsd.studentclock.view.FullView;
import javafx.stage.Stage;
import edu.ucsd.studentclock.model.Course;
import edu.ucsd.studentclock.model.Assignment;

import java.util.ArrayList;
import java.util.List;

public class FullViewPresenter extends AbstractPresenter<FullView> {
    private Runnable onSwitch;
    private AddCourseView addCourseView;
    private AddSeriesView addSeriesView;
    private AddAssignView addAssignView;

    public FullViewPresenter(Model model, FullView view) {
        super(model, view);
        this.view.getSwitchButton().setOnAction(e -> {
            if (onSwitch != null)
                onSwitch.run();
        });

        Stage popUpCourse = new Stage();
        Stage popUpAssignment = new Stage();
        Stage popUpSeries = new Stage();

            addCourseView = new AddCourseView(popUpCourse);
            addSeriesView = new AddSeriesView(popUpSeries);
            addAssignView = new AddAssignView(popUpAssignment);

        this.view.getCoursesBtn().setOnAction(e -> {
            addCourseView.show();
        });
        this.view.getAssignmentBtn().setOnAction(e -> {
            addAssignView.show();
        });
        this.view.getSeriesBtn().setOnAction(e -> {
            addSeriesView.show();
        });

        updateView();
    }

    public void setOnSwitch(Runnable action) {
        this.onSwitch = action;
    }

    @Override
    public String getViewTitle() {
        return "Full View";
    }

    public void updateView() {
        //get data from model
        updateCourses();
    }

    private void updateCourses() {
        List<Course> courses = model.getCourses();
        for (Course course : courses) {
            List<String> assignNames = new ArrayList<>();
            for (Assignment a : course.getAssignments()) {
                assignNames.add(a.getName());
            }
            this.view.addCoursePane(course.getName(), assignNames);
        }
    }
}
