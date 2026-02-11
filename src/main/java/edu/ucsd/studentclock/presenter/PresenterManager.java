package edu.ucsd.studentclock.presenter;

import javafx.stage.Stage;

public class PresenterManager {
    public void defineInteractions(Stage stage, String appName,
            AddAssignPresenter addAssign,
            AddCoursePresenter addCourse,
            AddSeriesPresenter addSeries,
            FullViewPresenter fullView,
            PriorityPresenter priority,
            WelcomePresenter welcome) {

        PresenterSwitcher switcher = new PresenterSwitcher(stage, appName);

        fullView.setOnSwitch(() -> {
            priority.updateView();
            switcher.switchTo(priority);
        });

        priority.setOnBack(() -> {
            // fullView.updateView();
            switcher.switchTo(fullView);
        });

        // This switches to the first view you see!
        switcher.switchTo(fullView);
    }
}
