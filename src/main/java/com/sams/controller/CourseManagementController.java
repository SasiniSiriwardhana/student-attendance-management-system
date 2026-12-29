package com.sams.controller;

import com.sams.entity.Course;
import com.sams.service.CourseService;
import com.sams.service.impl.CourseServiceImpl;
import com.sams.util.ValidationUtil;
import com.sams.util.ViewUtil;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class CourseManagementController {

    @FXML private TextField codeField;
    @FXML private TextField nameField;
    @FXML private TextField descField;

    @FXML private TableView<Course> courseTable;
    @FXML private TableColumn<Course, Integer> colId;
    @FXML private TableColumn<Course, String> colCode;
    @FXML private TableColumn<Course, String> colName;
    @FXML private TableColumn<Course, String> colDesc;

    private final CourseService courseService = new CourseServiceImpl();
    private ObservableList<Course> courseList = FXCollections.observableArrayList();
    private Course selectedCourse;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getCourseId()).asObject());
        colCode.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getCourseCode()));
        colName.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getCourseName()));
        colDesc.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getDescription()));

        courseTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                selectedCourse = newSelection;
                codeField.setText(newSelection.getCourseCode());
                nameField.setText(newSelection.getCourseName());
                descField.setText(newSelection.getDescription());
            }
        });

        loadCourses();
    }

    private void loadCourses() {
        courseList.setAll(courseService.getAllCourses());
        courseTable.setItems(courseList);
    }

    @FXML
    public void handleAddCourse() {
        if (!validateCourseForm()) {
            return;
        }
        try {
            Course course = new Course(codeField.getText().trim(), nameField.getText().trim(), descField.getText().trim());
            courseService.addCourse(course);
            loadCourses();
            clearFields();
            ViewUtil.showInfo("Course Saved", "Course added successfully.");
        } catch (Exception e) {
            ViewUtil.showError("Save Failed", e.getMessage());
        }
    }

    @FXML
    public void handleUpdateCourse() {
        if (selectedCourse == null) {
            ViewUtil.showWarning("Selection Required", "Please select a course to update.");
            return;
        }
        if (!validateCourseForm()) {
            return;
        }
        try {
            selectedCourse.setCourseCode(codeField.getText().trim());
            selectedCourse.setCourseName(nameField.getText().trim());
            selectedCourse.setDescription(descField.getText().trim());
            courseService.updateCourse(selectedCourse);
            loadCourses();
            clearFields();
            ViewUtil.showInfo("Course Updated", "Course updated successfully.");
        } catch (Exception e) {
            ViewUtil.showError("Update Failed", e.getMessage());
        }
    }

    private boolean validateCourseForm() {
        if (ValidationUtil.isBlank(codeField.getText()) || ValidationUtil.isBlank(nameField.getText())) {
            ViewUtil.showWarning("Validation Error", "Course code and name are required.");
            return false;
        }
        return true;
    }

    @FXML
    public void handleDeleteCourse() {
        if (selectedCourse != null && ViewUtil.confirmDelete("course")) {
            try {
                courseService.deleteCourse(selectedCourse.getCourseId());
                loadCourses();
                clearFields();
            } catch (Exception e) {
                ViewUtil.showError("Delete Failed", e.getMessage());
            }
        }
    }

    @FXML
    public void clearFields() {
        selectedCourse = null;
        codeField.clear();
        nameField.clear();
        descField.clear();
        courseTable.getSelectionModel().clearSelection();
    }
}
