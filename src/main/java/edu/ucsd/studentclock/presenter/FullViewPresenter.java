package edu.ucsd.studentclock.presenter;

import edu.ucsd.studentclock.model.Model;
import edu.ucsd.studentclock.view.AddAssignView;
import edu.ucsd.studentclock.view.AddCourseView;
import edu.ucsd.studentclock.view.AddSeriesView;
import edu.ucsd.studentclock.view.AssignmentView;
import edu.ucsd.studentclock.view.ClockInView;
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
    private AddCoursePresenter addCoursePresenter;
    private AddSeriesPresenter addSeriesPresenter;
    private AddAssignPresenter addAssignPresenter;


    public FullViewPresenter(Model model, FullView view) {
        super(model, view);
        this.view.getSwitchButton().setOnAction(e -> {
            if (onSwitch != null)
                onSwitch.run();
        });

        Stage popUpCourse = new Stage();
        Stage popUpAssignment = new Stage();
        Stage popUpSeries = new Stage();
        Stage popUpClock = new Stage();


        addCourseView = new AddCourseView(popUpCourse);
        addSeriesView = new AddSeriesView(popUpSeries);
        addAssignView = new AddAssignView(popUpAssignment);
        

        addCoursePresenter = new AddCoursePresenter(model, addCourseView);
        addCoursePresenter.setOnAdd(()->{
            updateView();
            List<Course> updatedCourses = model.getCourses();
            addAssignView.setCourses(updatedCourses);
            addSeriesView.setCourses(updatedCourses);
        });


        addSeriesPresenter = new AddSeriesPresenter(model, addSeriesView);
        addSeriesPresenter.setOnAdd(() -> {
            updateView();
            List<Course> updatedCourses = model.getCourses();
            addAssignView.setCourses(updatedCourses);
            addSeriesView.setCourses(updatedCourses);
        });
        addAssignPresenter = new AddAssignPresenter(model, addAssignView);
        addAssignPresenter.setOnAdd(() -> {
            updateView();
        });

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

    private void updateSeries(){

    }

    private void updateCourses() {
        System.out.println("updateCourses called");
        this.view.clearCourses();
        List<Course> courses = model.getCourses();
        System.out.println("Got " + courses.size() + " courses");
        for (Course course : courses) {
            System.out.println("Course: " + course.getName() +
                             " has " + course.getSeries().size() + " series and " +
                             course.getAssignments().size() + " assignments");
            this.view.addCoursePaneWithSeries(course, (assignment) -> {
                String dummyProgress = "2 / 10 hours done";
                int dummyStatus = 30;
                AssignmentView assignView = new AssignmentView(assignment, assignment.getName(), assignment.getEndDate(), 10, assignment.getStatus());        
                // assignmentView.setCheckedStatus(assignment.isDone());
                new AssignmentPresenter(model, assignView, assignment);

                return assignView;
            });
        }
    }
}
