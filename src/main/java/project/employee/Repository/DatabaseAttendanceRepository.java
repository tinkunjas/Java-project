package project.employee.Repository;

import project.employee.database.DatabaseManager;
import project.employee.model.Attendance;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository class for managing attendance data in the database.
 * This class provides CRUD operations for attendance records, including
 * tracking employee work hours, attendance types, and daily attendance information.
 * 
 * <p>The repository handles all database interactions related to employee attendance,
 * including recording daily work hours, managing attendance types (present, absent, etc.),
 * and providing attendance history for reporting purposes.</p>
 */
public class DatabaseAttendanceRepository {
    
    /**
     * Retrieves all attendance records from the database.
     * Returns a complete list of all attendance entries with employee information,
     * dates, hours worked, and attendance types.
     * 
     * @return a list of all Attendance objects in the database
     */
    public List<Attendance> getAllAttendance() {
        List<Attendance> list = new ArrayList<>();
        String query = "SELECT ID, EMPLOYEE_ID, DATE, HOURS, TYPE FROM ATTENDANCE";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Attendance att = new Attendance(
                    rs.getLong("ID"),
                    rs.getLong("EMPLOYEE_ID"),
                    rs.getDate("DATE").toLocalDate(),
                    rs.getDouble("HOURS"),
                    rs.getString("TYPE")
                );
                String typeStr = rs.getString("TYPE");
                if (typeStr != null && !typeStr.isEmpty()) {
                    att.setType(typeStr);
                } else {
                    att.setType("PRESENT");
                }
                list.add(att);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    /**
     * Adds a new attendance record to the database.
     * Records an employee's attendance for a specific date with hours worked
     * and attendance type.
     * 
     * @param att the Attendance object to add to the database
     */
    public void addAttendance(Attendance att) {
        String query = "INSERT INTO ATTENDANCE (EMPLOYEE_ID, DATE, HOURS, TYPE) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setLong(1, att.getEmployeeId());
            ps.setDate(2, Date.valueOf(att.getDate()));
            ps.setDouble(3, att.getHours());
            ps.setString(4, att.getType());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Updates an existing attendance record in the database.
     * Modifies all attendance fields except the ID, which is used to identify the record.
     * 
     * @param att the Attendance object containing updated information
     */
    public void updateAttendance(Attendance att) {
        String query = "UPDATE ATTENDANCE SET EMPLOYEE_ID=?, DATE=?, HOURS=?, TYPE=? WHERE ID=?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setLong(1, att.getEmployeeId());
            ps.setDate(2, Date.valueOf(att.getDate()));
            ps.setDouble(3, att.getHours());
            ps.setString(4, att.getType());
            ps.setLong(5, att.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Deletes an attendance record from the database by its ID.
     * Removes the attendance record completely from the database.
     * 
     * @param id the ID of the attendance record to delete
     */
    public void deleteAttendance(long id) {
        String query = "DELETE FROM ATTENDANCE WHERE ID=?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
} 