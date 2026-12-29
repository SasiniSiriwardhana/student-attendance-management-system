package com.sams.controller;

import com.sams.entity.Attendance;
import com.sams.entity.Course;
import com.sams.entity.Student;
import com.sams.service.AttendanceService;
import com.sams.service.CourseService;
import com.sams.service.StudentService;
import com.sams.service.impl.AttendanceServiceImpl;
import com.sams.service.impl.CourseServiceImpl;
import com.sams.service.impl.StudentServiceImpl;
import com.sams.util.CsvExportUtil;
import com.sams.util.ValidationUtil;
import com.sams.util.ViewUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import javafx.util.StringConverter;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public class AttendanceReportsController {

    private static final double LOW_ATTENDANCE_THRESHOLD = 80.0;

    @FXML private ComboBox<Student> studentComboBox;
    @FXML private ComboBox<Course> courseComboBox;
    @FXML private DatePicker fromDatePicker;
    @FXML private DatePicker toDatePicker;
    @FXML private Label summaryLabel;

    @FXML private TableView<Attendance> reportTable;
    @FXML private TableColumn<Attendance, String> colDate;
    @FXML private TableColumn<Attendance, String> colCourse;
    @FXML private TableColumn<Attendance, String> colSubject;
    @FXML private TableColumn<Attendance, String> colStudent;
    @FXML private TableColumn<Attendance, String> colStatus;
    @FXML private TableColumn<Attendance, String> colRemarks;

    private final AttendanceService attendanceService = new AttendanceServiceImpl();
    private final StudentService studentService = new StudentServiceImpl();
    private final CourseService courseService = new CourseServiceImpl();

    private final ObservableList<Attendance> reportList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colDate.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getClassSchedule().getClassDate().toString()));
        colCourse.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getClassSchedule().getCourse().getCourseCode()));
        colSubject.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getClassSchedule().getSubject().getSubjectName()));
        colStudent.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getStudent().getName()));
        colStatus.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getStatus()));
        colRemarks.setCellValueFactory(cellData -> new SimpleStringProperty(
                cellData.getValue().getRemarks() != null ? cellData.getValue().getRemarks() : ""));

        studentComboBox.setItems(FXCollections.observableArrayList(studentService.getAllStudents()));
        studentComboBox.setConverter(new StringConverter<>() {
            @Override public String toString(Student s) { return s == null ? "" : s.getName(); }
            @Override public Student fromString(String string) { return null; }
        });

        courseComboBox.setItems(FXCollections.observableArrayList(courseService.getAllCourses()));
        courseComboBox.setConverter(new StringConverter<>() {
            @Override public String toString(Course c) { return c == null ? "" : c.getCourseName(); }
            @Override public Course fromString(String string) { return null; }
        });

        loadAllReports();
    }

    private void loadAllReports() {
        List<Attendance> all = attendanceService.getAllAttendances();
        reportList.setAll(all);
        reportTable.setItems(reportList);
        updateSummary(all);
    }

    private void updateSummary(List<Attendance> records) {
        if (records.isEmpty()) {
            summaryLabel.setText("No attendance records found.");
            summaryLabel.getStyleClass().remove("low-attendance-warning");
            return;
        }
        long present = records.stream().filter(a -> "PRESENT".equalsIgnoreCase(a.getStatus())).count();
        long late = records.stream().filter(a -> "LATE".equalsIgnoreCase(a.getStatus())).count();
        long excused = records.stream().filter(a -> "EXCUSED".equalsIgnoreCase(a.getStatus())).count();
        long absent = records.stream().filter(a -> "ABSENT".equalsIgnoreCase(a.getStatus())).count();
        double percentage = attendanceService.calculateAttendancePercentage(records);
        String text = String.format(
                "Total: %d  |  Present: %d  |  Late: %d  |  Excused: %d  |  Absent: %d  |  Rate: %.1f%%",
                records.size(), present, late, excused, absent, percentage);
        if (percentage < LOW_ATTENDANCE_THRESHOLD) {
            text += "  |  Warning: Below 80% threshold";
            if (!summaryLabel.getStyleClass().contains("low-attendance-warning")) {
                summaryLabel.getStyleClass().add("low-attendance-warning");
            }
        } else {
            summaryLabel.getStyleClass().remove("low-attendance-warning");
        }
        summaryLabel.setText(text);
    }

    @FXML
    public void handleGenerateReport() {
        Student selStudent = studentComboBox.getValue();
        Course selCourse = courseComboBox.getValue();
        LocalDate fromDate = fromDatePicker.getValue();
        LocalDate toDate = toDatePicker.getValue();

        if (!ValidationUtil.isValidDateRange(fromDate, toDate)) {
            ViewUtil.showWarning("Invalid Date Range", "The 'From' date cannot be after the 'To' date.");
            return;
        }

        List<Attendance> filtered = attendanceService.getFilteredAttendance(
                selStudent != null ? selStudent.getStudentId() : null,
                selCourse != null ? selCourse.getCourseId() : null,
                fromDate,
                toDate
        );

        reportList.setAll(filtered);
        updateSummary(filtered);
    }

    @FXML
    public void handleClearFilters() {
        studentComboBox.setValue(null);
        courseComboBox.setValue(null);
        fromDatePicker.setValue(null);
        toDatePicker.setValue(null);
        loadAllReports();
    }

    @FXML
    public void handleExportCsv() {
        if (reportList.isEmpty()) {
            ViewUtil.showWarning("No Data", "There are no attendance records to export.");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Attendance Report as CSV");
        fileChooser.setInitialFileName("attendance_report.csv");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));

        File file = fileChooser.showSaveDialog(reportTable.getScene().getWindow());
        if (file != null) {
            try {
                CsvExportUtil.exportAttendanceToCsv(reportList, file);
                ViewUtil.showInfo("Export Complete", "Report saved to:\n" + file.getAbsolutePath());
            } catch (IOException e) {
                ViewUtil.showError("Export Failed", "Could not write CSV file: " + e.getMessage());
            }
        }
    }
}
