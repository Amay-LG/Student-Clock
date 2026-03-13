package edu.ucsd.studentclock.datasource;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;

public class DatabaseInitializer {
    private static final String url = "jdbc:sqlite:studentclock.db?foreign_keys=on";

    public void initialize() {
        String createCoursesTable = "CREATE TABLE IF NOT EXISTS courses (" 
                                      + "id INTEGER PRIMARY KEY AUTOINCREMENT, " 
                                      + "name TEXT NOT NULL UNIQUE" 
                                  + ");";
        
        String createSeriesTable = "CREATE TABLE IF NOT EXISTS series ("
                                     + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                                     + "name TEXT NOT NULL, "
                                     + "course_id INTEGER NOT NULL, "
                                     + "late_days INTEGER DEFAULT 0, "
                                     + "FOREIGN KEY(course_id) REFERENCES courses(id) ON DELETE CASCADE, "
                                     + "UNIQUE(name, course_id)"
                                 + ");";
        
        String createAssignmentsTable = "CREATE TABLE IF NOT EXISTS assignments ("
                                          + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                                          + "name TEXT NOT NULL, "
                                          + "start_date TEXT NOT NULL, "
                                          + "end_date TEXT NOT NULL, "
                                          + "late_date TEXT, "
                                          + "is_done INTEGER DEFAULT 0, "
                                          + "estimated_hours INTEGER DEFAULT 10, "
                                          + "series_id INTEGER, "
                                          + "course_id INTEGER NOT NULL, "
                                          + "FOREIGN KEY(series_id) REFERENCES series(id) ON DELETE CASCADE, "
                                          + "FOREIGN KEY(course_id) REFERENCES courses(id) ON DELETE CASCADE"
                                      + ");";

        String createWeeklyHoursTable = "CREATE TABLE IF NOT EXISTS study_time ("
                                          + "weekly_hours INTEGER"
                                      + ");";

        String createTimeEntriesTable = "CREATE TABLE IF NOT EXISTS time_entries ("
                                          + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                                          + "assignment_id INTEGER NOT NULL, "
                                          + "duration_mins REAL NOT NULL, "
                                          + "created_at TEXT NOT NULL, "
                                          + "is_manual INTEGER NOT NULL, "
                                          + "start_time TEXT NOT NULL, "
                                          + "end_time TEXT NOT NULL, "
                                          + "FOREIGN KEY(assignment_id) REFERENCES assignments(id) ON DELETE CASCADE"
                                      + ");";

        try (Connection connection = DriverManager.getConnection(url);
             Statement statement = connection.createStatement()) {
            statement.execute(createCoursesTable);
            statement.execute(createSeriesTable);
            statement.execute(createAssignmentsTable);
            statement.execute(createWeeklyHoursTable);
            statement.execute(createTimeEntriesTable);

            setDefaultWeeklyStudyHours(connection);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void setDefaultWeeklyStudyHours(Connection connection) {
        String checkQuery = "SELECT COUNT(*) FROM study_time;";
        String insertQuery = "INSERT INTO study_time(weekly_hours) VALUES(?);";

        try (Statement statement = connection.createStatement(); 
             ResultSet resultSet = statement.executeQuery(checkQuery)) {
            if (resultSet.next() && resultSet.getInt(1) == 0) {
                try (PreparedStatement preparedStatement = connection.prepareStatement(insertQuery)) {
                    preparedStatement.setInt(1, 0);
                    preparedStatement.executeUpdate();
                }
            }
        } catch(SQLException e) {
            e.printStackTrace();
        }
    }
}
