package edu.ucsd.studentclock.presenter;

import edu.ucsd.studentclock.model.Model;
import edu.ucsd.studentclock.view.AssignmentView;
import edu.ucsd.studentclock.view.ClockInView;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class AssignmentPresenter extends AbstractPresenter<AssignmentView> {
    
    private Runnable onClockInBtn;
    private Runnable onAddTimeBtn;
    private ClockInView addClockInView;

    public AssignmentPresenter(Model model, AssignmentView view) {
        super(model, view);
        Stage popUpClock = new Stage();
        addClockInView = new ClockInView(popUpClock);

        Scene scene = new Scene(addClockInView);
            popUpClock.setScene(scene);
            popUpClock.setTitle("Clock In");
            popUpClock.initOwner(view.getScene().getWindow());
            popUpClock.initModality(Modality.APPLICATION_MODAL);

            
        this.view.getClockInButton().setOnAction(e -> {

            addClockInView.setTitle(view.getAssignmentTitle());

            addClockInView.show();

            if (onClockInBtn != null) {
                onClockInBtn.run();
            }
        });

        this.view.getAddTimeButton().setOnAction(e -> {
            if (onAddTimeBtn != null) 
                onAddTimeBtn.run();
        });


        //updateView();
    }

    @Override
    public String getViewTitle() {
        return "Assignment";
    }

    //we will add the implementation for this later
    @Override
    public void updateView() {
        throw new UnsupportedOperationException("Unimplemented method 'updateView'");
    }

    public void setOnClockIn(Runnable action) {
        this.onClockInBtn = action;
    }

    public void setOnAddTime(Runnable action) {
        this.onAddTimeBtn = action;
    }
}
