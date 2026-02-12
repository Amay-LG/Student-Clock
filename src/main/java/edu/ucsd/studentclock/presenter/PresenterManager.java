package edu.ucsd.studentclock.presenter;

import javafx.stage.Stage;

public class PresenterManager {
    public void defineInteractions(Stage stage, String appName,
            AddAssignPresenter addAssign,
            AddCoursePresenter addCourse,
            AddSeriesPresenter addSeries,
            FullViewPresenter fullView,
            WelcomePresenter welcome,
            ClockInViewPresenter clockView) {

        PresenterSwitcher switcher = new PresenterSwitcher(stage, appName);
        // This switches to the first view you see!
        switcher.switchTo(fullView);
    }
}
