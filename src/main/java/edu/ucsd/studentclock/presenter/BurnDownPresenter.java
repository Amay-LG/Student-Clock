package edu.ucsd.studentclock.presenter;

import edu.ucsd.studentclock.view.BurnDownView;
import edu.ucsd.studentclock.model.Model;

public class BurnDownPresenter extends AbstractPresenter<BurnDownView> {
    private Runnable onSwitch;

    public BurnDownPresenter(Model model, BurnDownView view) {
        super(model, view);
        this.view.getSwitchButton().setOnAction(e -> {
            if (onSwitch != null) {
                onSwitch.run();
            }
        });
    }

    public void setOnSwitch(Runnable action) {
        this.onSwitch = action;
    }

    @Override
    public String getViewTitle() {
        return "Burn Down View";
    }

    public void updateView() {

    }
}
