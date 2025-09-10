package project.employee.controllers;

import project.employee.model.Employee;
import project.employee.model.Attendance;
import project.employee.Repository.DatabaseAttendanceRepository;
import project.employee.Repository.DatabaseEmployeeRepository;
import project.employee.generics.DataContainer;
import project.employee.exeptions.DatabaseConnectionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Contains business logic for attendance operations.
 * Separates business logic from UI controller for better code organization.
 */
public class AttendanceBusinessLogic {
    
    private static final Logger logger = LoggerFactory.getLogger(AttendanceBusinessLogic.class);
    private final DatabaseAttendanceRepository attendanceRepository = new DatabaseAttendanceRepository();
    private final DatabaseEmployeeRepository employeeRepository = new DatabaseEmployeeRepository();
    
    /**
     * Retrieves all attendance records from the database.
     * 
     * @return list of all attendance records
     */
    public List<Attendance> getAllAttendance() {
        return attendanceRepository.getAllAttendance();
    }
    
    /**
     * Adds a new attendance record to the database.
     * 
     * @param attendance the attendance record to add
     */
    public void addAttendance(Attendance attendance) {
        attendanceRepository.addAttendance(attendance);
    }
    
    /**
     * Updates an existing attendance record in the database.
     * 
     * @param attendance the attendance record to update
     */
    public void updateAttendance(Attendance attendance) {
        attendanceRepository.updateAttendance(attendance);
    }
    
    /**
     * Deletes an attendance record from the database.
     * 
     * @param attendanceId the ID of the attendance record to delete
     */
    public void deleteAttendance(Long attendanceId) {
        attendanceRepository.deleteAttendance(attendanceId);
    }
    
    /**
     * Retrieves the full name of an employee by their ID.
     * 
     * @param employeeId the ID of the employee
     * @return the full name of the employee or "Unknown employee" if not found
     */
    public String getEmployeeName(Long employeeId) {
        try {
            List<Employee> employees = employeeRepository.getAllEmployees();
            return employees.stream()
                .filter(emp -> emp.getId() == employeeId)
                .findFirst()
                .map(emp -> String.format("%s %s", emp.getFirstName(), emp.getLastName()))
                .orElse("Unknown employee");
        } catch (DatabaseConnectionException e) {
            logger.error("Database connection error getting employee name", e);
            return "Database error";
        } catch (Exception e) {
            logger.error("Error getting employee name", e);
            return "Loading error";
        }
    }
    
    /**
     * Filters attendance records using a DataContainer.
     * 
     * @param container the data container with attendance records
     * @param filter the filter predicate
     * @return filtered list of attendance records
     */
    public List<Attendance> filterAttendance(DataContainer<Attendance> container, 
                                           java.util.function.Predicate<Attendance> filter) {
        return container.filter(filter);
    }
    
    /**
     * Updates the timesheet record for an employee based on attendance data.
     * Calculates total hours for the week and updates or creates timesheet entry.
     * 
     * @param employeeId the ID of the employee
     * @param date the date of the attendance record
     */
    public void updateTimesheetFromAttendance(long employeeId, LocalDate date) {
        try (Connection conn = project.employee.database.DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT SUM(HOURS) as total_hours FROM ATTENDANCE WHERE EMPLOYEE_ID = ? AND WEEK(DATE) = ?")) {
            
            int weekNumber = date.get(java.time.temporal.WeekFields.ISO.weekOfWeekBasedYear());
            ps.setLong(1, employeeId);
            ps.setInt(2, weekNumber);
            
            ResultSet rs = ps.executeQuery();
            int totalHours = 0;
            if (rs.next()) {
                totalHours = rs.getInt("total_hours");
            }
            
            updateTimesheetRecord(conn, employeeId, weekNumber, totalHours);
            
        } catch (Exception e) {
            logger.error("Error updating timesheet from attendance: {}", e.getMessage());
        }
    }
    
    /**
     * Updates or creates a timesheet record in the database.
     * 
     * @param conn the database connection
     * @param employeeId the ID of the employee
     * @param weekNumber the week number
     * @param totalHours the total hours for the week
     * @throws Exception if database operation fails
     */
    private void updateTimesheetRecord(Connection conn, long employeeId, int weekNumber, int totalHours) throws SQLException {
        try (PreparedStatement check = conn.prepareStatement("SELECT ID FROM TIMESHEET WHERE EMPLOYEE_ID = ? AND WEEK_NUMBER = ?")) {
            check.setLong(1, employeeId);
            check.setInt(2, weekNumber);
            
            try (ResultSet checkRs = check.executeQuery()) {
                if (checkRs.next()) {
                    long timesheetId = checkRs.getLong("ID");
                    try (PreparedStatement upd = conn.prepareStatement("UPDATE TIMESHEET SET TOTAL_HOURS = ? WHERE ID = ?")) {
                        upd.setInt(1, totalHours);
                        upd.setLong(2, timesheetId);
                        upd.executeUpdate();
                    }
                } else {
                    try (PreparedStatement ins = conn.prepareStatement("INSERT INTO TIMESHEET (EMPLOYEE_ID, WEEK_NUMBER, TOTAL_HOURS) VALUES (?, ?, ?)")) {
                        ins.setLong(1, employeeId);
                        ins.setInt(2, weekNumber);
                        ins.setInt(3, totalHours);
                        ins.executeUpdate();
                    }
                }
            }
        }
    }
}
