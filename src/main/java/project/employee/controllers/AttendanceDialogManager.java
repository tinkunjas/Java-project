package project.employee.controllers;

import javafx.scene.control.*;
import javafx.scene.control.DateCell;
import javafx.scene.layout.GridPane;
import javafx.collections.FXCollections;
import project.employee.model.Employee;
import project.employee.model.Attendance;
import project.employee.enums.AttendanceType;
import project.employee.Repository.DatabaseEmployeeRepository;
import project.employee.exeptions.EmployeeNotFoundException;
import project.employee.exeptions.DatabaseConnectionException;

import java.time.LocalDate;
import java.util.Optional;

/**
 * Manages dialogs for attendance operations (add, edit).
 * Separates dialog logic from main controller for better code organization.
 */
public class AttendanceDialogManager {
    
    private final DatabaseEmployeeRepository employeeRepository = new DatabaseEmployeeRepository();
    
    /**
     * Creates and shows a dialog for adding or editing attendance records.
     * 
     * @param title the title of the dialog
     * @param selected the attendance record to edit (null for new records)
     * @return Optional containing the attendance if created/edited successfully
     */
    public Optional<Attendance> showAttendanceDialog(String title, Attendance selected) {
        Dialog<Attendance> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        ComboBox<Employee> cmbEmployee = new ComboBox<>();
        try {
            cmbEmployee.setItems(FXCollections.observableArrayList(employeeRepository.getAllEmployees()));
        } catch (DatabaseConnectionException e) {
            showError("Cannot load employees: " + e.getMessage());
            return Optional.empty();
        }
        cmbEmployee.setPromptText("Zaposlenik");
        
        DatePicker dpDate = new DatePicker();
        dpDate.setPromptText("Datum");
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
        
        TextField txtHours = new TextField();
        txtHours.setPromptText("Sati");
        
        ComboBox<AttendanceType> cmbType = new ComboBox<>();
        cmbType.setItems(FXCollections.observableArrayList(AttendanceType.values()));
        cmbType.setPromptText("Tip");

        if (selected != null) {
            cmbEmployee.setValue(
                cmbEmployee.getItems().stream()
                    .filter(e -> e.getId() == (selected.getEmployeeId()))
                    .findFirst().orElse(null)
            );
            cmbEmployee.setDisable(true);
            dpDate.setValue(selected.getDate());
            dpDate.setDisable(true);
            txtHours.setText(String.valueOf(selected.getHours()));
            cmbType.setValue(selected.getAttendanceType() != null ? 
                selected.getAttendanceType() : AttendanceType.PRESENT);
        }

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.add(new Label("Zaposlenik:"), 0, 0);
        grid.add(cmbEmployee, 1, 0);
        grid.add(new Label("Datum:"), 0, 1);
        grid.add(dpDate, 1, 1);
        grid.add(new Label("Sati:"), 0, 2);
        grid.add(txtHours, 1, 2);
        grid.add(new Label("Tip:"), 0, 3);
        grid.add(cmbType, 1, 3);
        
        dialog.getDialogPane().setContent(grid);
        
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == ButtonType.OK) {
                return createAttendanceFromDialog(cmbEmployee, dpDate, txtHours, cmbType, selected);
            }
            return null;
        });
        
        return dialog.showAndWait();
    }
    
    /**
     * Creates an Attendance object from the dialog form data.
     * 
     * @param cmbEmployee the employee combo box
     * @param dpDate the date picker
     * @param txtHours the hours text field
     * @param cmbType the attendance type combo box
     * @param selected the existing attendance record (null for new records)
     * @return the created Attendance object or null if validation fails
     */
    private Attendance createAttendanceFromDialog(ComboBox<Employee> cmbEmployee, DatePicker dpDate,
                                                  TextField txtHours, ComboBox<AttendanceType> cmbType,
                                                  Attendance selected) {
        try {
            Employee emp = cmbEmployee.getValue();
            if (emp == null) throw new EmployeeNotFoundException("Employee not found", -1L, "Unknown ID");
            
            LocalDate date = dpDate.getValue();
            Double hours = (double) Integer.parseInt(txtHours.getText());
            AttendanceType type = cmbType.getValue();
            
            if (date == null || type == null) {
                throw new IllegalArgumentException("All fields are required!");
            }

            if (date.getYear() != 2025) {
                throw new IllegalArgumentException("Datum mora biti iz 2025. godine!");
            }
            
            Long id = selected != null ? selected.getId() : null;
            return new Attendance(id, emp.getId(), date, hours, type.name());
            
        } catch (EmployeeNotFoundException | IllegalArgumentException e) {
            showError("Error: " + e.getMessage());
            return null;
        }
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
}
