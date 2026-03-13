package edu.ucsd.studentclock.datasource;

import edu.ucsd.studentclock.model.Course;
import edu.ucsd.studentclock.model.Series;
import edu.ucsd.studentclock.model.TimeEntry;
import edu.ucsd.studentclock.model.Assignment;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TimeEntrySQLDAO implements ITimeEntryDAO {
    private static final String url = "jdbc:sqlite:studentclock.db?foreign_keys=on";

    private IAssignmentDAO assignmentDAO;

    public TimeEntrySQLDAO() {
        this.assignmentDAO = null;
    }

    public void setAssignmentDAO(IAssignmentDAO assignmentDAO) {
        this.assignmentDAO = assignmentDAO;
    }

    public double getTotalAssignmentTime() {
        // sql query that selects the duration of every time entry
        // this does not filter by assignment, so it gets all entries in the system
        String query = "SELECT duration_mins FROM time_entries;";

        // keep track of the running total of minutes
        double totalMinutes = 0.0;

        // open a connection to the sqlite database using the url
        // create a prepared statement using our query (the query is the SELECT...)
        try (Connection connection = DriverManager.getConnection(url);
            PreparedStatement preparedStatement = connection.prepareStatement(query)) {

            // execute the query and store the returned rows inside resultSet
            try (ResultSet resultSet = preparedStatement.executeQuery()) {

                // loop through each row returned from the query
                // resultSet.next() moves it to the next row
                while (resultSet.next()) {

                    // get the value inside the duration_mins column for the current row
                    // this represents the minutes logged for one time entry
                    double duration = resultSet.getDouble("duration_mins");

                    // add that duration to our running total
                    totalMinutes += duration;
                }
            }

        // if anything goes wrong with the database then
        // print the error so we can debug it
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // return the total number of minutes across all assignments
        return totalMinutes;
    }

    //list of time entries
    public List<TimeEntry> getTotalTimeEntries() {
        //all time entris
        String query = "SELECT * FROM time_entries;";
        List<TimeEntry> timeEntries = new ArrayList<>();

        try (Connection connection = DriverManager.getConnection(url);
            PreparedStatement preparedStatement = connection.prepareStatement(query)) {

            try (ResultSet resultSet = preparedStatement.executeQuery()) {

                    while (resultSet.next()) {
                        int id = resultSet.getInt("id");
                        //geet assignment id
                        int assignmentId = resultSet.getInt("assignment_id");
                        //get assignment from assignment id
                        Assignment assignment = assignmentDAO.getAssignmentById(assignmentId);
                        double durationMins = resultSet.getDouble("duration_mins");
                        String createdAt = resultSet.getString("created_at");
                        int isManual = resultSet.getInt("is_manual");
                        String startTime = resultSet.getString("start_time");
                        String endTime = resultSet.getString("end_time");

                        //create new time entry to put into the List
                        TimeEntry entry = new TimeEntry(
                            id,
                            assignment,  
                            durationMins,
                            createdAt,
                            isManual,     
                            startTime,
                            endTime
                        );

                        timeEntries.add(entry);
                    }
                }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return timeEntries;
  }

    // For Eram, potential constructor signature for TimeEntry:
    // TimeEntry entry = new TimeEntry(id, assignment, durationMins, createdAt, isManual, startTime, endTime);
    public List<TimeEntry> getTimeEntriesByAssignment(int assignmentId) {
        String query = "SELECT * FROM time_entries WHERE assignment_id = ?;";
        List<TimeEntry> timeEntries = new ArrayList<>();

        try (Connection connection = DriverManager.getConnection(url);
            PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, assignmentId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                Assignment assignment = assignmentDAO.getAssignmentById(assignmentId);

                if (assignment == null) {
                    return timeEntries;  
                }
                while (resultSet.next()) {
                    int id = resultSet.getInt("id");
                    double durationMins = resultSet.getDouble("duration_mins");
                    String createdAt = resultSet.getString("created_at");
                    int isManual = resultSet.getInt("is_manual");
                    String startTime = resultSet.getString("start_time");
                    String endTime = resultSet.getString("end_time");

                    

                    // TODO: validate constructor
                    // if the constructor changes, make sure that data layer is consistent with model layer
                    TimeEntry entry = new TimeEntry(
                        id,
                        assignment,  
                        durationMins,
                        createdAt,
                        isManual,    // isManual is an int that can be 0 or 1 
                        startTime,
                        endTime
                    );

                    timeEntries.add(entry);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return timeEntries;
    }

    // Private helper to get total minutes with existing connection (more efficient)
    public double getTotalMinutesWorked(int assignmentId, Connection connection) throws SQLException {
        String query = "SELECT SUM(duration_mins) FROM time_entries WHERE assignment_id = ?;";

        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, assignmentId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    double total = resultSet.getDouble(1);
                    return resultSet.wasNull() ? 0.0 : total;
                }
            }
        }

        return 0.0;
    }

    public int addTimeEntry(TimeEntry timeEntry) {
        String query = "INSERT INTO time_entries(assignment_id, duration_mins, created_at, is_manual, start_time, end_time) VALUES(?, ?, ?, ?, ?, ?);";
        
        try (Connection connection = DriverManager.getConnection(url);
            PreparedStatement preparedStatement = connection.prepareStatement(query);) {
            
            preparedStatement.setInt(1, timeEntry.getAssignment().getId());
            preparedStatement.setDouble(2, timeEntry.getDurationMins());
            preparedStatement.setString(3, timeEntry.getCreatedAt());
            preparedStatement.setInt(4, timeEntry.isManual());
            preparedStatement.setString(5, timeEntry.getStartTime());
            preparedStatement.setString(6, timeEntry.getEndTime());
            
            // try-except block to get auto-generated id from insertion
            int affectedRows = preparedStatement.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        System.out.print("Inserted timestamp - Id: " + timeEntry.getId() + ", Duration: " + timeEntry.getDurationMins());
                        return generatedKeys.getInt(1);
                    }
                }
            }
        } catch(SQLException e) {
            e.printStackTrace();
        }
        
        
        return -1;
    }

    public void clearData() {
        String deleteTimeEntries = "DELETE FROM time_entries;";
        String resetSequences = "DELETE FROM sqlite_sequence;";

        try (Connection connection = DriverManager.getConnection(url);
             Statement statement = connection.createStatement()) {
            statement.execute(deleteTimeEntries);
            statement.execute(resetSequences);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
