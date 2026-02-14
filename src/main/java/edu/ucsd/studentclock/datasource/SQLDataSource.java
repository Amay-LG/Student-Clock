package edu.ucsd.studentclock.datasource;

import edu.ucsd.studentclock.model.TimeEntry;
import edu.ucsd.studentclock.model.Course;
import edu.ucsd.studentclock.model.Series;
import edu.ucsd.studentclock.model.Assignment;
import java.sql.*;
import java.util.List;
import java.util.ArrayList;

public class SQLDataSource {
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
                                     + "FOREIGN KEY(course_id) REFERENCES courses(id) ON DELETE CASCADE, "
                                     + "UNIQUE(name, course_id)"
                                 + ");";
        
        String createAssignmentsTable = "CREATE TABLE IF NOT EXISTS assignments ("
                                          + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                                          + "name TEXT NOT NULL, "
                                          + "start_date TEXT NOT NULL, "
                                          + "end_date TEXT NOT NULL, "
                                          + "late_date TEXT, "
                                          + "series_id INTEGER, "
                                          + "course_id INTEGER NOT NULL, "
                                          + "FOREIGN KEY(course_id) REFERENCES courses(id) ON DELETE CASCADE, "
                                          + "FOREIGN KEY(series_id) REFERENCES series(id) ON DELETE CASCADE, "
                                          + "UNIQUE(name, course_id)"
                                      + ");";

        // NOTE: startDate and endDate are nullable to accomodate manual time entries
        String createTimeEntriesTable = "CREATE TABLE IF NOT EXISTS time_entries ("
                                          + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                                          + "assignment_id INTEGER NOT NULL, "
                                          + "duration_mins REAL NOT NULL, "
                                          + "created_at TEXT NOT NULL, "
                                          + "is_manual INTEGER NOT NULL, "
                                          + "start_time TEXT, "
                                          + "end_time TEXT, "
                                          + "FOREIGN KEY(assignment_id) REFERENCES assignments(id) ON DELETE CASCADE"
                                      + ");";
                                      
     
        try (Connection connection = DriverManager.getConnection(url);
             Statement statement = connection.createStatement()) {
            statement.execute(createCoursesTable);
            statement.execute(createSeriesTable);
            statement.execute(createAssignmentsTable);
            statement.execute(createTimeEntriesTable);
        } catch (SQLException e) {
            e.printStackTrace();
        }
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
                List<Assignment> assignments = getAssignmentsByCourse(course, connection);
                System.out.println("DEBUG: getAssignmentsByCourse for " + course.getName() + " returned " + assignments.size() + " assignments");
                course.setAssignments(assignments);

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

                    Series series = new Series(name, id, course);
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

                    int seriesId = resultSet.getInt("series_id");

                    // Look up the series object if series_id is not null
                    Series series = null;
                    if (!resultSet.wasNull()) {
                        series = getSeriesById(seriesId);
                    }

                    Assignment assignment = new Assignment(name, id, startDate, endDate, lateDate, series, course);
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

    public void deleteCourse(int id) {
        String query = "DELETE FROM courses WHERE id = ?;";

        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, id);
            preparedStatement.executeUpdate();
        } catch(SQLException e) {
            e.printStackTrace();
        }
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

                Series series = new Series(name, id, course);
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

                    Series series = new Series(name, id, course);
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

                    return new Series(name, id, course);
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

                    Assignment assignment = new Assignment(name, id, startDate, endDate, lateDate, series, course);
                    assignmentsList.add(assignment);
                }
            }
        }

        return assignmentsList;
    }

    public int addSeries(Series series, int courseId) {

        String query = "INSERT INTO series(name, course_id) VALUES(?, ?);";

        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, series.getName());
            preparedStatement.setInt(2, courseId);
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
    
    public void deleteSeries(int id) {
        String query = "DELETE FROM series WHERE id = ?;";

        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, id);
            preparedStatement.executeUpdate();
        } catch(SQLException e) {
            e.printStackTrace();
        }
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
                int seriesId = resultSet.getInt("series_id");
                Series series = (!resultSet.wasNull()) ? getShallowSeriesById(seriesId, connection) : null;
                Course course = getShallowCourseById(resultSet.getInt("course_id"), connection);

                Assignment assignment = new Assignment(name, id, startDate, endDate, lateDate, series, course);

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
                    int seriesId = resultSet.getInt("series_id");
                    Series series = (!resultSet.wasNull()) ? getShallowSeriesById(seriesId, connection) : null;
                    Course course = getShallowCourseById(resultSet.getInt("course_id"), connection);

                    return new Assignment(name, id, startDate, endDate, lateDate, series, course);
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
        String query = "INSERT INTO assignments(name, start_date, end_date, late_date, series_id, course_id) VALUES(?, ?, ?, ?, ?, ?);";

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

            if (seriesId != null) {
                preparedStatement.setInt(5, seriesId);
            } else {
                preparedStatement.setNull(5, Types.INTEGER);
            }

            preparedStatement.setInt(6, courseId);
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

    public void deleteAssignment(int id) {
        String query = "DELETE FROM assignments WHERE id = ?;";

        try (Connection connection = DriverManager.getConnection(url);
            PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, id);
            preparedStatement.executeUpdate();
        } catch(SQLException e) {
            e.printStackTrace();
        }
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
