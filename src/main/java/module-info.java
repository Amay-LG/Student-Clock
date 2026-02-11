module edu.ucsd.studentclock {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires javafx.graphics;

    opens edu.ucsd.studentclock to javafx.fxml;
    exports edu.ucsd.studentclock;
}
