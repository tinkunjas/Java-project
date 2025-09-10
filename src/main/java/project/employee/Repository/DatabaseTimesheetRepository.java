package project.employee.Repository;

import project.employee.database.DatabaseManager;
import project.employee.model.Timesheet;
import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.List;
import java.sql.*;

/**
 * Repository class for managing timesheet data in the database.
 * This class provides CRUD operations for timesheet entities, including
 * adding, retrieving, updating, and deleting timesheet records.
 * 
 * <p>The repository handles database operations related to employee work hours,
 * including loading timesheet data from attendance records and managing
 * weekly timesheet information.</p>
 */
public class DatabaseTimesheetRepository {
    
    /**
     * Adds a new timesheet record to the database.
     * Inserts employee work hours for a specific week.
     * 
     * @param timesheet the Timesheet object to add to the database
     * @throws SQLException if a database access error occurs
     */
    public void addTimesheet(Timesheet timesheet) throws SQLException {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "INSERT INTO timesheet (employee_id, week_number, total_hours) VALUES (?, ?, ?)")
        ) {
            ps.setLong(1, timesheet.getEmployeeId());
            ps.setInt(2, timesheet.getWeekNumber());
            ps.setInt(3, timesheet.getTotalHours());
            ps.executeUpdate();
        }
    }

    /**
     * Retrieves recent timesheet records with employee information.
     * Returns a limited number of the most recent timesheet entries
     * ordered by week number in descending order.
     * 
     * @param limit the maximum number of timesheet records to retrieve
     * @return a list of recent Timesheet objects with employee names
     * @throws SQLException if a database access error occurs
     */
    public List<Timesheet> getRecentTimesheets(int limit) throws SQLException {
        List<Timesheet> timesheets = new ArrayList<>();
        String query = "SELECT t.*, e.FIRSTNAME, e.LASTNAME FROM TIMESHEET t " +
                       "JOIN EMPLOYEE e ON t.EMPLOYEE_ID = e.ID " +
                       "ORDER BY t.WEEK_NUMBER DESC LIMIT ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Timesheet ts = new Timesheet();
                ts.setId(rs.getLong("ID"));
                ts.setEmployeeId(rs.getLong("EMPLOYEE_ID"));
                ts.setEmployeeName(rs.getString("FIRSTNAME") + " " + rs.getString("LASTNAME"));
                ts.setWeekNumber(rs.getInt("WEEK_NUMBER"));
                ts.setTotalHours(rs.getInt("TOTAL_HOURS"));
                timesheets.add(ts);
            }
        }
        return timesheets;
    }

    /**
     * Loads timesheet data for a specific employee from attendance records.
     * Aggregates daily attendance records into weekly timesheet information.
     * 
     * @param employeeId the ID of the employee to load timesheet data for
     * @return a Timesheet object containing the employee's work hours data
     */
    public Timesheet loadTimesheetForEmployee(Long employeeId) {
        Timesheet timesheet = new Timesheet();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT date, hours FROM attendance WHERE employee_id = ?")) {
            ps.setLong(1, employeeId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                LocalDate date = rs.getDate("date").toLocalDate();
                Integer hours = rs.getInt("hours");
                int weekNumber = date.get(WeekFields.ISO.weekOfWeekBasedYear());
                timesheet.addHours(employeeId, date, hours);
                timesheet.setWeekNumber(weekNumber);
                timesheet.setEmployeeId(employeeId);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return timesheet;
    }
} 