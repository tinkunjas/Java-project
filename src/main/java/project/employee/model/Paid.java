package project.employee.model;

/**
 * Record representing payment amounts for different types of work.
 * Provides centralized payment configuration for the application.
 */
public record Paid(Double paidAmount) {
    /** Standard hourly rate for regular work hours */
    public static Paid normalPay = new Paid(10.0);
    
    /** Overtime hourly rate (1.5x normal rate = 15.0) */
    public static Paid overtimePay = new Paid(15.0);
}
