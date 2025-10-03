package com.appointment.system.gui;

import com.appointment.system.exception.AppointmentException;
import com.appointment.system.model.Appointment;
import com.appointment.system.model.User;
import com.appointment.system.service.AppointmentService;
import com.appointment.system.util.DateTimeValidator;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * Main Controller for the Appointment Management System GUI
 * Handles all user interactions and updates the view
 * 
 * @author QIYUAN ZHU
 * @date 2025-10-03
 */
public class MainController implements Initializable {
    
    // Service layer
    private final AppointmentService service = new AppointmentService();
    
    // User Management Components
    @FXML private ListView<String> userListView;
    @FXML private TextField userNameField;
    @FXML private Label selectedUserLabel;
    
    // Appointment Management Components
    @FXML private DatePicker appointmentDatePicker;
    @FXML private TextField startTimeField;
    @FXML private TextField endTimeField;
    @FXML private TextField purposeField;
    @FXML private ComboBox<String> categoryComboBox;
    
    // Appointment Display Components
    @FXML private TableView<Appointment> appointmentTableView;
    @FXML private TableColumn<Appointment, LocalDate> dateColumn;
    @FXML private TableColumn<Appointment, String> startTimeColumn;
    @FXML private TableColumn<Appointment, String> endTimeColumn;
    @FXML private TableColumn<Appointment, String> purposeColumn;
    @FXML private TableColumn<Appointment, String> categoryColumn;
    
    // Search and Filter Components
    @FXML private TextField searchField;
    @FXML private DatePicker filterDatePicker;
    @FXML private CheckBox showUpcomingOnlyCheckBox;
    
    // Statistics Components
    @FXML private Label totalUsersLabel;
    @FXML private Label totalAppointmentsLabel;
    @FXML private Label selectedUserAppointmentsLabel;
    
    // Observable lists
    private ObservableList<String> userList = FXCollections.observableArrayList();
    private ObservableList<Appointment> appointmentList = FXCollections.observableArrayList();
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Initialize user list view
        userListView.setItems(userList);
        userListView.getSelectionModel().selectedItemProperty().addListener(
            (observable, oldValue, newValue) -> onUserSelected(newValue)
        );
        
        // Initialize appointment table
        setupAppointmentTable();
        
        // Initialize category combo box
        categoryComboBox.setItems(FXCollections.observableArrayList(
            "General", "Work", "Personal", "Medical", "Meeting", "Other"
        ));
        categoryComboBox.setValue("General");
        
        // Load initial data
        refreshUserList();
        updateStatistics();
        
        // Set default date to today
        appointmentDatePicker.setValue(LocalDate.now());
        
        // Add search listener
        searchField.textProperty().addListener((observable, oldValue, newValue) -> performSearch());
        showUpcomingOnlyCheckBox.selectedProperty().addListener((observable, oldValue, newValue) -> refreshAppointmentTable());
    }
    
    /**
     * Setup the appointment table columns
     */
    private void setupAppointmentTable() {
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        
        startTimeColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(
                DateTimeValidator.formatTime24H(cellData.getValue().getStartTime())
            )
        );
        
        endTimeColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(
                DateTimeValidator.formatTime24H(cellData.getValue().getEndTime())
            )
        );
        
        purposeColumn.setCellValueFactory(new PropertyValueFactory<>("purpose"));
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        
        appointmentTableView.setItems(appointmentList);
        
        // Enable row selection
        appointmentTableView.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
    }
    
    /**
     * Handler for when a user is selected
     */
    private void onUserSelected(String username) {
        if (username != null) {
            selectedUserLabel.setText("Selected User: " + username);
            refreshAppointmentTable();
        }
    }
    
    /**
     * Refresh the user list
     */
    @FXML
    private void refreshUserList() {
        userList.clear();
        userList.addAll(service.getAllUsernames());
        updateStatistics();
    }
    
    /**
     * Refresh the appointment table for selected user
     */
    private void refreshAppointmentTable() {
        appointmentList.clear();
        String selectedUser = userListView.getSelectionModel().getSelectedItem();
        
        if (selectedUser != null) {
            try {
                List<Appointment> appointments;
                
                if (showUpcomingOnlyCheckBox.isSelected()) {
                    appointments = service.getUpcomingAppointments(selectedUser);
                } else {
                    appointments = service.listAllAppointments(selectedUser);
                }
                
                appointmentList.addAll(appointments);
                updateUserAppointmentCount(appointments.size());
            } catch (AppointmentException e) {
                showError("Error loading appointments", e.getMessage());
            }
        }
    }
    
    /**
     * Add new user
     */
    @FXML
    private void handleAddUser() {
        String username = userNameField.getText().trim();
        
        if (username.isEmpty()) {
            showWarning("Invalid Input", "Please enter a username");
            return;
        }
        
        try {
            service.addUser(username);
            userNameField.clear();
            refreshUserList();
            showSuccess("User added successfully: " + username);
        } catch (AppointmentException e) {
            showError("Error Adding User", e.getMessage());
        }
    }
    
    /**
     * Delete selected user
     */
    @FXML
    private void handleDeleteUser() {
        String selectedUser = userListView.getSelectionModel().getSelectedItem();
        
        if (selectedUser == null) {
            showWarning("No Selection", "Please select a user to delete");
            return;
        }
        
        // Confirmation dialog
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Deletion");
        confirm.setHeaderText("Delete User: " + selectedUser);
        confirm.setContentText("Are you sure you want to delete this user and all their appointments?");
        
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                service.deleteUser(selectedUser);
                refreshUserList();
                appointmentList.clear();
                selectedUserLabel.setText("Selected User: None");
                showSuccess("User deleted successfully");
            } catch (AppointmentException e) {
                showError("Error Deleting User", e.getMessage());
            }
        }
    }
    
    /**
     * Schedule new appointment
     */
    @FXML
    private void handleScheduleAppointment() {
        String selectedUser = userListView.getSelectionModel().getSelectedItem();
        
        if (selectedUser == null) {
            showWarning("No User Selected", "Please select a user first");
            return;
        }
        
        try {
            LocalDate date = appointmentDatePicker.getValue();
            if (date == null) {
                showWarning("Invalid Input", "Please select a date");
                return;
            }
            
            String startTimeStr = startTimeField.getText().trim();
            String endTimeStr = endTimeField.getText().trim();
            String purpose = purposeField.getText().trim();
            String category = categoryComboBox.getValue();
            
            if (startTimeStr.isEmpty() || endTimeStr.isEmpty() || purpose.isEmpty()) {
                showWarning("Invalid Input", "Please fill in all fields");
                return;
            }
            
            LocalTime startTime = DateTimeValidator.parseTime24H(startTimeStr);
            LocalTime endTime = DateTimeValidator.parseTime24H(endTimeStr);
            
            service.scheduleAppointment(selectedUser, date, startTime, endTime, purpose, category);
            
            // Clear fields
            startTimeField.clear();
            endTimeField.clear();
            purposeField.clear();
            appointmentDatePicker.setValue(LocalDate.now());
            categoryComboBox.setValue("General");
            
            refreshAppointmentTable();
            updateStatistics();
            showSuccess("Appointment scheduled successfully");
            
        } catch (IllegalArgumentException e) {
            showError("Invalid Time Format", "Please use HH:mm format (e.g., 14:30)");
        } catch (AppointmentException e) {
            showError("Error Scheduling Appointment", e.getMessage());
        }
    }
    
    /**
     * Cancel selected appointment
     */
    @FXML
    private void handleCancelAppointment() {
        Appointment selected = appointmentTableView.getSelectionModel().getSelectedItem();
        String selectedUser = userListView.getSelectionModel().getSelectedItem();
        
        if (selected == null) {
            showWarning("No Selection", "Please select an appointment to cancel");
            return;
        }
        
        // Confirmation dialog
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Cancellation");
        confirm.setHeaderText("Cancel Appointment");
        confirm.setContentText("Cancel appointment: " + selected.getPurpose() + 
                              "\nDate: " + selected.getDate() + 
                              "\nTime: " + DateTimeValidator.formatTime24H(selected.getStartTime()));
        
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                service.cancelAppointment(selectedUser, selected.getDate(), selected.getStartTime());
                refreshAppointmentTable();
                updateStatistics();
                showSuccess("Appointment cancelled successfully");
            } catch (AppointmentException e) {
                showError("Error Cancelling Appointment", e.getMessage());
            }
        }
    }
    
    /**
     * Search appointments
     */
    private void performSearch() {
        String keyword = searchField.getText().trim();
        String selectedUser = userListView.getSelectionModel().getSelectedItem();
        
        if (selectedUser == null) {
            return;
        }
        
        appointmentList.clear();
        
        try {
            if (keyword.isEmpty()) {
                appointmentList.addAll(service.listAllAppointments(selectedUser));
            } else {
                appointmentList.addAll(service.searchAppointments(selectedUser, keyword));
            }
        } catch (AppointmentException e) {
            showError("Error Searching", e.getMessage());
        }
    }
    
    /**
     * Filter by date
     */
    @FXML
    private void handleFilterByDate() {
        LocalDate filterDate = filterDatePicker.getValue();
        String selectedUser = userListView.getSelectionModel().getSelectedItem();
        
        if (selectedUser == null || filterDate == null) {
            showWarning("Invalid Filter", "Please select a user and date");
            return;
        }
        
        try {
            User user = service.getUser(selectedUser);
            List<Appointment> filtered = user.getAppointmentDiary().getAppointmentsByDate(filterDate);
            
            appointmentList.clear();
            appointmentList.addAll(filtered);
            
        } catch (AppointmentException e) {
            showError("Error Filtering", e.getMessage());
        }
    }
    
    /**
     * Clear all filters
     */
    @FXML
    private void handleClearFilters() {
        searchField.clear();
        filterDatePicker.setValue(null);
        showUpcomingOnlyCheckBox.setSelected(false);
        refreshAppointmentTable();
    }
    
    /**
     * Export data to CSV
     */
    @FXML
    private void handleExportData() {
        TextInputDialog dialog = new TextInputDialog("appointments_export.csv");
        dialog.setTitle("Export Data");
        dialog.setHeaderText("Export Appointments to CSV");
        dialog.setContentText("Enter filename:");
        
        Optional<String> result = dialog.showAndWait();
        result.ifPresent(filename -> {
            if (service.exportToCSV(filename)) {
                showSuccess("Data exported successfully to: " + filename);
            } else {
                showError("Export Failed", "Could not export data to file");
            }
        });
    }
    
    /**
     * Save data
     */
    @FXML
    private void handleSaveData() {
        if (service.saveData()) {
            showSuccess("Data saved successfully");
        } else {
            showError("Save Failed", "Could not save data");
        }
    }
    
    /**
     * Update statistics display
     */
    private void updateStatistics() {
        totalUsersLabel.setText("Total Users: " + service.getAllUsernames().size());
        
        int totalAppointments = 0;
        for (String username : service.getAllUsernames()) {
            try {
                totalAppointments += service.listAllAppointments(username).size();
            } catch (AppointmentException e) {
                // Skip this user
            }
        }
        totalAppointmentsLabel.setText("Total Appointments: " + totalAppointments);
    }
    
    /**
     * Update user appointment count
     */
    private void updateUserAppointmentCount(int count) {
        selectedUserAppointmentsLabel.setText("Appointments: " + count);
    }
    
    /**
     * Show success message
     */
    private void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    /**
     * Show error dialog
     */
    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    /**
     * Show warning dialog
     */
    private void showWarning(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    /**
     * Handle application exit
     */
    @FXML
    private void handleExit() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Exit Application");
        confirm.setHeaderText("Save data before exit?");
        confirm.setContentText("Would you like to save your data before closing?");
        
        ButtonType saveAndExit = new ButtonType("Save & Exit");
        ButtonType exitWithoutSave = new ButtonType("Exit Without Saving");
        ButtonType cancel = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        
        confirm.getButtonTypes().setAll(saveAndExit, exitWithoutSave, cancel);
        
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent()) {
            if (result.get() == saveAndExit) {
                service.saveData();
                System.exit(0);
            } else if (result.get() == exitWithoutSave) {
                System.exit(0);
            }
        }
    }
}

