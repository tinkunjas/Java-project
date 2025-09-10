package project.employee.utils;

import project.employee.model.Employee;
import project.employee.model.Timesheet;
import project.employee.generics.DataContainer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDate;
import java.util.List;

/**
 * Background thread for monitoring timesheet submissions.
 * Periodically checks for employees who haven't submitted their timesheets
 * and logs reminders for missing submissions.
 */
public class TimesheetReminderThread extends Thread {
    private static final Logger logger = LoggerFactory.getLogger(TimesheetReminderThread.class);
    private final DataContainer<Employee> employeeContainer;
    private volatile boolean running = true;

    /**
     * Constructor for TimesheetReminderThread.
     * Initializes the thread with a list of employees and sets it as a daemon thread.
     * 
     * @param employees the list of employees to monitor
     */
    public TimesheetReminderThread(List<Employee> employees) {
        this.employeeContainer = new DataContainer<>("Employee Reminder Container");
        for (Employee emp : employees) {
            this.employeeContainer.add(emp);
        }
        setDaemon(true);
        setName("TimesheetReminderThread");
    }

    /**
     * Main run method for the thread.
     * Continuously monitors employees for missing timesheet submissions and logs reminders.
     */
    @Override
    public void run() {
        while (running) {
            try {
                List<Employee> employeesWithoutTimesheet = employeeContainer.filter(emp -> {
                    Timesheet ts = emp.getTimesheet();
                    LocalDate today = LocalDate.now();
                    return ts == null || ts.getHoursForDate(emp.getId(), today) == 0;
                });
                
                for (Employee emp : employeesWithoutTimesheet) {
                    LocalDate today = LocalDate.now();
                    logger.warn("REMINDER: Zaposlenik {} {} nije predao timesheet za {}!", emp.getName(), emp.getLastName(), today);
                }
                
                Thread.sleep(10000);
            } catch (InterruptedException e) {
                running = false;
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                logger.error("Error in TimesheetReminderThread: {}", e.getMessage());
            }
        }
    }

    /**
     * Stops the reminder thread.
     * Sets the running flag to false and interrupts the thread.
     */
    public void stopReminder() {
        running = false;
        this.interrupt();
    }
} 