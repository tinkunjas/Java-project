package project.employee.controllers;

import project.employee.model.Employee;
import project.employee.exeptions.DatabaseConnectionException;
import project.employee.Repository.DatabaseEmployeeRepository;

import java.sql.SQLException;
import java.util.List;

/**
 * Contains business logic for employee operations.
 * Separates business logic from UI controller for better code organization.
 */
public class EmployeeBusinessLogic {
    
    private final DatabaseEmployeeRepository employeeRepository = new DatabaseEmployeeRepository();
    
    /**
     * Retrieves all employees from the database.
     * 
     * @return list of all employees
     * @throws DatabaseConnectionException if database connection fails
     */
    public List<Employee> getAllEmployees() throws DatabaseConnectionException {
        return employeeRepository.getAllEmployees();
    }

    /**
     * Adds a new employee to the database.
     * 
     * @param employee the employee to add
     * @throws SQLException if database operation fails
     */
    public void addEmployee(Employee employee) throws SQLException {
        employeeRepository.addEmployee(employee);
    }
    
    /**
     * Updates an existing employee in the database.
     * 
     * @param employee the employee to update
     * @throws SQLException if database operation fails
     */
    public void updateEmployee(Employee employee) throws SQLException {
        employeeRepository.updateEmployee(employee);
    }
    
    /**
     * Deletes an employee from the database.
     * 
     * @param employeeId the ID of the employee to delete
     * @throws SQLException if database operation fails
     */
    public void deleteEmployee(Long employeeId) throws SQLException {
        employeeRepository.deleteEmployee(employeeId);
    }
    
}
