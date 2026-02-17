package edu.ucsd.studentclock.presenter;

import java.util.List;

import edu.ucsd.studentclock.model.Course;
import edu.ucsd.studentclock.model.Model;
import edu.ucsd.studentclock.model.Series;
import edu.ucsd.studentclock.view.AddSeriesView;

public class AddSeriesPresenter extends AbstractPresenter<AddSeriesView> {

    private Runnable onAdd;
    private Runnable onCancel;

    public AddSeriesPresenter(Model model, AddSeriesView view) {
        super(model, view);

        List<Course> courses = model.getCourses();
        view.setCourses(courses);

        this.view.getAddBtn().setOnAction(e -> {
            Course course = view.getSelectedCourse();
            if (course == null) {
                return;
            }
            Series newSeries = new Series(view.getSeriesName(), 0, course, view.getLateDays());
            model.addSeries(newSeries, course.getId());
            view.hide();
            if (onAdd != null) { onAdd.run(); }

        });
        this.view.getCancelBtn().setOnAction(e -> {
            view.eraseText();
            view.hide();
        });

        // updateView();
    }

    @Override
    public String getViewTitle() {
        return "Add Series";
    }

/**
 * Updates the view with data from the model. This method is
 * intended to be overridden by subclasses to update the view
 * with data from the model.
 * 
 * @throws UnsupportedOperationException if the method is not implemented
 */
    @Override
    public void updateView() {
        // TODO: get data from Model
        throw new UnsupportedOperationException("Unimplemented method 'updateView'");
    }

    public void setOnAdd(Runnable action) {
        this.onAdd = action;
    }

    public void setOnCancel(Runnable action) {
        this.onCancel = action;
    }
    
}
