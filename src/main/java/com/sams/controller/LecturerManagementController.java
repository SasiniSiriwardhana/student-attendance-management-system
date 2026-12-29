package com.sams.controller;

import com.sams.entity.Lecturer;
import com.sams.service.LecturerService;
import com.sams.service.impl.LecturerServiceImpl;
import com.sams.util.ValidationUtil;
import com.sams.util.ViewUtil;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class LecturerManagementController {

    @FXML private TextField empIdField;
    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;

    @FXML private TableView<Lecturer> lecturerTable;
    @FXML private TableColumn<Lecturer, Integer> colId;
    @FXML private TableColumn<Lecturer, String> colEmpId;
    @FXML private TableColumn<Lecturer, String> colName;
    @FXML private TableColumn<Lecturer, String> colEmail;
    @FXML private TableColumn<Lecturer, String> colPhone;

    private final LecturerService lecturerService = new LecturerServiceImpl();
    
    private ObservableList<Lecturer> lecturerList = FXCollections.observableArrayList();
    private Lecturer selectedLecturer;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getLecturerId()).asObject());
        colEmpId.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getEmployeeId()));
        colName.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getName()));
        colEmail.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getEmail()));
        colPhone.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getPhone()));

        lecturerTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                selectedLecturer = newSelection;
                empIdField.setText(newSelection.getEmployeeId());
                nameField.setText(newSelection.getName());
                emailField.setText(newSelection.getEmail());
                phoneField.setText(newSelection.getPhone());
            }
        });

        loadLecturers();
    }

    private void loadLecturers() {
        lecturerList.setAll(lecturerService.getAllLecturers());
        lecturerTable.setItems(lecturerList);
    }

    @FXML
    public void handleAddLecturer() {
        if (!validateLecturerForm()) {
            return;
        }
        try {
            Lecturer lecturer = new Lecturer(empIdField.getText().trim(), nameField.getText().trim(), emailField.getText().trim(), phoneField.getText().trim(), null);
            lecturerService.addLecturer(lecturer);
            loadLecturers();
            clearFields();
            ViewUtil.showInfo("Lecturer Saved", "Lecturer record added successfully.");
        } catch (Exception e) {
            ViewUtil.showError("Save Failed", e.getMessage());
        }
    }

    @FXML
    public void handleUpdateLecturer() {
        if (selectedLecturer == null) {
            ViewUtil.showWarning("Selection Required", "Please select a lecturer to update.");
            return;
        }
        if (!validateLecturerForm()) {
            return;
        }
        try {
            selectedLecturer.setEmployeeId(empIdField.getText().trim());
            selectedLecturer.setName(nameField.getText().trim());
            selectedLecturer.setEmail(emailField.getText().trim());
            selectedLecturer.setPhone(phoneField.getText().trim());
            lecturerService.updateLecturer(selectedLecturer);
            loadLecturers();
            clearFields();
            ViewUtil.showInfo("Lecturer Updated", "Lecturer record updated successfully.");
        } catch (Exception e) {
            ViewUtil.showError("Update Failed", e.getMessage());
        }
    }

    private boolean validateLecturerForm() {
        if (ValidationUtil.isBlank(empIdField.getText()) || ValidationUtil.isBlank(nameField.getText())) {
            ViewUtil.showWarning("Validation Error", "Employee ID and name are required.");
            return false;
        }
        if (!ValidationUtil.isValidEmail(emailField.getText())) {
            ViewUtil.showWarning("Validation Error", "Please enter a valid email address.");
            return false;
        }
        if (!ValidationUtil.isValidPhone(phoneField.getText())) {
            ViewUtil.showWarning("Validation Error", "Please enter a valid phone number.");
            return false;
        }
        return true;
    }

    @FXML
    public void handleDeleteLecturer() {
        if (selectedLecturer != null && ViewUtil.confirmDelete("lecturer")) {
            try {
                lecturerService.deleteLecturer(selectedLecturer.getLecturerId());
                loadLecturers();
                clearFields();
            } catch (Exception e) {
                ViewUtil.showError("Delete Failed", e.getMessage());
            }
        }
    }

    @FXML
    public void clearFields() {
        selectedLecturer = null;
        empIdField.clear();
        nameField.clear();
        emailField.clear();
        phoneField.clear();
        lecturerTable.getSelectionModel().clearSelection();
    }
}
