package project.employee.exeptions;

/**
 * Exception thrown when database connection fails.
 * This exception is used to indicate that the application cannot connect to the database
 * due to various reasons such as database server being down, network issues, or configuration problems.
 */
public class DatabaseConnectionException extends Exception {
    
    /**
     * Constructs a new DatabaseConnectionException with the specified detail message.
     * 
     * @param message the detail message explaining the cause of the connection failure
     */
    public DatabaseConnectionException(String message) {
        super(message);
    }
    
    /**
     * Constructs a new DatabaseConnectionException with the specified detail message and cause.
     * 
     * @param message the detail message explaining the cause of the connection failure
     * @param cause the underlying cause of this exception
     */
    public DatabaseConnectionException(String message, Throwable cause) {
        super(message, cause);
    }
}
