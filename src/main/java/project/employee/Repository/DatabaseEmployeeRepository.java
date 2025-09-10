package project.employee.Repository;

import project.employee.database.DatabaseManager;
import project.employee.model.Employee;
import project.employee.exeptions.DatabaseConnectionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * Repository class for managing employee data in the database.
 * This class provides CRUD (Create, Read, Update, Delete) operations
 * for employee entities, including authentication and role management.
 * 
 * <p>The repository handles all database interactions related to employees,
 * including retrieving all employees, adding new employees, updating existing ones,
 * and managing employee IDs and roles.</p>
 */
public class DatabaseEmployeeRepository {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseEmployeeRepository.class);

    /**
     * Retrieves all employees from the database.
     * Returns a list of all employee records with their complete information.
     * 
     * @return a list of all Employee objects in the database
     * @throws DatabaseConnectionException if database connection fails
     */
    public List<Employee> getAllEmployees() throws DatabaseConnectionException {
        List<Employee> employees = new ArrayList<>();
        String query = "SELECT ID, FIRSTNAME, LASTNAME, USERNAME, PASSWORD, ROLE FROM EMPLOYEE";
        try (java.sql.Connection conn = DatabaseManager.getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(query);
             java.sql.ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Employee emp = createEmployeeFromResultSet(rs);
                employees.add(emp);
            }
        } catch (java.sql.SQLException e) {
            throw new DatabaseConnectionException("Failed to retrieve employees from database: " + e.getMessage(), e);
        }
        return employees;
    }
    
    /**
     * Creates an Employee object from a database ResultSet.
     * Maps database fields to Employee object properties and handles role conversion.
     * 
     * @param rs the ResultSet containing employee data
     * @return a populated Employee object
     * @throws java.sql.SQLException if a database access error occurs
     */
    private Employee createEmployeeFromResultSet(java.sql.ResultSet rs) throws java.sql.SQLException {
        Employee emp = new Employee(
            rs.getLong("ID"),
            rs.getString("FIRSTNAME"),
            rs.getString("LASTNAME"),
            rs.getString("USERNAME"),
            rs.getString("PASSWORD")
        );
        String roleStr = rs.getString("ROLE");
        if (roleStr != null && !roleStr.isEmpty()) {
            try {
                emp.setRole(project.employee.enums.Role.valueOf(roleStr));
            } catch (IllegalArgumentException e) {
                emp.setRole(project.employee.enums.Role.USER);
            }
        }
        return emp;
    }

    /**
     * Generates the next available employee ID.
     * Finds the maximum ID in the database and returns the next sequential ID.
     * 
     * @return the next available employee ID, or 1 if no employees exist
     */
    public long getNextEmployeeId() {
        String query = "SELECT MAX(ID) FROM EMPLOYEE";
        try (java.sql.Connection conn = DatabaseManager.getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(query);
             java.sql.ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                long maxId = rs.getLong(1);
                return maxId + 1;
            }
        } catch (java.sql.SQLException e) {
            logger.error("Error getting next employee ID: {}", e.getMessage());
        }
        return 1L;
    }

    /**
     * Adds a new employee to the database.
     * Inserts a complete employee record with all required fields.
     * 
     * @param emp the Employee object to add to the database
     */
    public void addEmployee(Employee emp) {
        String query = "INSERT INTO EMPLOYEE (ID, FIRSTNAME, LASTNAME, USERNAME, PASSWORD, ROLE) VALUES (?, ?, ?, ?, ?, ?)";
        try (java.sql.Connection conn = DatabaseManager.getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setLong(1, emp.getId());
            ps.setString(2, emp.getFirstName());
            ps.setString(3, emp.getLastName());
            ps.setString(4, emp.getUsername());
            ps.setString(5, emp.getPassword());
            ps.setString(6, emp.getRole().name());
            ps.executeUpdate();
        } catch (java.sql.SQLException e) {
            logger.error("Error adding employee: {}", e.getMessage());
        }
    }

    /**
     * Updates an existing employee in the database.
     * Modifies all employee fields except the ID, which is used to identify the record.
     * 
     * @param emp the Employee object containing updated information
     */
    public void updateEmployee(Employee emp) {
        String query = "UPDATE EMPLOYEE SET FIRSTNAME=?, LASTNAME=?, USERNAME=?, PASSWORD=?, ROLE=? WHERE ID=?";
        try (java.sql.Connection conn = DatabaseManager.getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, emp.getFirstName());
            ps.setString(2, emp.getLastName());
            ps.setString(3, emp.getUsername());
            ps.setString(4, emp.getPassword());
            ps.setString(5, emp.getRole().name());
            ps.setLong(6, emp.getId());
            ps.executeUpdate();
        } catch (java.sql.SQLException e) {
            logger.error("Error updating employee: {}", e.getMessage());
        }
    }

    /**
     * Deletes an employee from the database by their ID.
     * Removes the employee record completely from the database.
     * 
     * @param id the ID of the employee to delete
     */
    public void deleteEmployee(long id) {
        String query = "DELETE FROM EMPLOYEE WHERE ID=?";
        try (java.sql.Connection conn = DatabaseManager.getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (java.sql.SQLException e) {
            logger.error("Error deleting employee: {}", e.getMessage());
        }
    }
}
