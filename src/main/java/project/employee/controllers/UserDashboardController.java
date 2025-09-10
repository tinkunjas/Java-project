package project.employee.controllers;
import project.employee.model.*;
import project.employee.utils.SessionContext;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.beans.property.SimpleStringProperty;
import project.employee.Repository.WeeklyReportRepository;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Random;
import project.employee.enums.ShiftType;
/**
 * Controller for user dashboard functionality.
 * Manages employee dashboard view, timesheet submission, and weekly data display.
 * Provides interface for regular users to view their work schedule and submit timesheets.
 */
public class UserDashboardController {
    @FXML private Label labelWelcome;
    @FXML private Label labelShift;
    @FXML private Label labelWorkHours;
    @FXML private TableView<DayEntry> tableWeek;
    @FXML private TableColumn<DayEntry, String> colFirstName;
    @FXML private TableColumn<DayEntry, String> colLastName;
    @FXML private TableColumn<DayEntry, String> colDay;
    @FXML private TableColumn<DayEntry, String> colDate;
    @FXML private TableColumn<DayEntry, String> colHours;
    @FXML private TableColumn<DayEntry, String> colAttendanceType;
    @FXML private TableColumn<DayEntry, String> colShiftType;
    @FXML private Label labelTotalHours;
    @FXML private Label labelOvertime;
    @FXML private Label labelPay;
    @FXML private Button btnSubmitTimesheet;
    @FXML private ComboBox<String> cmbWeek;
    private Employee employee;
    private Timesheet timesheet;
    private LocalDate today = LocalDate.now();
    private DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private final WeeklyReportRepository weeklyReportRepository = new WeeklyReportRepository();
    /**
     * Initializes the user dashboard controller.
     * Sets up the welcome message, loads employee data, and configures the UI.
     */
    public void initialize() {
        User user = SessionContext.getCurrentUser();
        if (user == null) return;
        labelWelcome.setText("Welcome, " + user.getUsername() + "!");
        this.employee = Employee.findByUser(user);
        this.timesheet = Timesheet.loadForEmployee(employee);
        loadAvailableWeeks();
        cmbWeek.setOnAction(e -> loadWeeklyData());
        if (this.employee != null) {
            setEmployee(this.employee);
        }
    }
    /**
     * Shows today's shift information for the employee.
     * Generates a random shift type and displays corresponding work hours.
     */
    private void showToday() {
        Random random = new Random(System.currentTimeMillis());
        ShiftType[] shiftTypes = ShiftType.values();
        ShiftType randomShiftType = shiftTypes[random.nextInt(shiftTypes.length)];
        labelShift.setText(randomShiftType.toString());
        String workHours;
        switch (randomShiftType) {
            case JUTARNJA:
                workHours = "06:00 - 14:00 (8h)";
                break;
            case POPODNEVNA:
                workHours = "14:00 - 22:00 (8h)";
                break;
            case NOCNA:
                workHours = "22:00 - 06:00 (8h)";
                break;
            default:
                workHours = "08:00 - 16:00 (8h)";
        }
        
        labelWorkHours.setText(workHours);
    }
    /**
     * Shows the week view starting from today's Monday.
     */
    private void showWeekView() {
        showWeekView(today.with(DayOfWeek.MONDAY));
    }
    /**
     * Shows the week view for a specific Monday date.
     * Populates the table with daily entries for the week.
     * 
     * @param monday the Monday date to start the week view from
     */
    private void showWeekView(LocalDate monday) {
        ObservableList<DayEntry> data = FXCollections.observableArrayList();
        ShiftType[] shiftTypes = ShiftType.values();
        for (int i = 0; i < 7; i++) {
            LocalDate date = monday.plusDays(i);
            String day = date.getDayOfWeek().toString();
            Attendance att = timesheet.getAttendanceForDate(date);
            Double hours = (att != null && att.getHours() != null) ? att.getHours() : 0.0;
            String type = att != null ? att.getType() : "ABSENT";
            Random random = new Random(date.toEpochDay() + employee.getId() + i);
            ShiftType randomShiftType = shiftTypes[random.nextInt(shiftTypes.length)];
            String shiftType = randomShiftType.toString();
            
            data.add(new DayEntry(employee.getFirstName(), employee.getLastName(), day, dateFmt.format(date), String.valueOf(hours), type, shiftType));
        }
        colFirstName.setCellValueFactory(cell -> cell.getValue().firstNameProperty());
        colLastName.setCellValueFactory(cell -> cell.getValue().lastNameProperty());
        colDay.setCellValueFactory(cell -> cell.getValue().dayProperty());
        colDate.setCellValueFactory(cell -> cell.getValue().dateProperty());
        colHours.setCellValueFactory(cell -> cell.getValue().hoursProperty());
        colAttendanceType.setCellValueFactory(cell -> cell.getValue().typeProperty());
        colShiftType.setCellValueFactory(cell -> cell.getValue().shiftTypeProperty());
        tableWeek.setItems(data);
    }
    /**
     * Loads available weeks into the week combo box.
     * Creates a list of the last 12 weeks with formatted display strings.
     */
    private void loadAvailableWeeks() {
        try {
            ObservableList<String> weekList = FXCollections.observableArrayList();
            LocalDate currentDate = LocalDate.now();
            
            for (int i = 0; i < 12; i++) {
                LocalDate weekStart = currentDate.minusWeeks(i).with(DayOfWeek.MONDAY);
                LocalDate weekEnd = weekStart.plusDays(6);
                int weekNumber = weekStart.get(java.time.temporal.WeekFields.ISO.weekOfWeekBasedYear());
                String weekStr = String.format("Tjedan %d (%s - %s)", weekNumber, 
                    weekStart.format(DateTimeFormatter.ofPattern("dd.MM")), 
                    weekEnd.format(DateTimeFormatter.ofPattern("dd.MM")));
                weekList.add(weekStr);
            }
            
            cmbWeek.setItems(weekList);
            if (!weekList.isEmpty()) {
                cmbWeek.setValue(weekList.get(0));
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    /**
     * Loads weekly data for the selected week.
     * Parses the selected week string and updates the display.
     */
    private void loadWeeklyData() {
        String selectedWeek = cmbWeek.getValue();
        if (selectedWeek != null) {
            String weekNumberStr = selectedWeek.split(" ")[1];
            int weekNumber = Integer.parseInt(weekNumberStr);
            LocalDate selectedDate = LocalDate.now().with(java.time.temporal.WeekFields.ISO.weekOfWeekBasedYear(), weekNumber);
            LocalDate monday = selectedDate.with(DayOfWeek.MONDAY);
            
            showWeekView(monday);
            calculateWeekHours(monday);
        }
    }
    /**
     * Calculates weekly hours for the current week.
     */
    private void calculateWeekHours() {
        calculateWeekHours(today.with(DayOfWeek.MONDAY));
    }
    /**
     * Calculates weekly hours for a specific week starting from Monday.
     * Updates the total hours, overtime, and pay labels.
     * 
     * @param monday the Monday date to start the calculation from
     */
    private void calculateWeekHours(LocalDate monday) {
        double total = 0;
        double overtime = 0;
        for (int i = 0; i < 7; i++) {
            LocalDate date = monday.plusDays(i);
            Attendance att = timesheet.getAttendanceForDate(date);
            if (att != null) {
                Double attHours = att.getHours();
                double hours = (attHours != null) ? attHours : 0.0;
                total += hours;
                overtime += Math.max(0, hours - 8);
            }
        }
        labelTotalHours.setText("Ukupni sati u tjednu: " + total);
        labelOvertime.setText("Prekovremeni sati: " + overtime);
        double pay = SimpleOvertimeCalculator.calculatePayWithPaid(total, overtime);
        labelPay.setText("Plaća: " + pay + " €");
    }
    /**
     * Handles the logout button click event.
     * Navigates back to the login screen.
     * 
     * @param event the action event from the logout button
     */
    @FXML
    private void onLogout(ActionEvent event) {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/Login.fxml"));
            javafx.scene.Scene scene = new javafx.scene.Scene(loader.load());
            javafx.stage.Stage stage = (javafx.stage.Stage) ((javafx.scene.control.Button) event.getSource()).getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Login");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
    /**
     * Handles the submit timesheet button click event.
     * Submits the current week's timesheet to the database.
     * 
     * @param event the action event from the submit button
     */
    @FXML
    private void onSubmitTimesheet(ActionEvent event) {
        int weekNumber = today.get(java.time.temporal.WeekFields.ISO.weekOfWeekBasedYear());
        try {
            weeklyReportRepository.submitTimesheet(employee.getId(), "Tjedan " + weekNumber);
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Timesheet Submission");
            alert.setHeaderText(null);
            alert.setContentText("Timesheet for this week has been submitted!");
            alert.showAndWait();
        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText("Error submitting timesheet: " + e.getMessage());
            alert.showAndWait();
        }
    }
    /**
     * Sets the employee for this dashboard and updates the display.
     * 
     * @param employee the employee to set
     */
    public void setEmployee(Employee employee) {
        this.employee = employee;
        showToday();
        showWeekView();
        calculateWeekHours();
    }

    /**
     * Helper class for TableView entries.
     * Represents a single day entry in the weekly schedule table.
     */
    public static class DayEntry {
        private final SimpleStringProperty firstName, lastName, day, date, hours, type, shiftType;
        /**
         * Creates a new day entry for the table.
         * 
         * @param firstName the employee's first name
         * @param lastName the employee's last name
         * @param day the day of the week
         * @param date the formatted date
         * @param hours the hours worked
         * @param type the attendance type
         * @param shiftType the shift type
         */
        public DayEntry(String firstName, String lastName, String day, String date, String hours, String type, String shiftType) {
            this.firstName = new SimpleStringProperty(firstName);
            this.lastName = new SimpleStringProperty(lastName);
            this.day = new SimpleStringProperty(day);
            this.date = new SimpleStringProperty(date);
            this.hours = new SimpleStringProperty(hours);
            this.type = new SimpleStringProperty(type);
            this.shiftType = new SimpleStringProperty(shiftType);
        }
        public SimpleStringProperty firstNameProperty() { return firstName; }
        public SimpleStringProperty lastNameProperty() { return lastName; }
        public SimpleStringProperty dayProperty() { return day; }
        public SimpleStringProperty dateProperty() { return date; }
        public SimpleStringProperty hoursProperty() { return hours; }
        public SimpleStringProperty typeProperty() { return type; }
        public SimpleStringProperty shiftTypeProperty() { return shiftType; }
    }
} 