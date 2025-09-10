package project.employee.exeptions;

/**
 * Exception thrown when invalid hours are provided.
 * Demonstrates custom exception handling for business logic validation.
 */
public class InvalidHoursException extends Exception {
    
    private final int providedHours;
    private final int minHours;
    private final int maxHours;
    
    /**
     * Constructor for invalid hours' exception.
     * 
     * @param message the error message
     * @param providedHours the hours that were provided
     * @param minHours the minimum allowed hours
     * @param maxHours the maximum allowed hours
     */
    public InvalidHoursException(String message, int providedHours, int minHours, int maxHours) {
        super(message);
        this.providedHours = providedHours;
        this.minHours = minHours;
        this.maxHours = maxHours;
    }
    
    /**
     * Constructor with cause.
     * 
     * @param message the error message
     * @param cause the cause of the exception
     * @param providedHours the hours that were provided
     * @param minHours the minimum allowed hours
     * @param maxHours the maximum allowed hours
     */
    public InvalidHoursException(String message, Throwable cause, int providedHours, int minHours, int maxHours) {
        super(message, cause);
        this.providedHours = providedHours;
        this.minHours = minHours;
        this.maxHours = maxHours;
    }
    
    /**
     * Gets the hours that were provided.
     * 
     * @return the provided hours
     */
    public int getProvidedHours() {
        return providedHours;
    }
    
    /**
     * Gets the minimum allowed hours.
     * 
     * @return the minimum hours
     */
    public int getMinHours() {
        return minHours;
    }
    
    /**
     * Gets the maximum allowed hours.
     * 
     * @return the maximum hours
     */
    public int getMaxHours() {
        return maxHours;
    }
    
    @Override
    public String getMessage() {
        return String.format("Invalid hours: %d (must be between %d and %d). %s", 
            providedHours, minHours, maxHours, super.getMessage());
    }
} 