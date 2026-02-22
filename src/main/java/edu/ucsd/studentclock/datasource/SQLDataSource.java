package edu.ucsd.studentclock.datasource;

import edu.ucsd.studentclock.model.TimeEntry;
import edu.ucsd.studentclock.model.Course;
import edu.ucsd.studentclock.model.Series;
import edu.ucsd.studentclock.model.Assignment;
import java.sql.*;
import java.util.List;
import java.util.ArrayList;

public class SQLDataSource implements IDataSource {
    private final String url = "jdbc:sqlite:studentclock.db?foreign_keys=on";


    public SQLDataSource() {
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

        // NOTE: startDate and endDate are nullable to accomodate manual time entries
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
        } catch (SQLException e) {
            e.printStackTrace();
        }

        addWeeklyHours();
    }

    

    public List<Course> getCourses() {
        String query = "SELECT * FROM courses;";
        List<Course> courses = new ArrayList<>();

        try (Connection connection = DriverManager.getConnection(url);
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)) {
            while (resultSet.next()) {
                String name = resultSet.getString("name");
                int id = resultSet.getInt("id");

                Course course = new Course(name, id);
                course.setSeries(getSeriesByCourse(course, connection));
                course.setAssignments(getAssignmentsByCourse(course, connection));

                courses.add(course);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return courses;
    }
    
    public Course getCourseById(int id) {
        try (Connection connection = DriverManager.getConnection(url)) {
            return getCourseById(id, connection);
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    private Course getCourseById(int id, Connection connection) throws SQLException {
        String query = "SELECT * FROM courses WHERE id = ?;";

        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, id);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    String name = resultSet.getString("name");

                    Course course = new Course(name, id);
                    course.setSeries(getSeriesByCourse(course, connection));
                    course.setAssignments(getAssignmentsByCourse(course, connection));

                    return course;
                }
            }
        }

        return null;
    }

    private Course getShallowCourseById(int id, Connection connection) throws SQLException {
        String query = "SELECT * FROM courses WHERE id = ?;";

        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, id);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return new Course(resultSet.getString("name"), id);
                }
            }
        }

        return null;
    }

    private List<Series> getSeriesByCourse(Course course, Connection connection) throws SQLException {
        String query = "SELECT * FROM series WHERE course_id = ?;";
        List<Series> seriesList = new ArrayList<>();

        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, course.getId());

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    String name = resultSet.getString("name");
                    int id = resultSet.getInt("id");
                    int late_date = resultSet.getInt("late_days");

                    Series series = new Series(name, id, course, late_date);
                    series.setAssignments(getAssignmentsBySeriesId(series, course, connection));

                    seriesList.add(series);
                }
            }
        }

        return seriesList;
    }

    private List<Assignment> getAssignmentsByCourse(Course course, Connection connection) throws SQLException {
        String query = "SELECT * FROM assignments WHERE course_id = ?;";
        List<Assignment> assignmentsList = new ArrayList<>();

        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, course.getId());

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    String name = resultSet.getString("name");
                    int id = resultSet.getInt("id");
                    String startDate = resultSet.getString("start_date");
                    String endDate = resultSet.getString("end_date");
                    String lateDate = resultSet.getString("late_date");
                    boolean isDone = resultSet.getInt("is_done") == 1;
                    int estimatedHours = resultSet.getInt("estimated_hours"); 
                    int seriesId = resultSet.getInt("series_id");

                    Series series = getSeriesById(seriesId);

                    Assignment assignment = new Assignment(name, id, startDate, endDate, lateDate, isDone, series, course, estimatedHours);
                    // Load total minutes worked from time_entries table
                    double totalMinutes = getTotalMinutesWorked(id, connection);
                    assignment.addMinutes(totalMinutes);

                    assignmentsList.add(assignment);
                }
            }
        }

        return assignmentsList;
    }

    public int addCourse(Course course) {
        String query = "INSERT INTO courses(name) VALUES(?);";

        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, course.getName());
            int affectedRows = preparedStatement.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getInt(1);
                    }
                }
            }
        } catch(SQLException e) {
            e.printStackTrace();
        }

        return -1;
    }

    public boolean deleteCourse(int id) {
        String query = "DELETE FROM courses WHERE id = ?;";

        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, id);
            preparedStatement.executeUpdate();
            return true;
        } catch(SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Series> getSeries() {
        String query = "SELECT * FROM series;";
        List<Series> seriesList = new ArrayList<>();

        try (Connection connection = DriverManager.getConnection(url);
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)) {
            while (resultSet.next()) {
                String name = resultSet.getString("name");
                int id = resultSet.getInt("id");
                Course course = getShallowCourseById(resultSet.getInt("course_id"), connection);
                int late_date = resultSet.getInt("late_days");

                Series series = new Series(name, id, course, late_date);
                series.setAssignments(getAssignmentsBySeriesId(series, course, connection));

                seriesList.add(series);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return seriesList;
    }

    public Series getSeriesById(int id) {
        try (Connection connection = DriverManager.getConnection(url)) {
            return getSeriesById(id, connection);
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    private Series getSeriesById(int id, Connection connection) throws SQLException {
        String query = "SELECT * FROM series WHERE id = ?;";

        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, id);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    String name = resultSet.getString("name");
                    Course course = getShallowCourseById(resultSet.getInt("course_id"), connection);
                    int late_days = resultSet.getInt("late_days");

                    Series series = new Series(name, id, course, late_days);
                    series.setAssignments(getAssignmentsBySeriesId(series, course, connection));

                    return series;
                }
            }
        }

        return null;
    }

    private Series getShallowSeriesById(int id, Connection connection) throws SQLException {
        String query = "SELECT * FROM series WHERE id = ?;";

        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, id);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    String name = resultSet.getString("name");
                    Course course = getShallowCourseById(resultSet.getInt("course_id"), connection);
                    int late_days = resultSet.getInt("late_days");

                    return new Series(name, id, course, late_days);
                }
            }
        }

        return null;
    }

    private List<Assignment> getAssignmentsBySeriesId(Series series, Course course, Connection connection) throws SQLException {
        String query = "SELECT * FROM assignments WHERE series_id = ?;";
        List<Assignment> assignmentsList = new ArrayList<>();

        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, series.getId());

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    String name = resultSet.getString("name");
                    int id = resultSet.getInt("id");
                    String startDate = resultSet.getString("start_date");
                    String endDate = resultSet.getString("end_date");
                    String lateDate = resultSet.getString("late_date");
                    boolean isDone = resultSet.getInt("is_done") == 1;
                    int estimatedHours = resultSet.getInt("estimated_hours");

                    Assignment assignment = new Assignment(name, id, startDate, endDate, lateDate, isDone, series, course, estimatedHours);
                    // Load total minutes worked from time_entries table
                    double totalMinutes = getTotalMinutesWorked(id, connection);
                    assignment.addMinutes(totalMinutes);

                    assignmentsList.add(assignment);
                }
            }
        }

        return assignmentsList;
    }

    public int addSeries(Series series, int courseId) {
        String query = "INSERT INTO series(name, course_id, late_days) VALUES(?, ?, ?);";

        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, series.getName());
            preparedStatement.setInt(2, courseId);
            preparedStatement.setInt(3, series.getLateDays());
            int affectedRows = preparedStatement.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getInt(1);
                    }
                }
            }
        } catch(SQLException e) {
            e.printStackTrace();
        }

        return -1;
    }
    
    public boolean deleteSeries(int id) {
        String query = "DELETE FROM series WHERE id = ?;";

        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, id);
            preparedStatement.executeUpdate();
            return true;
        } catch(SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Assignment> getAssignments() {
        String query = "SELECT * FROM assignments;";
        List<Assignment> assignments = new ArrayList<>();

        try (Connection connection = DriverManager.getConnection(url);
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)) {
            while (resultSet.next()) {
                String name = resultSet.getString("name");
                int id = resultSet.getInt("id");
                String startDate = resultSet.getString("start_date");
                String endDate = resultSet.getString("end_date");
                String lateDate = resultSet.getString("late_date");
                boolean isDone = resultSet.getInt("is_done") == 1;
                int estimatedHours = resultSet.getInt("estimated_hours");
                int seriesId = resultSet.getInt("series_id");
                Series series = (!resultSet.wasNull()) ? getShallowSeriesById(seriesId, connection) : null;
                Course course = getShallowCourseById(resultSet.getInt("course_id"), connection);

                Assignment assignment = new Assignment(name, id, startDate, endDate, lateDate, isDone, series, course, estimatedHours);
                // Load total minutes worked from time_entries table
                double totalMinutes = getTotalMinutesWorked(id, connection);
                assignment.addMinutes(totalMinutes);

                assignments.add(assignment);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return assignments;
    }

    public Assignment getAssignmentById(int id) {
        String query = "SELECT * FROM assignments WHERE id = ?;";

        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, id);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    String name = resultSet.getString("name");
                    String startDate = resultSet.getString("start_date");
                    String endDate = resultSet.getString("end_date");
                    String lateDate = resultSet.getString("late_date");
                    boolean isDone = resultSet.getInt("is_done") == 1;
                    int estimatedHours = resultSet.getInt("estimated_hours");
                    int seriesId = resultSet.getInt("series_id");
                    Series series = (!resultSet.wasNull()) ? getShallowSeriesById(seriesId, connection) : null;
                    Course course = getShallowCourseById(resultSet.getInt("course_id"), connection);

                    Assignment assignment = new Assignment(name, id, startDate, endDate, lateDate, isDone, series, course, estimatedHours);
                    // Load total minutes worked from time_entries table
                    double totalMinutes = getTotalMinutesWorked(id, connection);
                    assignment.addMinutes(totalMinutes);

                    return assignment;
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public int addAssignment(Assignment assignment, Integer seriesId, int courseId) {
        System.out.println("DEBUG: addAssignment called with: " + assignment.getName() + ", seriesId=" + seriesId + ", courseId=" + courseId);

        String query = "INSERT INTO assignments(name, start_date, end_date, late_date, is_done, estimated_hours, series_id, course_id) VALUES(?, ?, ?, ?, ?, ?, ?, ?);";

        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, assignment.getName());
            preparedStatement.setString(2, assignment.getStartDate());
            preparedStatement.setString(3, assignment.getEndDate());

            String lateDate = assignment.getLateDate();

            if (lateDate != null) {
                preparedStatement.setString(4, lateDate);
            } else {
                preparedStatement.setNull(4, Types.VARCHAR);
            }

            preparedStatement.setInt(5, assignment.isDone() ? 1 : 0);

            preparedStatement.setInt(6, assignment.getEstimatedHours());

            if (seriesId != null) {
                preparedStatement.setInt(7, seriesId);
            } else {
                preparedStatement.setNull(7, Types.INTEGER);
            }

            preparedStatement.setInt(8, courseId);
            int affectedRows = preparedStatement.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int id = generatedKeys.getInt(1);
                        System.out.println("DEBUG: Assignment inserted successfully with ID: " + id);
                        return id;
                    }
                }
            }
            System.out.println("DEBUG: No rows affected or no generated keys");
        } catch(SQLException e) {
            System.out.println("DEBUG: SQLException in addAssignment: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("DEBUG: addAssignment returning -1 (failure)");
        return -1;
    }


    
    public void updateAssignmentDoneStatus(int id, boolean isDone) {
        String query = "UPDATE assignments SET is_done = ? WHERE id = ?;";

        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, isDone ? 1 : 0);
            preparedStatement.setInt(2, id);


            preparedStatement.executeUpdate();
        } catch(SQLException e) {
            e.printStackTrace();
        }
    }

    public boolean deleteAssignment(int id) {
        String query = "DELETE FROM assignments WHERE id = ?;";

        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, id);
            preparedStatement.executeUpdate();
            return true;
        } catch(SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Initialize weekly hours to a default of zero
    private void addWeeklyHours() {
        String query = "INSERT INTO study_time(weekly_hours) VALUES(?);";

        try (Connection connection = DriverManager.getConnection(url); 
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, 0);
            preparedStatement.executeUpdate();
        } catch(SQLException e) {
            e.printStackTrace();
        }
    }

    public int getWeeklyHours() {
        String query = "SELECT * FROM study_time;";
        List<Integer> hoursList = new ArrayList<>();

        try (Connection connection = DriverManager.getConnection(url); 
             Statement statement = connection.createStatement(); 
             ResultSet resultSet = statement.executeQuery(query)) {
            while (resultSet.next()) {
                int id = resultSet.getInt("weekly_hours");
                hoursList.add(id);
            }
            return hoursList.get(0); // only entry so return index 0 by default
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public void setWeeklyHours(int hours) {
        String query = "UPDATE study_time SET weekly_hours = ?;";

        try (Connection connection = DriverManager.getConnection(url); 
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, hours);
            preparedStatement.executeUpdate();
        } catch(SQLException e) {
            e.printStackTrace();
        }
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
                        Assignment assignment = getAssignmentById(assignmentId);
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
                Assignment assignment = getAssignmentById(assignmentId);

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

    public double getTotalMinutesByCourse(int courseId) {
      String query = "SELECT SUM(te.duration_mins) FROM time_entries te " +
                     "JOIN assignments a ON te.assignment_id = a.id " +
                     "WHERE a.course_id = ?;";

      try (Connection connection = DriverManager.getConnection(url);
           PreparedStatement preparedStatement = connection.prepareStatement(query)) {
          preparedStatement.setInt(1, courseId);

          try (ResultSet resultSet = preparedStatement.executeQuery()) {
              if (resultSet.next()) {
                  double total = resultSet.getDouble(1);

                  if (resultSet.wasNull()) {
                      return 0.0;
                  }

                  return total;
              }
          }
      } catch (SQLException e) {
          e.printStackTrace();
      }

      return 0.0;
  }

  // Private helper to get total minutes with existing connection (more efficient)
  private double getTotalMinutesWorked(int assignmentId, Connection connection) throws SQLException {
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

  public double getTotalMinutesByAssignment(int assignmentId) {
      String query = "SELECT SUM(duration_mins) FROM time_entries WHERE assignment_id = ?;";

      try (Connection connection = DriverManager.getConnection(url);
           PreparedStatement preparedStatement = connection.prepareStatement(query)) {
          preparedStatement.setInt(1, assignmentId);

          try (ResultSet resultSet = preparedStatement.executeQuery()) {
              if (resultSet.next()) {
                  double total = resultSet.getDouble(1);

                  if (resultSet.wasNull()) {
                      return 0.0;
                  }

                  return total;
              }
          }
      } catch (SQLException e) {
          e.printStackTrace();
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
            String startTime = timeEntry.getStartTime();
            if (startTime != null) {
                preparedStatement.setString(5, startTime);
            } else {
                preparedStatement.setNull(5, Types.VARCHAR);
            }
            String endTime = timeEntry.getEndTime();
            if (endTime != null) {
                preparedStatement.setString(6, endTime);
            } else {
                preparedStatement.setNull(6, Types.VARCHAR);
            }
            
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

    public void clearDatabase() {
        String deleteAssignments = "DELETE FROM assignments;";
        String deleteSeries = "DELETE FROM series;";
        String deleteCourses = "DELETE FROM courses;";
        String deleteTimeEntries = "DELETE FROM time_entries";
        String resetSequences = "DELETE FROM sqlite_sequence;";
    
        try (Connection connection = DriverManager.getConnection(url);
             Statement statement = connection.createStatement()) {
            statement.execute(deleteAssignments);
            statement.execute(deleteSeries);
            statement.execute(deleteCourses);
            statement.execute(deleteTimeEntries); // cascade probably takes care of removing this table, but still keeping it for now
            statement.execute(resetSequences);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    
}

