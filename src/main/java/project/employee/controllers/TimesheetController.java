package project.employee.controllers;
import project.employee.database.DatabaseManager;
import project.employee.model.Employee;
import project.employee.Repository.DatabaseEmployeeRepository;
import project.employee.exeptions.DatabaseConnectionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.DateCell;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.cell.PropertyValueFactory;
import java.sql.*;
import java.time.LocalDate;
import java.util.List;
/**
 * Controller for timesheet-related operations.
 * Manages employee timesheet entries, hour validation, and database operations.
 * Provides interface for employees to submit their work hours.
 * Demonstrates collections with lambdas and exception handling.
 */
public class TimesheetController {
    private static final Logger logger = LoggerFactory.getLogger(TimesheetController.class);
    private static final String ERROR_TITLE = "Error";
    @FXML private ComboBox<Employee> cmbEmployee;
    @FXML private DatePicker dpDate;
    @FXML private TextField txtHours;
    @FXML private Label lblStatus;
    @FXML private TableView<TimesheetEntry> tblRecentEntries;
    @FXML private TableColumn<TimesheetEntry, String> colEmployeeName;
    @FXML private TableColumn<TimesheetEntry, LocalDate> colEntryDate;
    @FXML private TableColumn<TimesheetEntry, Integer> colHours;
    @FXML private TableColumn<TimesheetEntry, Integer> colWeekNumber;
    @FXML private Label lblWeeklyHours;
    @FXML private Label lblOvertimeHours;
    @FXML private Label lblEstimatedPay;
    private final DatabaseEmployeeRepository employeeRepository = new DatabaseEmployeeRepository();
    private final ObservableList<TimesheetEntry> recentEntries = FXCollections.observableArrayList();
    /**
     * Initializes the timesheet controller and sets up the UI components.
     * Called automatically by JavaFX when the FXML is loaded.
     */
    @FXML
    public void initialize() {
        setupTableColumns();
        loadEmployees();
        loadRecentEntries();
        updateSummary();
        dpDate.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (date != null && date.getYear() != 2025) {
                    setDisable(true);
                    setStyle("-fx-background-color: #cccccc;");
                }
            }
        });
    }
    /**
     * Sets up the table columns for displaying recent timesheet entries.
     * Configures cell value factories for proper data binding.
     */
    private void setupTableColumns() {
        colEmployeeName.setCellValueFactory(new PropertyValueFactory<>("employeeName"));
        colEntryDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colHours.setCellValueFactory(new PropertyValueFactory<>("hours"));
        colWeekNumber.setCellValueFactory(new PropertyValueFactory<>("weekNumber"));
        tblRecentEntries.setItems(recentEntries);
    }
    /**
     * Loads all employees into the employee combo box.
     * Handles exceptions and shows error alerts if loading fails.
     */
    private void loadEmployees() {
        try {
            List<Employee> employees = employeeRepository.getAllEmployees();
            cmbEmployee.setItems(FXCollections.observableArrayList(employees));
        } catch (DatabaseConnectionException e) {
            logger.error("Database connection error loading employees", e);
            showAlert(ERROR_TITLE, "Database connection error: " + e.getMessage(), Alert.AlertType.ERROR);
        } catch (Exception e) {
            logger.error("Error loading employees", e);
            showAlert(ERROR_TITLE, "Error loading employees", Alert.AlertType.ERROR);
        }
    }
    /**
     * Handles the submit hours button click event.
     * Validates input data and submits hours to the database.
     */
    @FXML
    private void submitHours() {
        try {
            Employee selectedEmployee = cmbEmployee.getValue();
            LocalDate selectedDate = dpDate.getValue();
            String hoursText = txtHours.getText();
            if (selectedEmployee == null || selectedDate == null || hoursText.isEmpty()) {
                showAlert(ERROR_TITLE, "Please fill all fields", Alert.AlertType.WARNING);
                return;
            }
            if (selectedDate.getYear() != 2025) {
                showAlert(ERROR_TITLE, "Datum mora biti iz 2025. godine!", Alert.AlertType.WARNING);
                return;
            }
            int hours = Integer.parseInt(hoursText);
            if (hours < 0 || hours > 24) {
                showAlert(ERROR_TITLE, "Number of hours must be between 0 and 24", Alert.AlertType.WARNING);
                return;
            }
            submitHoursToDatabase(selectedEmployee.getId(), selectedDate, hours);
            lblStatus.setText("Hours successfully entered!");
            lblStatus.setStyle("-fx-text-fill: green;");
            txtHours.clear();
            dpDate.setValue(null);
            loadRecentEntries();
            updateSummary();
        } catch (NumberFormatException e) {
            showAlert(ERROR_TITLE, "Please enter a valid number of hours", Alert.AlertType.WARNING);
        } catch (Exception e) {
            logger.error("Error submitting hours", e);
            showAlert(ERROR_TITLE, "Greška pri unosu sati: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }
    /**
     * Submits hours to the database for a specific employee and date.
     * Uses UPSERT logic to handle duplicate entries.
     * 
     * @param employeeId the ID of the employee
     * @param date the date for the hours entry
     * @param hours the number of hours worked
     * @throws SQLException if database operation fails
     */
    private void submitHoursToDatabase(Long employeeId, LocalDate date, int hours) throws SQLException {
        String sql = "INSERT INTO ATTENDANCE (EMPLOYEE_ID, DATE, HOURS, TYPE) VALUES (?, ?, ?, 'PRESENT') " +
                    "ON DUPLICATE KEY UPDATE HOURS = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, employeeId);
            stmt.setDate(2, java.sql.Date.valueOf(date));
            stmt.setInt(3, hours);
            stmt.setInt(4, hours);
            int rowsAffected = stmt.executeUpdate();
            logger.info("Hours submitted successfully. Rows affected: {}", rowsAffected);
        }
    }
    /**
     * Loads recent timesheet entries from the database.
     * Displays the last 20 entries in the table.
     */
    private void loadRecentEntries() {
        try {
            recentEntries.clear();
            String sql = "SELECT a.EMPLOYEE_ID, a.DATE, a.HOURS, e.FIRSTNAME, e.LASTNAME " +
                        "FROM ATTENDANCE a " +
                        "JOIN EMPLOYEE e ON a.EMPLOYEE_ID = e.ID " +
                        "ORDER BY a.DATE DESC LIMIT 20";
            try (Connection conn = DatabaseManager.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String employeeName = rs.getString("FIRSTNAME") + " " + rs.getString("LASTNAME");
                    LocalDate date = rs.getDate("DATE").toLocalDate();
                    int hours = rs.getInt("HOURS");
                    int weekNumber = date.get(java.time.temporal.WeekFields.ISO.weekOfWeekBasedYear());
                    TimesheetEntry entry = new TimesheetEntry(
                        rs.getLong("EMPLOYEE_ID"), employeeName, date, hours, weekNumber
                    );
                    recentEntries.add(entry);
                }
            }
        } catch (Exception e) {
            logger.error("Error loading recent entries", e);
        }
    }
    /**
     * Updates the summary information for the selected employee.
     * Calculates weekly hours, overtime, and estimated pay.
     */
    private void updateSummary() {
        try {
            LocalDate now = LocalDate.now();
            int currentWeek = now.get(java.time.temporal.WeekFields.ISO.weekOfWeekBasedYear());

            Employee selectedEmployee = cmbEmployee.getValue();
            if (selectedEmployee != null) {
                int weeklyHours = calculateWeeklyHours(selectedEmployee.getId(), currentWeek);
                int overtimeHours = Math.max(weeklyHours - 40, 0);
                double estimatedPay = calculateEstimatedPay(weeklyHours, overtimeHours);
                
                lblWeeklyHours.setText(String.valueOf(weeklyHours));
                lblOvertimeHours.setText(String.valueOf(overtimeHours));
                lblEstimatedPay.setText(String.format("%.2f €", estimatedPay));
            }
        } catch (Exception e) {
            logger.error("Error updating summary", e);
        }
    }
    /**
     * Calculates the total weekly hours for an employee.
     * 
     * @param employeeId the ID of the employee
     * @param weekNumber the week number to calculate hours for
     * @return the total hours worked in the specified week
     * @throws SQLException if database operation fails
     */
    private int calculateWeeklyHours(Long employeeId, int weekNumber) throws SQLException {
        String sql = "SELECT SUM(HOURS) as total_hours FROM ATTENDANCE " +
                    "WHERE EMPLOYEE_ID = ? AND WEEK(DATE) = ?";
        
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, employeeId);
            stmt.setInt(2, weekNumber);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total_hours");
                }
            }
        }
        return 0;
    }
    /**
     * Calculates the estimated pay based on total hours and overtime.
     * 
     * @param totalHours the total hours worked
     * @param overtimeHours the overtime hours worked
     * @return the estimated pay amount
     */
    private double calculateEstimatedPay(int totalHours, int overtimeHours) {
        double baseRate = 50.0;
        double overtimeRate = 75.0;
        
        int regularHours = totalHours - overtimeHours;
        return (regularHours * baseRate) + (overtimeHours * overtimeRate);
    }
    /**
     * Shows an alert dialog with the specified title, content, and type.
     * 
     * @param title the title of the alert
     * @param content the content message
     * @param alertType the type of alert (ERROR, WARNING, INFORMATION)
     */
    private void showAlert(String title, String content, Alert.AlertType alertType) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
    /**
     * Inner class for timesheet entry.
     * Represents a single timesheet entry with employee and time information.
     */
    public static class TimesheetEntry {
        private final Long employeeId;
        private final String employeeName;
        private final LocalDate date;
        private final int hours;
        private final int weekNumber;
        /**
         * Creates a new timesheet entry.
         * 
         * @param employeeId the ID of the employee
         * @param employeeName the name of the employee
         * @param date the date of the entry
         * @param hours the hours worked
         * @param weekNumber the week number
         */
        public TimesheetEntry(Long employeeId, String employeeName, LocalDate date, int hours, int weekNumber) {
            this.employeeId = employeeId;
            this.employeeName = employeeName;
            this.date = date;
            this.hours = hours;
            this.weekNumber = weekNumber;
        }
        public Long getEmployeeId() { return employeeId; }
        public String getEmployeeName() { return employeeName; }
        public LocalDate getDate() { return date; }
        public int getHours() { return hours; }
        public int getWeekNumber() { return weekNumber; }
    }
} 