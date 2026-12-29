package com.sams.controller;

import com.sams.entity.ClassSchedule;
import com.sams.entity.Lecturer;
import com.sams.service.ClassScheduleService;
import com.sams.service.impl.ClassScheduleServiceImpl;
import com.sams.util.UserSession;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.util.List;

public class MyClassesController {

    @FXML private Label lecturerInfoLabel;
    @FXML private TableView<ClassSchedule> myClassesTable;
    @FXML private TableColumn<ClassSchedule, String> colCourse;
    @FXML private TableColumn<ClassSchedule, String> colSubject;
    @FXML private TableColumn<ClassSchedule, String> colDate;
    @FXML private TableColumn<ClassSchedule, String> colStartTime;
    @FXML private TableColumn<ClassSchedule, String> colEndTime;

    private final ClassScheduleService classScheduleService = new ClassScheduleServiceImpl();
    private final ObservableList<ClassSchedule> classList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colCourse.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getCourse() != null ? c.getValue().getCourse().getCourseCode() + " - " + c.getValue().getCourse().getCourseName() : ""));
        colSubject.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getSubject() != null ? c.getValue().getSubject().getSubjectName() : ""));
        colDate.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getClassDate().toString()));
        colStartTime.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStartTime().toString()));
        colEndTime.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEndTime().toString()));

        loadMyClasses();
    }

    @FXML
    public void handleRefresh() {
        loadMyClasses();
    }

    private void loadMyClasses() {
        Lecturer currentLecturer = UserSession.getCurrentLecturer();
        List<ClassSchedule> schedules;
        if (currentLecturer != null) {
            lecturerInfoLabel.setText("Assigned classes for " + currentLecturer.getName() + " (" + currentLecturer.getEmployeeId() + ")");
            schedules = classScheduleService.getClassSchedulesByLecturerId(currentLecturer.getLecturerId());
        } else {
            lecturerInfoLabel.setText("No lecturer profile linked to this account.");
            schedules = List.of();
        }
        classList.setAll(schedules);
        myClassesTable.setItems(classList);
    }
}
