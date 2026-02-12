package edu.ucsd.studentclock;


import edu.ucsd.studentclock.datasource.SQLDataSource;
import edu.ucsd.studentclock.model.Model;

import edu.ucsd.studentclock.presenter.AddAssignPresenter;
import edu.ucsd.studentclock.presenter.AddCoursePresenter;
import edu.ucsd.studentclock.presenter.AddSeriesPresenter;
import edu.ucsd.studentclock.presenter.ClockInViewPresenter;
import edu.ucsd.studentclock.presenter.FullViewPresenter;
import edu.ucsd.studentclock.presenter.PresenterManager;

import edu.ucsd.studentclock.presenter.WelcomePresenter;

import edu.ucsd.studentclock.repository.Repository;

import edu.ucsd.studentclock.view.AddAssignView;
import edu.ucsd.studentclock.view.AddCourseView;
import edu.ucsd.studentclock.view.AddSeriesView;
import edu.ucsd.studentclock.view.ClockInView;
import edu.ucsd.studentclock.view.FullView;
import edu.ucsd.studentclock.view.WelcomeView;

import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage primaryStage) {

        SQLDataSource dataSource = new SQLDataSource();
        Repository repository = new Repository(dataSource);
        Model sharedModel = new Model(repository);

        // Popup stages
        Stage popUpStage = new Stage();
        Stage popUpStage2 = new Stage();
        Stage popUpStage3 = new Stage();
        Stage popUpStage4 = new Stage();

        // Views
        AddAssignView addAssignView = new AddAssignView(popUpStage);
        AddCourseView addCourseView = new AddCourseView(popUpStage2);
        AddSeriesView addSeriesView = new AddSeriesView(popUpStage3);
        ClockInView clockInView = new ClockInView(popUpStage4);
        WelcomeView welcomeView = new WelcomeView();
        FullView fullView = new FullView();

        // Presenters
        ClockInViewPresenter clockInViewPresenter = new ClockInViewPresenter(sharedModel, clockInView);
        AddAssignPresenter addAssignPresenter = new AddAssignPresenter(sharedModel, addAssignView);

        AddCoursePresenter addCoursePresenter = new AddCoursePresenter(sharedModel, addCourseView);

        AddSeriesPresenter addSeriesPresenter = new AddSeriesPresenter(sharedModel, addSeriesView);

        FullViewPresenter fullViewPresenter = new FullViewPresenter(sharedModel, fullView);

        WelcomePresenter welcomePresenter = new WelcomePresenter(sharedModel, welcomeView);

        // Presenter manager
        PresenterManager manager = new PresenterManager();
        manager.defineInteractions(
                primaryStage,
                "Student Clock",
                addAssignPresenter,
                addCoursePresenter,
                addSeriesPresenter,
                fullViewPresenter,
                welcomePresenter,
                clockInViewPresenter
        );
    }

    public static void main(String[] args) {
        launch(args);
    }
}
