package project.employee.model;

/**
 * Data transfer object representing weekly report information for an employee.
 * This class encapsulates all the data needed to generate and display weekly reports,
 * including employee information, work hours, overtime, salary calculations, and timesheet status.
 * 
 * <p>The class provides a comprehensive view of an employee's weekly performance
 * and compensation data, making it suitable for reporting and analysis purposes.</p>
 */
public class WeeklyReportData {
    /** The full name of the employee (first name + last name) */
    private String employeeName;
    
    /** The week identifier (e.g., "Tjedan 1", "Tjedan 2") */
    private String week;
    
    /** Total hours worked during the week */
    private Double totalHours;
    
    /** Overtime hours worked during the week (hours exceeding 40) */
    private Double overtimeHours;
    
    /** Calculated salary for the week based on regular and overtime hours */
    private Double salary;
    
    /** Status of timesheet submission ("Predano" or "Nije predano") */
    private String timesheetStatus;
    
    /** Unique identifier of the employee */
    private Long employeeId;

    /**
     * Constructs a new WeeklyReportData object with all required information.
     * 
     * @param employeeName the full name of the employee
     * @param week the week identifier (e.g., "Tjedan 1")
     * @param totalHours total hours worked during the week
     * @param overtimeHours overtime hours worked during the week
     * @param salary calculated salary for the week
     * @param timesheetStatus status of timesheet submission
     * @param employeeId unique identifier of the employee
     */
    public WeeklyReportData(String employeeName, String week, Double totalHours, Double overtimeHours, Double salary, String timesheetStatus, Long employeeId) {
        this.employeeName = employeeName;
        this.week = week;
        this.totalHours = totalHours;
        this.overtimeHours = overtimeHours;
        this.salary = salary;
        this.timesheetStatus = timesheetStatus;
        this.employeeId = employeeId;
    }

    /**
     * Gets the full name of the employee.
     * 
     * @return the employee's full name
     */
    public String getEmployeeName() { return employeeName; }
    
    /**
     * Gets the week identifier.
     * 
     * @return the week identifier (e.g., "Tjedan 1")
     */
    public String getWeek() { return week; }
    
    /**
     * Gets the total hours worked during the week.
     * 
     * @return total hours worked
     */
    public Double getTotalHours() { return totalHours; }
    
    /**
     * Gets the overtime hours worked during the week.
     * 
     * @return overtime hours worked
     */
    public Double getOvertimeHours() { return overtimeHours; }
    
    /**
     * Gets the calculated salary for the week.
     * 
     * @return the weekly salary
     */
    public Double getSalary() { return salary; }
    
    /**
     * Gets the timesheet submission status.
     * 
     * @return timesheet status ("Predano" or "Nije predano")
     */
    public String getTimesheetStatus() { return timesheetStatus; }
    
    /**
     * Gets the employee's unique identifier.
     * 
     * @return the employee ID
     */
    public Long getEmployeeId() { return employeeId; }

    /**
     * Sets the full name of the employee.
     * 
     * @param employeeName the employee's full name to set
     */
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
    
    /**
     * Sets the week identifier.
     * 
     * @param week the week identifier to set
     */
    public void setWeek(String week) { this.week = week; }
    
    /**
     * Sets the total hours worked during the week.
     * 
     * @param totalHours the total hours to set
     */
    public void setTotalHours(Double totalHours) { this.totalHours = totalHours; }
    
    /**
     * Sets the overtime hours worked during the week.
     * 
     * @param overtimeHours the overtime hours to set
     */
    public void setOvertimeHours(Double overtimeHours) { this.overtimeHours = overtimeHours; }
    
    /**
     * Sets the calculated salary for the week.
     * 
     * @param salary the salary to set
     */
    public void setSalary(Double salary) { this.salary = salary; }
    
    /**
     * Sets the timesheet submission status.
     * 
     * @param timesheetStatus the timesheet status to set
     */
    public void setTimesheetStatus(String timesheetStatus) { this.timesheetStatus = timesheetStatus; }
    
    /**
     * Sets the employee's unique identifier.
     * 
     * @param employeeId the employee ID to set
     */
    public void setEmployeeId(Long employeeId) { this.employeeId = employeeId; }
    
    /**
     * Returns a string representation of this WeeklyReportData object.
     * The string includes all field values in a formatted manner.
     * 
     * @return a string representation of the WeeklyReportData object
     */
    @Override
    public String toString() {
        return String.format("WeeklyReportData{employeeName='%s', week='%s', totalHours=%.1f, overtimeHours=%.1f, salary=%.2f, timesheetStatus='%s', employeeId=%d}", 
            employeeName != null ? employeeName : "null", 
            week != null ? week : "null", 
            totalHours != null ? totalHours : 0.0, 
            overtimeHours != null ? overtimeHours : 0.0, 
            salary != null ? salary : 0.0, 
            timesheetStatus != null ? timesheetStatus : "null", 
            employeeId != null ? employeeId : 0);
    }
} 