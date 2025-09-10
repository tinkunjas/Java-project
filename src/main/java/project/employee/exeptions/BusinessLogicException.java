package project.employee.exeptions;

/**
 * Exception thrown when business logic validation fails.
 * Used to handle errors that occur during business rule enforcement.
 */
public class BusinessLogicException extends RuntimeException {
    
    private final String operation;

    /**
     * Constructs a new BusinessLogicException with the specified detail message.
     * 
     * @param message the detail message
     */
    public BusinessLogicException(String message) {
        super(message);
        this.operation = "Unknown";
    }

    /**
     * Constructs a new BusinessLogicException with the specified detail message and cause.
     * 
     * @param message the detail message
     * @param cause the cause of the exception
     */
    public BusinessLogicException(String message, Throwable cause) {
        super(message, cause);
        this.operation = "Unknown";
    }

    /**
     * Constructs a new BusinessLogicException with the specified operation and message.
     * 
     * @param operation the operation that failed
     * @param message the detail message
     */
    public BusinessLogicException(String operation, String message) {
        super(message);
        this.operation = operation;
    }

    /**
     * Gets the operation that caused the exception.
     * 
     * @return the operation name
     */
    public String getOperation() {
        return operation;
    }
}
