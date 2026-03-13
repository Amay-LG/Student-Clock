package edu.ucsd.studentclock.presenter;

import java.time.LocalDate;
import java.util.List;

import edu.ucsd.studentclock.model.Assignment;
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

            // create the series
            Series newSeries = new Series(
                view.getSeriesName(),
                0,
                course,
                view.getLateDays()
            );

            model.addSeries(newSeries, course.getId());

            // get data from view
            LocalDate start = view.getStartDate();
            LocalDate end = view.getEndDate();

            int frequency = view.getFrequency();
            int numAssignments = view.getNumAssignments();
            int hours = view.getEstimatedHours();

            // create assignments automatically
            for (int i = 0; i < numAssignments; i++) {

                String assignmentName = view.getSeriesName() + " " + (i + 1);

                Assignment assignment = new Assignment(
                    assignmentName,
                    0,
                    start.toString(),
                    end.toString(),
                    end.toString(),   // late date
                    false,
                    newSeries,
                    course,
                    hours
                );

                model.addAssignment(
                    assignment,
                    newSeries.getId(),
                    course.getId()
                );

                start = end;
                end = end.plusDays(frequency);
            }

            view.eraseText();
            view.hide();

            if (onAdd != null) {
                onAdd.run();
            }
        });

        this.view.getCancelBtn().setOnAction(e -> {
            view.eraseText();
            view.hide();
        });
    }

    @Override
    public String getViewTitle() {
        return "Add Series";
    }

    @Override
    public void updateView() {
        throw new UnsupportedOperationException("Unimplemented method 'updateView'");
    }

    public void setOnAdd(Runnable action) {
        this.onAdd = action;
    }

    public void setOnCancel(Runnable action) {
        this.onCancel = action;
    }
}
