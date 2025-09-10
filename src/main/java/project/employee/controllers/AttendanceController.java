package project.employee.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.ObservableList;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.SimpleObjectProperty;
import project.employee.model.Attendance;
import project.employee.model.ChangeLog;
import project.employee.enums.Role;
import project.employee.enums.AttendanceType;
import project.employee.Repository.DatabaseChangeLogRepository;
import project.employee.generics.DataContainer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.List;

/**
 * Controller for managing employee attendance records.
 * Handles CRUD operations for attendance data, automatic timesheet updates,
 * and provides search functionality for attendance records.
 */
public class AttendanceController {
    private static final Logger logger = LoggerFactory.getLogger(AttendanceController.class);
    private static final String ATTENDANCE_ENTITY = "Attendance";
    private static final String ATTENDANCE_UPDATED = "Attendance successfully updated!";
    private static final String UPDATE_ERROR = "Error updating attendance: ";

    @FXML private TableView<Attendance> tblAttendance;
    @FXML private TableColumn<Attendance, String> colEmployee;
    @FXML private TableColumn<Attendance, LocalDate> colDate;
    @FXML private TableColumn<Attendance, Double> colHours;
    @FXML private TableColumn<Attendance, String> colType;
    @FXML private TextField searchField;
    @FXML private ComboBox<AttendanceType> typeFilter;
    @FXML private DatePicker fromDate;
    @FXML private DatePicker toDate;
    private final AttendanceBusinessLogic businessLogic = new AttendanceBusinessLogic();
    private final AttendanceDialogManager dialogManager = new AttendanceDialogManager();
    private final DatabaseChangeLogRepository changeLogRepo = new DatabaseChangeLogRepository();
    private final ObservableList<Attendance> attendanceList = javafx.collections.FXCollections.observableArrayList();
    private final DataContainer<Attendance> attendanceContainer = new DataContainer<>("Attendance Data Container");
    
    /**
     * Initializes the attendance table and sets up cell value factories.
     * Called automatically by JavaFX when the FXML is loaded.
     */
    @FXML
    public void initialize() {
        colEmployee.setCellValueFactory(cellData -> {
            Long employeeId = cellData.getValue().getEmployeeId();
            String employeeName = getEmployeeName(employeeId);
            return new SimpleStringProperty(employeeName);
        });
        colDate.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().getDate()));
        colHours.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().getHours()));
        colType.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getType()));
        tblAttendance.setItems(attendanceList);
        typeFilter.getItems().addAll(AttendanceType.values());
        typeFilter.getItems().add(0, null);
        loadAttendance();
    }
    
    /**
     * Retrieves the full name of an employee by their ID.
     * 
     * @param employeeId the ID of the employee
     * @return the full name of the employee or "Unknown employee" if not found
     */
    private String getEmployeeName(Long employeeId) {
        return businessLogic.getEmployeeName(employeeId);
    }
    
    /**
     * Loads all attendance records from the database and populates the table.
     * Also updates the attendance container for filtering purposes.
     */
    private void loadAttendance() {
        attendanceList.clear();
        List<Attendance> allAttendance = businessLogic.getAllAttendance();
        attendanceContainer.clear();
        for (Attendance attendance : allAttendance) {
            attendanceContainer.add(attendance);
        }
        attendanceList.addAll(allAttendance);
    }
    
    /**
     * Handles the add attendance button click event.
     * Opens a dialog to create a new attendance record and automatically updates timesheet.
     */
    @FXML
    private void onAdd() {
        dialogManager.showAttendanceDialog("Dodaj prisutnost", null).ifPresent(att -> {
            businessLogic.addAttendance(att);
            changeLogRepo.addChangeLog(new ChangeLog(ATTENDANCE_ENTITY, "NEW", "", att.toString(), Role.ADMIN, java.time.LocalDateTime.now()));
            businessLogic.updateTimesheetFromAttendance(att.getEmployeeId(), att.getDate());
            loadAttendance();
        });
    }
    
    /**
     * Handles the edit attendance button click event.
     * Opens a dialog to edit the selected attendance record and updates timesheet.
     */
    @FXML
    private void onEdit() {
        Attendance selected = tblAttendance.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        
        dialogManager.showAttendanceDialog("Uredi prisutnost", selected).ifPresent(updated -> {
            try {
                businessLogic.updateAttendance(updated);
                Role currentRole = project.employee.utils.SessionContext.getCurrentUser() != null ?
                    project.employee.utils.SessionContext.getCurrentUser().getRole() : Role.ADMIN;
                changeLogRepo.addChangeLog(new ChangeLog(ATTENDANCE_ENTITY, "EDIT", selected.toString(), updated.toString(), currentRole, java.time.LocalDateTime.now()));
                businessLogic.updateTimesheetFromAttendance(updated.getEmployeeId(), updated.getDate());
                loadAttendance();
                showSuccess(ATTENDANCE_UPDATED);
            } catch (Exception e) {
                showError(String.format("%s%s", UPDATE_ERROR, e.getMessage()));
            }
        });
    }
    

    
    /**
     * Handles the delete attendance button click event.
     * Shows confirmation dialog and deletes the selected attendance record.
     */
    @FXML
    private void onDelete() {
        Attendance selected = tblAttendance.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Delete record?", ButtonType.YES, ButtonType.NO);
        alert.setHeaderText(null);
        alert.showAndWait();
        
        if (alert.getResult() == ButtonType.YES) {
            businessLogic.deleteAttendance(selected.getId());
            Role currentRole = project.employee.utils.SessionContext.getCurrentUser() != null ? 
                project.employee.utils.SessionContext.getCurrentUser().getRole() : Role.ADMIN;
            changeLogRepo.addChangeLog(new ChangeLog(ATTENDANCE_ENTITY, "DELETE", selected.toString(), "", currentRole, java.time.LocalDateTime.now()));
            businessLogic.updateTimesheetFromAttendance(selected.getEmployeeId(), selected.getDate());
            loadAttendance();
        }
    }
    
    /**
     * Handles the search functionality for attendance records.
     * Filters the attendance list based on the search query and type filter.
     */
    @FXML
    private void onSearch() {
        String query = searchField.getText().toLowerCase();
        AttendanceType selectedType = typeFilter.getValue();
        
        List<Attendance> filtered = businessLogic.filterAttendance(attendanceContainer, a -> {
            boolean matchesSearch = query.isEmpty() || 
                String.valueOf(a.getEmployeeId()).contains(query) || 
                a.getDate().toString().contains(query) || 
                a.getType().toLowerCase().contains(query) ||
                getEmployeeName(a.getEmployeeId()).toLowerCase().contains(query);
                
            boolean matchesType = selectedType == null || a.getType().equals(selectedType.name());
            
            return matchesSearch && matchesType;
        });
        
        attendanceList.setAll(filtered);
        
        logger.info("Attendance search performed - Query: '{}', Type: {}, Results: {}", 
                   query, selectedType, filtered.size());
    }
    
    /**
     * Handles date range filtering for attendance records.
     * Filters the attendance list based on the selected date range.
     */
    @FXML
    private void onDateFilter() {
        LocalDate from = fromDate.getValue();
        LocalDate to = toDate.getValue();
        
        if (from == null && to == null) {
            showError("Molimo odaberite barem jedan datum za filtriranje.");
            return;
        }
        
        List<Attendance> filtered = businessLogic.filterAttendance(attendanceContainer, a -> {
            LocalDate attendanceDate = a.getDate();
            
            if (from != null && to != null) {
                return !attendanceDate.isBefore(from) && !attendanceDate.isAfter(to);
            } else if (from != null) {
                return !attendanceDate.isBefore(from);
            } else {
                return !attendanceDate.isAfter(to);
            }
        });
        
        attendanceList.setAll(filtered);
        
        logger.info("Attendance date filter applied - From: {}, To: {}, Results: {}", 
                   from, to, filtered.size());
    }
    
    /**
     * Clears all filters and shows all attendance records.
     */
    @FXML
    private void onClear() {
        searchField.clear();
        typeFilter.setValue(null);
        fromDate.setValue(null);
        toDate.setValue(null);
        loadAttendance();
        logger.info("Attendance filters cleared");
    }
    
    /**
     * Shows an error alert dialog with the specified message.
     * 
     * @param msg the error message to display
     */
    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        alert.showAndWait();
    }
    
    /**
     * Shows a success alert dialog with the specified message.
     * 
     * @param msg the success message to display
     */
    private void showSuccess(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        alert.showAndWait();
    }
    

} 