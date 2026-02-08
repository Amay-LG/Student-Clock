package edu.ucsd.studentclock.presenter;

import java.util.ArrayList;
import java.util.List;

import edu.ucsd.studentclock.model.Assignment;
import edu.ucsd.studentclock.model.Course;
import edu.ucsd.studentclock.model.Model;
import edu.ucsd.studentclock.view.AddCourseView;

public class AddCoursePresenter extends AbstractPresenter<AddCourseView> {

    private Runnable onAdd;
    private Runnable onCancel;

    public AddCoursePresenter(Model model, AddCourseView view) {
        super(model, view);
        this.view.getAddBtn().setOnAction(e -> {
            // id is set by the db, regardless of what is passed to the constructor
            Course newCourse = new Course(0,view.getCourseName());
            if (!model.addCourse(newCourse)) {
                System.out.println("Error adding course: Course " + view.getCourseName() + " already exists");
                view.showErrorMsg();
            }
            else {
                view.hideErrorMsg();
                view.hide();
                if (onAdd != null) { onAdd.run(); }
            }
                
        });
        this.view.getCancelBtn().setOnAction(e -> {
            view.hideErrorMsg();
            view.eraseText();
            view.hide();
        });

        updateView();
    }

    @Override
    public String getViewTitle() {
        return "Add Assignment";
    }



    public void setOnAdd(Runnable action) {
        this.onAdd = action;
    }

    public void setOnCancel(Runnable action) {
        this.onCancel = action;
    }

    public void updateView() {
        //get data from model

    }

}
