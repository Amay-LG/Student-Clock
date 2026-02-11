package edu.ucsd.studentclock.presenter;

import edu.ucsd.studentclock.model.Model;
import edu.ucsd.studentclock.view.PriorityView;

public class PriorityPresenter extends AbstractPresenter<PriorityView> {
    private Runnable onBack;

    public PriorityPresenter(Model model, PriorityView view) {
        super(model, view);

        this.view.getBackButton().setOnAction(e -> {
            if (onBack != null)
                onBack.run();
        });
    }

    public void setOnBack(Runnable action) {
        this.onBack = action;
    }

    @Override
    public void updateView() {
        //get data from model
    }

    @Override
    public String getViewTitle() {
        return "Priority View";
    }
}