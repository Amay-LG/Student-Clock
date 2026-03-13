package edu.ucsd.studentclock;

import edu.ucsd.studentclock.datasource.*;
import edu.ucsd.studentclock.repository.Repository;
import edu.ucsd.studentclock.model.Model;

import edu.ucsd.studentclock.presenter.AddAssignPresenter;
import edu.ucsd.studentclock.presenter.AddCoursePresenter;
import edu.ucsd.studentclock.presenter.AddSeriesPresenter;
import edu.ucsd.studentclock.presenter.BurnDownPresenter;
import edu.ucsd.studentclock.presenter.FullViewPresenter;
import edu.ucsd.studentclock.presenter.PresenterManager;
import edu.ucsd.studentclock.presenter.PriorityPresenter;
import edu.ucsd.studentclock.presenter.SettingsPresenter;
import edu.ucsd.studentclock.presenter.WelcomePresenter;

import edu.ucsd.studentclock.view.AddAssignView;
import edu.ucsd.studentclock.view.AddCourseView;
import edu.ucsd.studentclock.view.AddSeriesView;
import edu.ucsd.studentclock.view.BurnDownView;
import edu.ucsd.studentclock.view.FullView;
import edu.ucsd.studentclock.view.PriorityView;
import edu.ucsd.studentclock.view.SettingsView;
import edu.ucsd.studentclock.view.WelcomeView;

import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage primaryStage) {
        DatabaseInitializer databaseInitializer = new DatabaseInitializer();
        databaseInitializer.initialize();
        
        ICourseDAO courseDAO = new CourseSQLDAO();
        ISeriesDAO seriesDAO = new SeriesSQLDAO();
        IAssignmentDAO assignmentDAO = new AssignmentSQLDAO();
        IWeeklyStudyHoursDAO weeklyStudyHoursDAO = new WeeklyStudyHoursSQLDAO();
        ITimeEntryDAO timeEntryDAO = new TimeEntrySQLDAO();

        courseDAO.setSeriesDAO(seriesDAO);
        courseDAO.setTimeEntryDAO(timeEntryDAO);

        seriesDAO.setCourseDAO(courseDAO);
        seriesDAO.setTimeEntryDAO(timeEntryDAO);

        assignmentDAO.setCourseDAO(courseDAO);
        assignmentDAO.setSeriesDAO(seriesDAO);
        assignmentDAO.setTimeEntryDAO(timeEntryDAO);

        timeEntryDAO.setAssignmentDAO(assignmentDAO);

        Repository repository = new Repository(courseDAO, seriesDAO, assignmentDAO, weeklyStudyHoursDAO, timeEntryDAO);
        Model sharedModel = new Model(repository);

        // Popup stages
        Stage popUpStage = new Stage();
        Stage popUpStage2 = new Stage();
        Stage popUpStage3 = new Stage();
        Stage popUpStage4 = new Stage();


        AddAssignView addAssignView = new AddAssignView(popUpStage);
        AddCourseView addCourseView = new AddCourseView(popUpStage2);
        AddSeriesView addSeriesView = new AddSeriesView(popUpStage3);
        WelcomeView welcomeView = new WelcomeView();
        FullView fullView = new FullView();


        PriorityView priorityView = new PriorityView();
        BurnDownView burnDownView = new BurnDownView();
        SettingsView settingsView = new SettingsView(popUpStage4);

        AddAssignPresenter addAssignPresenter = new AddAssignPresenter(sharedModel, addAssignView);

        AddCoursePresenter addCoursePresenter = new AddCoursePresenter(sharedModel, addCourseView);

        AddSeriesPresenter addSeriesPresenter = new AddSeriesPresenter(sharedModel, addSeriesView);

        FullViewPresenter fullViewPresenter = new FullViewPresenter(sharedModel, fullView);
        PriorityPresenter priorityPresenter = new PriorityPresenter(sharedModel, priorityView);

        WelcomePresenter welcomePresenter = new WelcomePresenter(sharedModel, welcomeView);
        SettingsPresenter settingsPresenter = new SettingsPresenter(sharedModel, settingsView);
        BurnDownPresenter burnDownPresenter = new BurnDownPresenter(sharedModel, burnDownView);

        // Presenter manager
        PresenterManager manager = new PresenterManager();
        manager.defineInteractions(primaryStage, "Student Clock", addAssignPresenter, addCoursePresenter, addSeriesPresenter, fullViewPresenter, 
                priorityPresenter, burnDownPresenter, settingsPresenter, welcomePresenter);

    }

    public static void main(String[] args) {
        launch(args);
    }
}
