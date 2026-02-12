module edu.ucsd.studentclock {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires javafx.graphics;

    exports edu.ucsd.studentclock.view;
    exports edu.ucsd.studentclock.model;
    exports edu.ucsd.studentclock.presenter;
    exports edu.ucsd.studentclock.datasource;
    exports edu.ucsd.studentclock.repository;

    opens edu.ucsd.studentclock to javafx.fxml;
    exports edu.ucsd.studentclock;
}
