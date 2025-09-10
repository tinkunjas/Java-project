package project.employee.controllers;
import javafx.beans.property.SimpleStringProperty;
import project.employee.model.ChangeLog;
import project.employee.enums.Role;
import project.employee.database.DatabaseManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import project.employee.Repository.DatabaseChangeLogRepository;
import project.employee.generics.DataContainer;
import java.time.format.DateTimeFormatter;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Controller for change log operations.
 * Demonstrates collections with lambdas and exception handling.
 */
public class ChangeLogController {
    
    private static final Logger logger = LoggerFactory.getLogger(ChangeLogController.class);
    @FXML private TableView<ChangeLog> tblChangeLog;
    @FXML private TableColumn<ChangeLog, String> colEntity;
    @FXML private TableColumn<ChangeLog, String> colField;
    @FXML private TableColumn<ChangeLog, String> colOldValue;
    @FXML private TableColumn<ChangeLog, String> colNewValue;
    @FXML private TableColumn<ChangeLog, String> colRole;
    @FXML private TableColumn<ChangeLog, String> colDateTime;
    @FXML private TextField searchField;
    @FXML private DatePicker fromDate;
    @FXML private DatePicker toDate;
    
    private final DatabaseChangeLogRepository repo = new DatabaseChangeLogRepository();
    private final ObservableList<ChangeLog> changeLogList = FXCollections.observableArrayList();
    private final DataContainer<ChangeLog> changeLogContainer = new DataContainer<>("ChangeLog Data Container");
    
    /**
     * Default constructor for JavaFX.
     * This constructor is intentionally empty as JavaFX automatically instantiates controllers
     * when loading FXML files. No initialization is needed here as all setup is done in initialize().
     */
    public ChangeLogController() {
        // Intentionally empty - JavaFX handles instantiation
    }
    
    /**
     * Initializes the change log controller and sets up the UI components.
     * Called automatically by JavaFX when the FXML is loaded.
     */
    @FXML
    public void initialize() {
        colEntity.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getEntity()));
        colField.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getField()));
        colOldValue.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getOldValue()));
        colNewValue.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getNewValue()));
        colRole.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getRole().name()));
        colDateTime.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getChangedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))));
        tblChangeLog.setItems(changeLogList);
        
        loadChangeLogs();
    }

    /**
     * Loads all change logs from the database and populates the table.
     */
    private void loadChangeLogs() {
        changeLogList.clear();
        changeLogContainer.clear();
        List<ChangeLog> allChangeLogs = repo.getAllChangeLogs();
        for (ChangeLog changeLog : allChangeLogs) {
            changeLogContainer.add(changeLog);
        }
        changeLogList.addAll(allChangeLogs);
    }
    
    /**
     * Records a change in the database.
     * 
     * @param entity the entity that was changed
     * @param field the field that was changed
     * @param oldValue the old value
     * @param newValue the new value
     * @param role the role of the user making the change
     * @throws SQLException if database error occurs
     */
    public void recordChange(String entity, String field, String oldValue, String newValue, Role role) throws SQLException {
        logger.info("Recording change: {} - {}: {} -> {} by role {}", entity, field, oldValue, newValue, role);
        
        String sql = "INSERT INTO change_log (entity, field, old_value, new_value, role, changed_at) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, entity);
            stmt.setString(2, field);
            stmt.setString(3, oldValue);
            stmt.setString(4, newValue);
            stmt.setString(5, role.name());
            stmt.setTimestamp(6, new java.sql.Timestamp(System.currentTimeMillis()));
            
            int rowsAffected = stmt.executeUpdate();
            logger.info("Change recorded successfully. Rows affected: {}", rowsAffected);
            
        } catch (SQLException e) {
            logger.error("Error recording change for entity {}", entity, e);
            throw e;
        }
    }
    
    /**
     * Handles the search functionality for change logs.
     * Filters the change log list based on the search query.
     */
    @FXML
    private void onSearch() {
        String query = searchField.getText().toLowerCase();
        
        List<ChangeLog> filtered = changeLogContainer.filter(changeLog ->
             query.isEmpty() ||
                changeLog.getEntity().toLowerCase().contains(query) ||
                changeLog.getField().toLowerCase().contains(query) ||
                changeLog.getOldValue().toLowerCase().contains(query) ||
                changeLog.getNewValue().toLowerCase().contains(query)
        );
        
        changeLogList.setAll(filtered);
        
        logger.info("Change log search performed - Query: '{}', Results: {}", 
                   query, filtered.size());
    }
    
    /**
     * Handles date range filtering for change logs.
     * Uses the existing filterChangeLogsByDateRange method.
     */
    @FXML
    private void onDateFilter() {
        LocalDateTime from = fromDate.getValue() != null ? fromDate.getValue().atStartOfDay() : null;
        LocalDateTime to = toDate.getValue() != null ? toDate.getValue().atTime(23, 59, 59) : null;
        
        if (from == null && to == null) {
            showError("Molimo odaberite barem jedan datum za filtriranje.");
            return;
        }
        
        List<ChangeLog> filtered;
        if (from != null && to != null) {
            filtered = filterChangeLogsByDateRange(changeLogContainer.getAll(), from, to);
        } else if (from != null) {
            filtered = filterChangeLogsByDateRange(changeLogContainer.getAll(), from, LocalDateTime.now());
        } else {
            filtered = filterChangeLogsByDateRange(changeLogContainer.getAll(), LocalDateTime.of(2000, 1, 1, 0, 0), to);
        }
        
        changeLogList.setAll(filtered);
        
        logger.info("Change log date filter applied - From: {}, To: {}, Results: {}", 
                   from, to, filtered.size());
    }
    
    /**
     * Clears all filters and shows all change logs.
     */
    @FXML
    private void onClear() {
        searchField.clear();
        fromDate.setValue(null);
        toDate.setValue(null);
        loadChangeLogs();
        logger.info("Change log filters cleared");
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
     * Filters change logs by date range using lambda expressions.
     * 
     * @param changeLogs list of change logs
     * @param startDate start date for filtering
     * @param endDate end date for filtering
     * @return filtered change logs
     */
    public List<ChangeLog> filterChangeLogsByDateRange(List<ChangeLog> changeLogs, 
                                                      LocalDateTime startDate, LocalDateTime endDate) {
        return changeLogs.stream()
                .filter(changeLog -> {
                    LocalDateTime changeDate = changeLog.getChangedAt();
                    return !changeDate.isBefore(startDate) && !changeDate.isAfter(endDate);
                })
                .toList();
    }
    
    /**
     * Filters change logs by role using lambda expressions.
     * 
     * @param changeLogs list of change logs
     * @param role the role to filter by
     * @return filtered change logs
     */
    public List<ChangeLog> filterChangeLogsByRole(List<ChangeLog> changeLogs, Role role) {
        return changeLogs.stream()
                .filter(changeLog -> changeLog.getRole() == role)
                .toList();
    }
    
} 