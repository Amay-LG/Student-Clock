package edu.ucsd.studentclock;

import edu.ucsd.studentclock.model.Model;
import edu.ucsd.studentclock.presenter.FullViewPresenter;
import edu.ucsd.studentclock.presenter.PriorityPresenter;
import edu.ucsd.studentclock.presenter.PresenterManager;
import edu.ucsd.studentclock.repository.ExampleRepository;
import edu.ucsd.studentclock.view.FullView;
import edu.ucsd.studentclock.view.PriorityView;
import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start(Stage primaryStage) {
        ExampleRepository repository = new ExampleRepository();

        Model sharedModel = new Model();

        FullView view1 = new FullView();
        PriorityView view2 = new PriorityView();

        FullViewPresenter presenter1 = new FullViewPresenter(sharedModel, view1);
        PriorityPresenter presenter2 = new PriorityPresenter(sharedModel, view2);

        PresenterManager manager = new PresenterManager();
        manager.defineInteractions(primaryStage, "Student Clock", presenter1, presenter2);
    }

    public static void main(String[] args) {
        launch(args);
    }
}

