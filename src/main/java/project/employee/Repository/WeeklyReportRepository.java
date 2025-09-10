package project.employee.Repository;

import project.employee.database.DatabaseManager;
import project.employee.model.Employee;
import project.employee.model.WeeklyReportData;
import project.employee.exeptions.DatabaseConnectionException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Repository class for managing weekly report data and operations.
 * This class provides methods to retrieve, generate, and manage weekly reports
 * for employees, including timesheet submission tracking and report data aggregation.
 * 
 * <p>The repository handles database operations related to weekly reports,
 * including retrieving available weeks, generating report data with salary calculations,
 * and managing timesheet submission status.</p>
 */
public class WeeklyReportRepository {
    
    private static final Logger logger = LoggerFactory.getLogger(WeeklyReportRepository.class);

    /**
     * Retrieves all available weeks from the timesheet database.
     * Returns a list of week identifiers in descending order (most recent first).
     * 
     * @return a list of available week identifiers (e.g., "Tjedan 1", "Tjedan 2")
     * @throws SQLException if a database access error occurs
     */
    public List<String> getAvailableWeeks() throws SQLException {
        List<String> weeks = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT DISTINCT WEEK_NUMBER as week_num FROM TIMESHEET ORDER BY week_num DESC"
             )) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int weekNum = rs.getInt("week_num");
                weeks.add("Tjedan " + weekNum);
            }
        }
        return weeks;
    }

    /**
     * Generates weekly report data for a specific week.
     * Retrieves employee information, calculates hours, overtime, and salary,
     * and checks timesheet submission status for all employees.
     * 
     * @param week the week identifier (e.g., "Tjedan 1")
     * @return a list of WeeklyReportData objects containing report information for all employees
     * @throws SQLException if a database access error occurs
     */
    public List<WeeklyReportData> getWeeklyReportData(String week) throws SQLException {
        List<WeeklyReportData> reportData = new ArrayList<>();
        int weekNumber = Integer.parseInt(week.replace("Tjedan ", ""));
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT e.ID, e.FIRSTNAME, e.LASTNAME, t.WEEK_NUMBER, t.TOTAL_HOURS " +
                 "FROM EMPLOYEE e " +
                 "LEFT JOIN TIMESHEET t ON e.ID = t.EMPLOYEE_ID AND t.WEEK_NUMBER = ?"
             )) {
            ps.setInt(1, weekNumber);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String employeeName = rs.getString("FIRSTNAME") + " " + rs.getString("LASTNAME");
                Double totalHours = (double) rs.getInt("TOTAL_HOURS");
                if (rs.wasNull()) totalHours = (double) 0;
                Double overtimeHours = (double) Math.max(totalHours - 40, 0);
                double salary = project.employee.model.SimpleOvertimeCalculator.calculatePayWithPaid(totalHours, overtimeHours);
                String status = checkTimesheetSubmission(conn, rs.getLong("ID"), weekNumber);
                WeeklyReportData data = new WeeklyReportData(employeeName, week, totalHours, overtimeHours, salary, status, rs.getLong("ID"));
                reportData.add(data);
            }
        }
        return reportData;
    }
    
    /**
     * Checks if a timesheet has been submitted for a specific employee and week.
     * 
     * @param conn the database connection to use
     * @param employeeId the ID of the employee to check
     * @param weekNumber the week number to check
     * @return "Predano" if timesheet is submitted, "Nije predano" otherwise
     * @throws SQLException if a database access error occurs
     */
    private String checkTimesheetSubmission(Connection conn, long employeeId, int weekNumber) throws SQLException {
        String status = "Nije predano";
        try (PreparedStatement ps2 = conn.prepareStatement(
                "SELECT 1 FROM timesheet_submission WHERE employee_id = ? AND week_number = ?")) {
            ps2.setLong(1, employeeId);
            ps2.setInt(2, weekNumber);
            ResultSet rs2 = ps2.executeQuery();
            if (rs2.next()) {
                status = "Predano";
            }
        }
        return status;
    }

    /**
     * Submits a timesheet for a specific employee and week.
     * Records the submission timestamp in the database.
     * 
     * @param employeeId the ID of the employee submitting the timesheet
     * @param week the week identifier (e.g., "Tjedan 1")
     * @throws SQLException if a database access error occurs
     */
    public void submitTimesheet(long employeeId, String week) throws SQLException {
        int weekNumber = Integer.parseInt(week.replace("Tjedan ", ""));
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "INSERT INTO timesheet_submission (employee_id, week_number, submitted_at) VALUES (?, ?, CURRENT_TIMESTAMP)"
             )) {
            ps.setLong(1, employeeId);
            ps.setInt(2, weekNumber);
            ps.executeUpdate();
        }
    }

    /**
     * Submits timesheets for all employees for a specific week.
     * This is typically used for bulk submission operations.
     * 
     * @param week the week identifier (e.g., "Tjedan 1")
     * @return the number of successfully submitted timesheets
     * @throws SQLException if a database access error occurs
     */
    public int submitAllTimesheets(String week) throws SQLException, DatabaseConnectionException {
        int weekNumber = Integer.parseInt(week.replace("Tjedan ", ""));
        DatabaseEmployeeRepository employeeRepository = new DatabaseEmployeeRepository();
        List<Employee> employees = employeeRepository.getAllEmployees();
        int submittedCount = 0;
        for (Employee emp : employees) {
            try {
                submitTimesheet(emp.getId(), week);
                submittedCount++;
            } catch (SQLException e) {
                logger.error("Failed to submit timesheet for employee {}: {}", emp.getId(), e.getMessage());
            }
        }
        return submittedCount;
    }
} 