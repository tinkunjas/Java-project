package project.employee.exeptions;

/**
 * Exception thrown when an employee is not found.
 * Demonstrates custom exception handling for employee lookup operations.
 */
public class EmployeeNotFoundException extends Exception {
    
    private final Long employeeId;
    private final String searchCriteria;
    
    /**
     * Constructor for employee not found exception.
     * 
     * @param message the error message
     * @param employeeId the employee ID that was searched for
     * @param searchCriteria the search criteria used
     */
    public EmployeeNotFoundException(String message, Long employeeId, String searchCriteria) {
        super(message);
        this.employeeId = employeeId;
        this.searchCriteria = searchCriteria;
    }
    
    /**
     * Constructor with cause.
     * 
     * @param message the error message
     * @param cause the cause of the exception
     * @param employeeId the employee ID that was searched for
     * @param searchCriteria the search criteria used
     */
    public EmployeeNotFoundException(String message, Throwable cause, Long employeeId, String searchCriteria) {
        super(message, cause);
        this.employeeId = employeeId;
        this.searchCriteria = searchCriteria;
    }
    
    /**
     * Gets the employee ID that was searched for.
     * 
     * @return the employee ID
     */
    public Long getEmployeeId() {
        return employeeId;
    }
    
    /**
     * Gets the search criteria that was used.
     * 
     * @return the search criteria
     */
    public String getSearchCriteria() {
        return searchCriteria;
    }
    
    @Override
    public String getMessage() {
        return String.format("Employee not found with ID %d using criteria: %s. %s", 
            employeeId, searchCriteria, super.getMessage());
    }
} 