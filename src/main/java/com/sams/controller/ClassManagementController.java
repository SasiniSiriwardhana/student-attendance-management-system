package com.sams.controller;

import com.sams.entity.ClassSchedule;
import com.sams.entity.Course;
import com.sams.entity.Lecturer;
import com.sams.entity.Subject;
import com.sams.service.ClassScheduleService;
import com.sams.service.CourseService;
import com.sams.service.LecturerService;
import com.sams.service.SubjectService;
import com.sams.service.impl.ClassScheduleServiceImpl;
import com.sams.service.impl.CourseServiceImpl;
import com.sams.service.impl.LecturerServiceImpl;
import com.sams.service.impl.SubjectServiceImpl;
import com.sams.util.ValidationUtil;
import com.sams.util.ViewUtil;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

public class ClassManagementController {

    @FXML private ComboBox<Course> courseComboBox;
    @FXML private ComboBox<Subject> subjectComboBox;
    @FXML private ComboBox<Lecturer> lecturerComboBox;
    @FXML private DatePicker datePicker;
    @FXML private TextField startTimeField;
    @FXML private TextField endTimeField;

    @FXML private TableView<ClassSchedule> classTable;
    @FXML private TableColumn<ClassSchedule, Integer> colId;
    @FXML private TableColumn<ClassSchedule, String> colCourse;
    @FXML private TableColumn<ClassSchedule, String> colSubject;
    @FXML private TableColumn<ClassSchedule, String> colLecturer;
    @FXML private TableColumn<ClassSchedule, String> colDate;
    @FXML private TableColumn<ClassSchedule, String> colStartTime;
    @FXML private TableColumn<ClassSchedule, String> colEndTime;

    private final ClassScheduleService classScheduleService = new ClassScheduleServiceImpl();
    private final CourseService courseService = new CourseServiceImpl();
    private final SubjectService subjectService = new SubjectServiceImpl();
    private final LecturerService lecturerService = new LecturerServiceImpl();
    
    private ObservableList<ClassSchedule> classList = FXCollections.observableArrayList();
    private ClassSchedule selectedClass;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getClassId()).asObject());
        colCourse.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getCourse() != null ? cellData.getValue().getCourse().getCourseCode() : ""));
        colSubject.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getSubject() != null ? cellData.getValue().getSubject().getSubjectName() : ""));
        colLecturer.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getLecturer() != null ? cellData.getValue().getLecturer().getName() : ""));
        colDate.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getClassDate().toString()));
        colStartTime.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getStartTime().toString()));
        colEndTime.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getEndTime().toString()));

        courseComboBox.setItems(FXCollections.observableArrayList(courseService.getAllCourses()));
        courseComboBox.setConverter(new StringConverter<Course>() {
            @Override public String toString(Course course) { return course == null ? "" : course.getCourseName(); }
            @Override public Course fromString(String string) { return null; }
        });

        subjectComboBox.setItems(FXCollections.observableArrayList(subjectService.getAllSubjects()));
        subjectComboBox.setConverter(new StringConverter<Subject>() {
            @Override public String toString(Subject subject) { return subject == null ? "" : subject.getSubjectName(); }
            @Override public Subject fromString(String string) { return null; }
        });

        lecturerComboBox.setItems(FXCollections.observableArrayList(lecturerService.getAllLecturers()));
        lecturerComboBox.setConverter(new StringConverter<Lecturer>() {
            @Override public String toString(Lecturer lecturer) { return lecturer == null ? "" : lecturer.getName(); }
            @Override public Lecturer fromString(String string) { return null; }
        });

        classTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                selectedClass = newSelection;
                courseComboBox.setValue(newSelection.getCourse());
                subjectComboBox.setValue(newSelection.getSubject());
                lecturerComboBox.setValue(newSelection.getLecturer());
                datePicker.setValue(newSelection.getClassDate());
                startTimeField.setText(newSelection.getStartTime().toString());
                endTimeField.setText(newSelection.getEndTime().toString());
            }
        });

        loadClasses();
    }

    private void loadClasses() {
        classList.setAll(classScheduleService.getAllClassSchedules());
        classTable.setItems(classList);
    }

    @FXML
    public void handleAddClass() {
        LocalTime[] times = validateAndParseScheduleForm();
        if (times == null) {
            return;
        }
        try {
            ClassSchedule schedule = new ClassSchedule(courseComboBox.getValue(), subjectComboBox.getValue(), lecturerComboBox.getValue(), datePicker.getValue(), times[0], times[1]);
            classScheduleService.addClassSchedule(schedule);
            loadClasses();
            clearFields();
            ViewUtil.showInfo("Class Scheduled", "Class schedule added successfully.");
        } catch (Exception e) {
            ViewUtil.showError("Save Failed", e.getMessage());
        }
    }

    @FXML
    public void handleUpdateClass() {
        if (selectedClass == null) {
            ViewUtil.showWarning("Selection Required", "Please select a class schedule to update.");
            return;
        }
        LocalTime[] times = validateAndParseScheduleForm();
        if (times == null) {
            return;
        }
        try {
            selectedClass.setCourse(courseComboBox.getValue());
            selectedClass.setSubject(subjectComboBox.getValue());
            selectedClass.setLecturer(lecturerComboBox.getValue());
            selectedClass.setClassDate(datePicker.getValue());
            selectedClass.setStartTime(times[0]);
            selectedClass.setEndTime(times[1]);
            classScheduleService.updateClassSchedule(selectedClass);
            loadClasses();
            clearFields();
            ViewUtil.showInfo("Class Updated", "Class schedule updated successfully.");
        } catch (Exception e) {
            ViewUtil.showError("Update Failed", e.getMessage());
        }
    }

    private LocalTime[] validateAndParseScheduleForm() {
        if (courseComboBox.getValue() == null || subjectComboBox.getValue() == null || lecturerComboBox.getValue() == null || datePicker.getValue() == null) {
            ViewUtil.showWarning("Validation Error", "Course, subject, lecturer, and date are required.");
            return null;
        }
        try {
            LocalTime startTime = ValidationUtil.parseTime(startTimeField.getText());
            LocalTime endTime = ValidationUtil.parseTime(endTimeField.getText());
            if (!endTime.isAfter(startTime)) {
                ViewUtil.showWarning("Validation Error", "End time must be after start time.");
                return null;
            }
            return new LocalTime[]{startTime, endTime};
        } catch (DateTimeParseException e) {
            ViewUtil.showWarning("Invalid Time Format", "Please enter times in HH:mm format (for example, 09:00 and 11:00).");
            return null;
        }
    }

    @FXML
    public void handleDeleteClass() {
        if (selectedClass != null && ViewUtil.confirmDelete("class schedule")) {
            try {
                classScheduleService.deleteClassSchedule(selectedClass.getClassId());
                loadClasses();
                clearFields();
            } catch (Exception e) {
                ViewUtil.showError("Delete Failed", e.getMessage());
            }
        }
    }

    @FXML
    public void clearFields() {
        selectedClass = null;
        courseComboBox.setValue(null);
        subjectComboBox.setValue(null);
        lecturerComboBox.setValue(null);
        datePicker.setValue(null);
        startTimeField.clear();
        endTimeField.clear();
        classTable.getSelectionModel().clearSelection();
    }
}
