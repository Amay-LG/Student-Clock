package edu.ucsd.studentclock.presenter;

import edu.ucsd.studentclock.model.Model;
import edu.ucsd.studentclock.view.AddAssignView;
import edu.ucsd.studentclock.view.AddCourseView;
import edu.ucsd.studentclock.view.AddSeriesView;
import edu.ucsd.studentclock.view.WelcomeView;
import javafx.stage.Stage;

public class WelcomePresenter extends AbstractPresenter<WelcomeView> {
    // private Runnable onSwitch;
    private AddAssignView addAssignView;
    private AddCourseView addCourseView;
    private AddSeriesView addSeriesView;


    public WelcomePresenter(Model model, WelcomeView view) {
        super(model, view);

        // create popup view for assignment view
        Stage popUpAssign = new Stage();
        addAssignView = new AddAssignView(popUpAssign);

        // do the same for course view
        Stage popUpCourse = new Stage();
        addCourseView = new AddCourseView(popUpCourse);

        Stage popUpSeries = new Stage();
        addSeriesView = new AddSeriesView(popUpSeries);

        this.view.getCourseButton().setOnAction(e -> {
            addCourseView.show();
        });
        this.view.getAssignmentButton().setOnAction(e -> {
            addAssignView.show();
        });
        this.view.getSeriesButton().setOnAction(e -> {
            addSeriesView.show();
        });


        updateView();
    }

    /*
     * public void setOnSwitch(Runnable action) {
     * this.onSwitch = action;
     * }
     */

    @Override
    public String getViewTitle() {
        return "Welcome";
    }

    public void updateView() {
        // get data from model
    }
}
