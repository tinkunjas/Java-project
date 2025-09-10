package project.employee.controllers;
import project.employee.Repository.WeeklyReportRepository;
import project.employee.model.WeeklyReportData;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.List;
import java.util.Locale;
/**
 * Controller for weekly report functionality.
 * Manages weekly report generation, timesheet submission, and statistical data display.
 * Provides comprehensive reporting interface for administrators.
 */
public class WeeklyReportController {
    private static final Logger logger = LoggerFactory.getLogger(WeeklyReportController.class);
    private static final String ERROR_TITLE = "Error";
    @FXML private ComboBox<String> cmbWeek;
    @FXML private Button btnRefreshReport;
    @FXML private TableView<WeeklyReportData> tblWeeklyReport;
    @FXML private TableColumn<WeeklyReportData, String> colEmployee;
    @FXML private TableColumn<WeeklyReportData, String> colWeek;
    @FXML private TableColumn<WeeklyReportData, Integer> colTotalHours;
    @FXML private TableColumn<WeeklyReportData, String> colOvertime;
    @FXML private TableColumn<WeeklyReportData, Double> colSalary;
    @FXML private TableColumn<WeeklyReportData, String> colTimesheetStatus;
    @FXML private TableColumn<WeeklyReportData, String> colAction;
    @FXML private Label lblTotalEmployees;
    @FXML private Label lblTotalHours;
    @FXML private Label lblTotalOvertime;
    @FXML private Label lblTotalSalary;
    @FXML private Button btnSubmitAllTimesheets;
    @FXML private Button btnBackToMenu;
    @FXML private Button btnLogout;
    private final WeeklyReportRepository weeklyReportRepository = new WeeklyReportRepository();
    /**
     * Initializes the weekly report controller.
     * Sets up the UI components, loads available weeks, and configures event handlers.
     */
    @FXML
    public void initialize() {
        logger.info("=== POČETAK initialize ===");
        loadAvailableWeeks();
        setupTableColumns();
        setupEventHandlers();
        loadWeeklyReport();
        logger.info("=== KRAJ initialize ===");
    }
    /**
     * Sets up event handlers for buttons.
     * Configures action listeners for refresh, submit, navigation, and logout buttons.
     */
    private void setupEventHandlers() {
        btnRefreshReport.setOnAction(e -> loadWeeklyReport());
        btnSubmitAllTimesheets.setOnAction(e -> submitAllTimesheets());
        btnBackToMenu.setOnAction(e -> backToMenu());
        btnLogout.setOnAction(e -> logout());
    }
    /**
     * Loads available weeks into the week combo box.
     * Sets the current week as the default selection if available.
     */
    private void loadAvailableWeeks() {
        try {
            List<String> weeks = weeklyReportRepository.getAvailableWeeks();
            ObservableList<String> weekList = FXCollections.observableArrayList(weeks);
            cmbWeek.setItems(weekList);
            
            int currentWeek = LocalDate.now().get(WeekFields.of(Locale.getDefault()).weekOfWeekBasedYear());
            String currentWeekStr = "Tjedan " + currentWeek;
            if (weekList.contains(currentWeekStr)) {
                cmbWeek.setValue(currentWeekStr);
            } else if (!weekList.isEmpty()) {
                cmbWeek.setValue(weekList.get(0));
            }
        } catch (Exception e) {
            logger.error("Error loading available weeks", e);
            showAlert(ERROR_TITLE, "Greska pri ucitavanju dostupnih tjedana", Alert.AlertType.ERROR);
        }
    }
    /**
     * Sets up the table columns for displaying weekly report data.
     * Configures cell value factories and custom cell factory for action buttons.
     */
    private void setupTableColumns() {
        colEmployee.setCellValueFactory(new PropertyValueFactory<>("employeeName"));
        colWeek.setCellValueFactory(new PropertyValueFactory<>("week"));
        colTotalHours.setCellValueFactory(new PropertyValueFactory<>("totalHours"));
        colOvertime.setCellValueFactory(new PropertyValueFactory<>("overtimeHours"));
        colSalary.setCellValueFactory(new PropertyValueFactory<>("salary"));
        colTimesheetStatus.setCellValueFactory(new PropertyValueFactory<>("timesheetStatus"));
        colAction.setCellFactory(param -> new TableCell<WeeklyReportData, String>() {
            private final Button submitButton = new Button("Predaj");
            {
                submitButton.setOnAction(event -> {
                    WeeklyReportData data = getTableView().getItems().get(getIndex());
                    submitTimesheet(data);
                });
            }
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : submitButton);
            }
        });
    }
    /**
     * Loads weekly report data for the selected week.
     * Retrieves data from the repository and updates the table and summary labels.
     */
    private void loadWeeklyReport() {
        try {
            logger.info("=== POČETAK loadWeeklyReport ===");
            String selectedWeek = cmbWeek.getValue();
            logger.info("Odabrani tjedan: {}", selectedWeek);
            if (selectedWeek == null) {
                logger.warn("No week selected");
                showAlert(ERROR_TITLE, "Please select a week", Alert.AlertType.WARNING);
                return;
            }
            logger.info("Učitavam podatke iz baze za tjedan: {}", selectedWeek);
            List<WeeklyReportData> reportData = weeklyReportRepository.getWeeklyReportData(selectedWeek);
            logger.info("Dohvaćeno {} podataka iz baze", reportData.size());
            ObservableList<WeeklyReportData> data = FXCollections.observableArrayList(reportData);
            tblWeeklyReport.setItems(data);
            logger.info("Pozivam updateSummaryLabels");
            updateSummaryLabels(reportData);
            logger.info("=== KRAJ loadWeeklyReport ===");
        } catch (Exception e) {
            logger.error("Error loading weekly report", e);
            showAlert(ERROR_TITLE, "Error loading weekly report", Alert.AlertType.ERROR);
        }
    }
    /**
     * Updates summary labels with aggregated data from the weekly report.
     * Calculates totals for employees, hours, overtime, and salary.
     * 
     * @param reportData the list of weekly report data to summarize
     */
    private void updateSummaryLabels(List<WeeklyReportData> reportData) {
        logger.info("=== POČETAK updateSummaryLabels ===");
        logger.info("Broj podataka u reportData: {}", reportData.size());
        int totalEmployees = reportData.size();
        Double totalHours = reportData.stream().mapToDouble(WeeklyReportData::getTotalHours).sum();
        Double totalOvertime = reportData.stream().mapToDouble(WeeklyReportData::getOvertimeHours).sum();
        double totalSalary = reportData.stream().mapToDouble(WeeklyReportData::getSalary).sum();
        logger.info("Total employees: {}, Total hours: {}, Total overtime: {}, Total salary: {}", 
                   totalEmployees, totalHours, totalOvertime, totalSalary);
        lblTotalEmployees.setText(String.valueOf(totalEmployees));
        lblTotalHours.setText(String.valueOf(totalHours));
        lblTotalOvertime.setText(String.valueOf(totalOvertime));
        lblTotalSalary.setText(String.format("%.2f €", totalSalary));
        if (!reportData.isEmpty()) {
            logger.info("Ukupno zaposlenika u izvještaju: {}", reportData.size());
            reportData.forEach(data -> 
                logger.info("Podatak: {} - Plaća: {}, Prekovremeno: {}", 
                           data.getEmployeeName(), data.getSalary(), data.getOvertimeHours())
            );
            var highestPaid = reportData.stream()
                .filter(data -> data.getSalary() > 0 && !Double.isNaN(data.getSalary()))
                .max((d1, d2) -> Double.compare(d1.getSalary(), d2.getSalary()));
            if (highestPaid.isPresent()) {
                logger.info("Najplaćeniji zaposlenik: {} ({} €)", 
                    highestPaid.get().getEmployeeName(), highestPaid.get().getSalary());
            } else {
                logger.info("Nema zaposlenika s validnim plaćama u izvještaju");
            }
            var mostOvertime = reportData.stream()
                .filter(data -> data.getOvertimeHours() > 0)
                .max((d1, d2) -> Double.compare(d1.getOvertimeHours(), d2.getOvertimeHours()));
            if (mostOvertime.isPresent()) {
                logger.info("Najviše prekovremenih: {} ({}h)", 
                    mostOvertime.get().getEmployeeName(), mostOvertime.get().getOvertimeHours());
            } else {
                logger.info("Nema zaposlenika s prekovremenim satima u izvještaju");
            }
            double totalOvertimeFromDB = reportData.stream()
                .mapToDouble(WeeklyReportData::getOvertimeHours)
                .sum();
            if (totalOvertimeFromDB > 0) {
                logger.info("Ukupno prekovremenih (iz baze): {}h", totalOvertimeFromDB);
            } else {
                logger.info("Ukupno prekovremenih (iz baze): 0h");
            }
        } else {
            logger.info("Nema podataka u izvještaju za prikaz statistike");
        }
        
        logger.info("=== KRAJ updateSummaryLabels ===");
    }
    /**
     * Submits a timesheet for a specific employee and week.
     * 
     * @param data the weekly report data containing employee and week information
     */
    private void submitTimesheet(WeeklyReportData data) {
        try {
            weeklyReportRepository.submitTimesheet(data.getEmployeeId(), data.getWeek());
            loadWeeklyReport();
            showAlert("Success", "Timesheet successfully submitted for " + data.getEmployeeName(), Alert.AlertType.INFORMATION);
            logger.info("Timesheet submitted for employee: {} week: {}", data.getEmployeeName(), data.getWeek());
        } catch (Exception e) {
            logger.error("Error submitting timesheet", e);
            showAlert(ERROR_TITLE, "Error submitting timesheet", Alert.AlertType.ERROR);
        }
    }
    /**
     * Submits all timesheets for the selected week.
     * Processes all employees in the current report and submits their timesheets.
     */
    private void submitAllTimesheets() {
        try {
            String selectedWeek = cmbWeek.getValue();
            if (selectedWeek == null) {
                showAlert(ERROR_TITLE, "Please select a week", Alert.AlertType.WARNING);
                return;
            }
            int submittedCount = weeklyReportRepository.submitAllTimesheets(selectedWeek);
            loadWeeklyReport();
            showAlert("Success", "Submitted " + submittedCount + " timesheets", Alert.AlertType.INFORMATION);
            logger.info("Submitted {} timesheets for week: {}", submittedCount, selectedWeek);
        } catch (Exception e) {
            logger.error("Error submitting all timesheets", e);
            showAlert(ERROR_TITLE, "Error submitting timesheets", Alert.AlertType.ERROR);
        }
    }
    /**
     * Navigates back to the employee overview menu.
     * Loads the EmployeeView.fxml screen.
     */
    private void backToMenu() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/EmployeeView.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) btnBackToMenu.getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setTitle("Employee Overview");
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            logger.error("Error loading employee view", e);
            showAlert(ERROR_TITLE, "Error loading employee overview", Alert.AlertType.ERROR);
        }
    }
    /**
     * Handles the logout functionality.
     * Navigates back to the login screen.
     */
    private void logout() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) btnLogout.getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Login");
            stage.show();
        } catch (IOException e) {
            logger.error("Error loading login screen", e);
            showAlert(ERROR_TITLE, "Error during logout", Alert.AlertType.ERROR);
        }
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
} 