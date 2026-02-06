package edu.ucsd.studentclock.presenter;

import edu.ucsd.studentclock.model.Model;
import edu.ucsd.studentclock.view.AddCourseView;

public class AddCoursePresenter extends AbstractPresenter<AddCourseView> {

    private Runnable onAdd;
    private Runnable onCancel;

    public AddCoursePresenter(Model model, AddCourseView view) {
        super(model, view);
        this.view.getAddBtn().setOnAction(e -> {
            if (onAdd != null)
                onAdd.run();
        });
        this.view.getCancelBtn().setOnAction(e -> {
            if (onCancel != null)
                onCancel.run();
        });

        // updateView();
    }

    @Override
    public String getViewTitle() {
        return "Add Assignment";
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
