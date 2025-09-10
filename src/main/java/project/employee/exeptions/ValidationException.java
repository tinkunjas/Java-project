package project.employee.exeptions;

/**
 * Unchecked exception thrown when validation fails.
 * This exception is used for business logic validation errors that should not be caught
 * by the calling code, allowing the error to propagate up the call stack.
 */
public class ValidationException extends RuntimeException {
    
    private final String fieldName;
    private final Object invalidValue;
    
    /**
     * Constructs a new ValidationException with the specified detail message.
     * 
     * @param message the detail message explaining the validation failure
     * @param fieldName the name of the field that failed validation
     * @param invalidValue the invalid value that was provided
     */
    public ValidationException(String message, String fieldName, Object invalidValue) {
        super(message);
        this.fieldName = fieldName;
        this.invalidValue = invalidValue;
    }
    
    /**
     * Constructs a new ValidationException with the specified detail message and cause.
     * 
     * @param message the detail message explaining the validation failure
     * @param cause the underlying cause of this exception
     * @param fieldName the name of the field that failed validation
     * @param invalidValue the invalid value that was provided
     */
    public ValidationException(String message, Throwable cause, String fieldName, Object invalidValue) {
        super(message, cause);
        this.fieldName = fieldName;
        this.invalidValue = invalidValue;
    }
    
    /**
     * Gets the name of the field that failed validation.
     * 
     * @return the field name
     */
    public String getFieldName() {
        return fieldName;
    }
    
    /**
     * Gets the invalid value that was provided.
     * 
     * @return the invalid value
     */
    public Object getInvalidValue() {
        return invalidValue;
    }
    
    @Override
    public String getMessage() {
        return String.format("Validation failed for field '%s' with value '%s': %s", 
            fieldName, invalidValue, super.getMessage());
    }
}
