package edu.ucsd.studentclock;

import edu.ucsd.studentclock.model.Model;
import edu.ucsd.studentclock.presenter.AddAssignPresenter;
import edu.ucsd.studentclock.presenter.AddCoursePresenter;
import edu.ucsd.studentclock.presenter.ExamplePresenter1;
import edu.ucsd.studentclock.presenter.ExamplePresenter2;
import edu.ucsd.studentclock.presenter.PresenterManager;
import edu.ucsd.studentclock.presenter.WelcomePresenter;
import edu.ucsd.studentclock.repository.ExampleRepository;
import edu.ucsd.studentclock.view.AddAssignView;
import edu.ucsd.studentclock.view.AddCourseView;
import edu.ucsd.studentclock.view.ExampleView1;
import edu.ucsd.studentclock.view.ExampleView2;
import edu.ucsd.studentclock.view.WelcomeView;
import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start(Stage primaryStage) {
        ExampleRepository repository = new ExampleRepository();

        Model sharedModel = new Model();
        Stage popUpStage = new Stage();
        Stage popUpStage2 = new Stage();

        ExampleView1 view1 = new ExampleView1();
        ExampleView2 view2 = new ExampleView2();
        AddAssignView view3 = new AddAssignView(popUpStage);
        AddCourseView view4 = new AddCourseView(popUpStage2);
        WelcomeView welcomeView = new WelcomeView();

        ExamplePresenter1 presenter1 = new ExamplePresenter1(sharedModel, view1);
        ExamplePresenter2 presenter2 = new ExamplePresenter2(sharedModel, view2);
        AddAssignPresenter presenter3 = new AddAssignPresenter(sharedModel, view3);
        AddCoursePresenter presenter4 = new AddCoursePresenter(sharedModel, view4);
        WelcomePresenter welcomePresenter = new WelcomePresenter(sharedModel, welcomeView);

        PresenterManager manager = new PresenterManager();
        manager.defineInteractions(primaryStage, "Student Clock", presenter1, presenter2, presenter3, presenter4,
                welcomePresenter);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
