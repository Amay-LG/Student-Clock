package edu.ucsd.studentclock.presenter;

import edu.ucsd.studentclock.model.Assignment;
import edu.ucsd.studentclock.model.Model;
import edu.ucsd.studentclock.presenter.ObserverSubjectInterfaces.Observer;
import edu.ucsd.studentclock.view.AssignmentView;

public class PriorityAssignmentItemFactory {
    private final Model model;

    public PriorityAssignmentItemFactory(Model model) {
        this.model = model;
    }

    public PriorityAssignmentItem create(Assignment assignment, double priorityPercent, Observer observer) {
        AssignmentView assignmentView = new AssignmentView(
            assignment,
            assignment.getName(),
            assignment.getEndDate(),
            assignment.getEstimatedHours(),
            priorityPercent
        );

        AssignmentPresenter assignmentPresenter = new AssignmentPresenter(model, assignmentView, assignment);
        assignmentPresenter.addObserver(observer);

        return new PriorityAssignmentItem(assignmentView, assignmentPresenter);
    }

    public static class PriorityAssignmentItem {
        private final AssignmentView assignmentView;
        private final AssignmentPresenter assignmentPresenter;

        public PriorityAssignmentItem(AssignmentView assignmentView, AssignmentPresenter assignmentPresenter) {
            this.assignmentView = assignmentView;
            this.assignmentPresenter = assignmentPresenter;
        }

        public AssignmentView getAssignmentView() {
            return assignmentView;
        }

        public AssignmentPresenter getAssignmentPresenter() {
            return assignmentPresenter;
        }
    }
}