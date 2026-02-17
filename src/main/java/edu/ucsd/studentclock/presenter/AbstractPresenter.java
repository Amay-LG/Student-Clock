package edu.ucsd.studentclock.presenter;

import edu.ucsd.studentclock.model.Model;
import edu.ucsd.studentclock.view.AddAssignView;
import javafx.scene.Scene;
import javafx.scene.layout.Region;

public abstract class AbstractPresenter<V extends Region> {
    protected Model model;
    protected V view;
    protected Scene scene;

    public AbstractPresenter(Model model, V view2) {
        this.model = model;
        this.view = view2;
        this.scene = new Scene(view2, 800, 600);
    }

    public abstract String getViewTitle();

    public abstract void updateView();

    public Scene getView() {
        return this.scene;
    }
}

