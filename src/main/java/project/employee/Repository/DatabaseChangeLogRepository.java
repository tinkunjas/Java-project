package project.employee.Repository;

import project.employee.database.DatabaseManager;
import project.employee.model.ChangeLog;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository class for managing change log data in the database.
 * This class provides operations for tracking and recording system changes,
 * including audit trails and change history for data modifications.
 * 
 * <p>The repository handles database operations related to change logging,
 * including recording field changes, entity modifications, and user actions
 * for audit and compliance purposes.</p>
 */
public class DatabaseChangeLogRepository {
    
    /**
     * Retrieves all change log records from the database.
     * Returns a complete list of all change log entries with entity information,
     * field changes, old and new values, and change timestamps.
     * 
     * @return a list of all ChangeLog objects in the database
     */
    public List<ChangeLog> getAllChangeLogs() {
        List<ChangeLog> list = new ArrayList<>();
        String query = "SELECT ID, ENTITY, FIELD, OLD_VALUE, NEW_VALUE, ROLE, CHANGED_AT FROM CHANGELOG";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ChangeLog log = new ChangeLog(
                    rs.getLong("ID"),
                    rs.getString("ENTITY"),
                    rs.getString("FIELD"),
                    rs.getString("OLD_VALUE"),
                    rs.getString("NEW_VALUE"),
                    rs.getString("ROLE"),
                    rs.getTimestamp("CHANGED_AT").toLocalDateTime()
                );
                list.add(log);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    /**
     * Adds a new change log record to the database.
     * Records a change event with entity information, field modifications,
     * old and new values, user role, and timestamp.
     * 
     * @param log the ChangeLog object to add to the database
     */
    public void addChangeLog(ChangeLog log) {
        String query = "INSERT INTO CHANGELOG (ENTITY, FIELD, OLD_VALUE, NEW_VALUE, ROLE, CHANGED_AT) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, log.getEntity());
            ps.setString(2, log.getField());
            ps.setString(3, log.getOldValue());
            ps.setString(4, log.getNewValue());
            ps.setString(5, log.getRole().name());
            ps.setTimestamp(6, Timestamp.valueOf(log.getChangedAt()));
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
} 