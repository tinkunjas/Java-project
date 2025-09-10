package project.employee.model;

import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.*;
import project.employee.Repository.DatabaseTimesheetRepository;
import project.employee.Repository.DatabaseAttendanceRepository;

import project.employee.enums.ShiftType;

/**
 * Timesheet entity class for managing employee work hours.
 * Handles storage and retrieval of employee work hours by date and week.
 * Provides functionality for calculating total hours and managing timesheet data.
 * Implements ShiftChoice interface for shift management.
 */
public final class Timesheet implements ShiftChoice {
    private static final Random RANDOM = new Random();

    /**
     * Structure: employeeId -> weekNumber -> (date -> hours)
     */
    private final Map<Long, Map<Integer, Map<LocalDate, Integer>>> timesheetData;

    private Long id;
    private Long employeeId;
    private Integer weekNumber;
    private Integer totalHours;
    private String employeeName;

    /**
     * Default constructor for Timesheet.
     * Initializes an empty timesheet data structure.
     */
    public Timesheet() {
        this.timesheetData = new HashMap<>();
    }

    /**
     * Gets the timesheet ID.
     * 
     * @return the timesheet ID
     */
    public Long getId() {
        return id;
    }
    
    /**
     * Sets the timesheet ID.
     * 
     * @param id the ID to set
     */
    public void setId(Long id) {
        this.id = id;
    }
    
    /**
     * Gets the employee ID.
     * 
     * @return the employee ID
     */
    public Long getEmployeeId() {
        return employeeId;
    }
    
    /**
     * Sets the employee ID.
     * 
     * @param employeeId the employee ID to set
     */
    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }
    
    /**
     * Gets the week number.
     * 
     * @return the week number
     */
    public Integer getWeekNumber() {
        return weekNumber;
    }
    
    /**
     * Sets the week number.
     * 
     * @param weekNumber the week number to set
     */
    public void setWeekNumber(Integer weekNumber) {
        this.weekNumber = weekNumber;
    }
    
    /**
     * Gets the total hours.
     * 
     * @return the total hours
     */
    public Integer getTotalHours() {
        return totalHours;
    }
    
    /**
     * Sets the total hours.
     * 
     * @param totalHours the total hours to set
     */
    public void setTotalHours(Integer totalHours) {
        this.totalHours = totalHours;
    }
    
    /**
     * Gets the employee name.
     * 
     * @return the employee name
     */
    public String getEmployeeName() {
        return employeeName;
    }
    
    /**
     * Sets the employee name.
     * 
     * @param employeeName the employee name to set
     */
    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    /**
     * Returns a map of dates and hours for an employee and week.
     * 
     * @param employeeId the employee ID
     * @param weekNumber the week number
     * @return a map of (date -> hours)
     */
    public Map<LocalDate, Integer> getEmployeeWeekHours(Long employeeId, int weekNumber) {
        Map<Integer, Map<LocalDate, Integer>> employeeWeeks = timesheetData.get(employeeId);
        if (employeeWeeks == null || !employeeWeeks.containsKey(weekNumber)) {
            return new HashMap<>();
        }
        return employeeWeeks.get(weekNumber);
    }

    /**
     * Returns the total number of hours for an employee in a specific week.
     * 
     * @param employeeId the employee ID
     * @param weekNumber the week number
     * @return the total hours
     */
    public int getTotalHoursForWeek(Long employeeId, Integer weekNumber) {
        return getEmployeeWeekHours(employeeId, weekNumber)
                .values()
                .stream()
                .mapToInt(Integer::intValue)
                .sum();
    }

    /**
     * Adds hours for an employee on a specific date.
     * 
     * @param employeeId the employee ID
     * @param date the date
     * @param hours the number of hours
     */
    public void addHours(Long employeeId, LocalDate date, Integer hours) {
        if (hours < 0) {
            throw new IllegalArgumentException("Broj sati ne može biti negativan");
        }
        Integer weekNumber = date.get(WeekFields.ISO.weekOfWeekBasedYear());
        timesheetData.computeIfAbsent(employeeId, k -> new HashMap<>())
                   .computeIfAbsent(weekNumber, k -> new HashMap<>())
                   .put(date, hours);
    }

    /**
     * Updates hours for an employee on a specific date.
     * 
     * @param employeeId the employee ID
     * @param date the date
     * @param hours the new number of hours
     */
    public void updateHours(Long employeeId, LocalDate date, int hours) {
        if (hours < 0) {
            throw new IllegalArgumentException("Broj sati ne može biti negativan");
        }
        int weekNumber = date.get(WeekFields.ISO.weekOfWeekBasedYear());
        timesheetData.computeIfAbsent(employeeId, k -> new HashMap<>())
                   .computeIfAbsent(weekNumber, k -> new HashMap<>())
                   .put(date, hours);
    }

    /**
     * Returns hours for an employee on a specific date.
     * 
     * @param employeeId the employee ID
     * @param date the date
     * @return the number of hours or 0 if no data exists
     */
    public Integer getHoursForDate(Long employeeId, LocalDate date) {
        Integer weekNum = date.get(WeekFields.ISO.weekOfWeekBasedYear());
        return getEmployeeWeekHours(employeeId, weekNum).getOrDefault(date, 0);
    }

    /**
     * Returns a random shift type.
     * 
     * @return a random shift type
     */
    @Override
    public ShiftType shift() {
        List<ShiftType> shiftTypes = List.of(ShiftType.values());
        return shiftTypes.get(RANDOM.nextInt(shiftTypes.size()));
    }

    /**
     * Loads a timesheet for a specific employee.
     * 
     * @param employee the employee to load the timesheet for
     * @return the loaded timesheet
     */
    public static Timesheet loadForEmployee(Employee employee) {
        try {
            if (employee == null) {
                return new Timesheet();
            }
            DatabaseTimesheetRepository repo = new DatabaseTimesheetRepository();
            Timesheet timesheet = repo.loadTimesheetForEmployee(employee.getId());
            timesheet.setEmployeeId(employee.getId());
            return timesheet;
        } catch (Exception e) {
            e.printStackTrace();
            return new Timesheet();
        }
    }

    /**
     * Gets attendance for a specific date.
     * 
     * @param date the date to get attendance for
     * @return the attendance record for the date
     */
    public project.employee.model.Attendance getAttendanceForDate(java.time.LocalDate date) {
        try {
            DatabaseAttendanceRepository repo = new DatabaseAttendanceRepository();
            List<Attendance> attendances = repo.getAllAttendance();
            
            return attendances.stream()
                .filter(a -> a.getEmployeeId().equals(this.employeeId) && a.getDate().equals(date))
                .findFirst()
                .orElse(new Attendance(1L, this.employeeId, date, project.employee.enums.AttendanceType.ABSENT));
        } catch (Exception e) {
            e.printStackTrace();
            return new Attendance(1L, this.employeeId, date, project.employee.enums.AttendanceType.ABSENT);
        }
    }

    /**
     * Starts attendance for a specific date.
     * 
     * @param date the date to start attendance for
     */
    public void startAttendance(java.time.LocalDate date) {
        try {
            if (date.getYear() != 2025) {
                throw new IllegalArgumentException("Datum mora biti iz 2025. godine!");
            }
            
            DatabaseAttendanceRepository repo = new DatabaseAttendanceRepository();
            Attendance attendance = new Attendance(null, this.employeeId, date, 8.0, "PRESENT");
            repo.addAttendance(attendance);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Returns a string representation of the timesheet.
     * 
     * @return a string representation of the timesheet
     */
    @Override
    public String toString() {
        return String.format("Timesheet{id=%d, employeeId=%d, weekNumber=%d, totalHours=%d, employeeName='%s'}", 
            id != null ? id : 0, 
            employeeId != null ? employeeId : 0, 
            weekNumber != null ? weekNumber : 0, 
            totalHours != null ? totalHours : 0, 
            employeeName != null ? employeeName : "null");
    }
}
