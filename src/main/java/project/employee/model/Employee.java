package project.employee.model;

import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.Random;
import java.util.List;
import java.util.ArrayList;

import project.employee.Repository.DatabaseEmployeeRepository;
import project.employee.enums.Role;

/**
 * Employee entity class representing an employee in the system.
 * Extends AbstractEmployee and implements Pay interface for salary calculations.
 * Handles employee data, pay calculations, and timesheet management.
 */
public final class Employee extends AbstractEmployee implements Pay{
    public static final double HOURLYRATE = 10.0;
    private String username;
    private String password;
    private Role role;
    private Timesheet timesheet;
    
    /**
     * Default constructor for Employee.
     * Initializes with default values.
     */
    public Employee() {
        super(0L, "", "");
        this.username = "";
        this.role = Role.USER;
    }
    
    /**
     * Constructor for Employee with basic information.
     * 
     * @param id the employee ID
     * @param name the employee's first name
     * @param lastName the employee's last name
     */
    public Employee(long id, String name, String lastName) {
        super(id, name, lastName);
        this.username = "";
        this.role = Role.USER;
    }

    /**
     * Constructor for Employee with complete information.
     * 
     * @param id the employee ID
     * @param firstName the employee's first name
     * @param lastName the employee's last name
     * @param username the employee's username
     * @param password the employee's password
     */
    public Employee(long id, String firstName, String lastName, String username, String password) {
        super(id, firstName, lastName);
        this.username = username;
        this.password = password;
        this.role = Role.USER;
    }

    Random random = new Random();

    /**
     * Calculates the pay for the current week based on timesheet data.
     * 
     * @return the calculated pay amount, or NaN if timesheet is null
     */
    @Override
    public Double calculatePay() {
        if (timesheet == null) {
            return Double.NaN;
        }
        int currentWeek = LocalDate.now().get(WeekFields.ISO.weekOfWeekBasedYear());
        int totalHoursWorked = timesheet.getTotalHoursForWeek(this.getId(), currentWeek);
        int regularHours = Math.min(totalHoursWorked, 40);
        int overtimeHours = Math.max(totalHoursWorked - 40, 0);
        double pay = regularHours * Paid.normalPay.paidAmount() + overtimeHours * Paid.overtimePay.paidAmount();
        return Double.valueOf(pay);
    }

    /**
     * Finds an employee by user information.
     * 
     * @param user the user to search for
     * @return the found employee or null if not found
     */
    public static Employee findByUser(User user) {
        try {
            DatabaseEmployeeRepository repo = new DatabaseEmployeeRepository();
            List<Employee> employees = repo.getAllEmployees();
            return employees.stream()
                .filter(e -> e.getUsername() != null && e.getUsername().equalsIgnoreCase(user.getUsername()))
                .findFirst()
                .orElse(null);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }


    /**
     * Gets all employees from the database.
     * 
     * @return a list of all employees
     */
    public static List<Employee> getAll() {
        try {
            DatabaseEmployeeRepository repo = new DatabaseEmployeeRepository();
            return repo.getAllEmployees();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * Gets the employee's username.
     * 
     * @return the username
     */
    public String getUsername() {
        return username;
    }
    
    /**
     * Sets the employee's username.
     * 
     * @param username the username to set
     */
    public void setUsername(String username) {
        this.username = username;
    }
    
    /**
     * Gets the employee's role.
     * 
     * @return the role
     */
    public Role getRole() {
        return role;
    }
    
    /**
     * Sets the employee's role.
     * 
     * @param role the role to set
     */
    public void setRole(Role role) {
        this.role = role;
    }
    
    /**
     * Gets the employee's role as a string.
     * 
     * @return the role name as a string
     */
    public String getRoleString() {
        return role != null ? role.name() : "";
    }
    
    /**
     * Gets the employee's first name.
     * 
     * @return the first name
     */
    public String getFirstName() {
        return getName();
    }
    
    /**
     * Sets the employee's first name.
     * 
     * @param firstName the first name to set
     */
    public void setFirstName(String firstName) {
        setName(firstName);
    }
    
    /**
     * Gets the employee's ID.
     * 
     * @return the employee ID
     */
    public long getId() {
        return super.getId();
    }
    
    /**
     * Sets the employee's ID.
     * 
     * @param id the ID to set
     */
    public void setId(long id) {
        super.setId(id);
    }

    /**
     * Gets the employee's password.
     * 
     * @return the password
     */
    public String getPassword() {
        return password;
    }
    
    /**
     * Sets the employee's password.
     * 
     * @param password the password to set
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Gets the employee's timesheet.
     * 
     * @return the timesheet
     */
    public Timesheet getTimesheet() {
        return timesheet;
    }
    
    /**
     * Sets the employee's timesheet.
     * 
     * @param timesheet the timesheet to set
     */
    public void setTimesheet(Timesheet timesheet) {
        this.timesheet = timesheet;
    }


    /**
     * Returns a string representation of the employee.
     * 
     * @return the employee's full name
     */
    @Override
    public String toString() {
        return getName() + " " + getLastName();
    }
}
