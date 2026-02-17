package edu.ucsd.studentclock.presenter;

import java.time.LocalDate;
import java.util.List;

import edu.ucsd.studentclock.model.Assignment;
import edu.ucsd.studentclock.model.Course;
import edu.ucsd.studentclock.model.Series;
import edu.ucsd.studentclock.model.Model;
import edu.ucsd.studentclock.view.AddAssignView;

public class AddAssignPresenter extends AbstractPresenter<AddAssignView> {

    private Runnable onAdd;
    private Runnable onCancel;

    public AddAssignPresenter(Model model, AddAssignView view) {
        super(model, view);

        view.hideErrorMsg();

        List<Course> courses = model.getCourses();
        view.setCourses(courses);

        // Add listener to course combo box to update series when course changes
        view.getCourseComboBox().setOnAction(e -> {
            Course selectedCourse = view.getSelectedCourse();
            if (selectedCourse != null) {
                List<Series> series = selectedCourse.getSeries();
                view.setSeries(series);
            } else {
                view.setSeries(List.of());
            }
        });

        this.view.getAddBtn().setOnAction(e -> {

            Course course = view.getSelectedCourse();
            if (course == null) {
                return;
            }

            String startDate = view.constructStartDate();
            String dueDate = view.constructDueDate();

            Integer seriesId = view.getSelectedSeriesId();
            Series series = view.getSelectedSeries();


            Assignment newAssign = new Assignment(view.getAssignName(), 0, startDate, dueDate, null, false, series, course, view.getEstimatedHours());  
            
            if (series != null) {
                int lateDays = series.getLateDays();
                newAssign.setLateDays(lateDays);
            }


            if (!model.addAssignment(newAssign, seriesId, course.getId())) {
                System.out.println("Error adding course: Course " + view.getAssignName() + " already exists");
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
        
    }


    public void setOnAdd(Runnable action) {
        this.onAdd = action;
    }

    public void setOnCancel(Runnable action) {
        this.onCancel = action;
    }
    
}
