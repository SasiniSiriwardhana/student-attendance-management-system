package com.sams.controller;

import com.sams.util.UserSession;
import com.sams.util.ViewUtil;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;

public class AdminDashboardController {

    @FXML private StackPane contentArea;

    @FXML
    protected void handleLogout(ActionEvent event) {
        UserSession.clear();
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        ViewUtil.switchScene(stage, "/view/login.fxml", "SAMS Login");
    }

    @FXML protected void showCourses() {
        loadView("/view/course_management.fxml");
    }

    @FXML protected void showStudents() {
        loadView("/view/student_management.fxml");
    }

    @FXML protected void showLecturers() {
        loadView("/view/lecturer_management.fxml");
    }

    @FXML protected void showSchedule() {
        loadView("/view/class_management.fxml");
    }

    private void loadView(String fxmlPath) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
            contentArea.getChildren().setAll(root);
        } catch (IOException e) {
            ViewUtil.showError("Navigation Error", "Unable to load screen: " + fxmlPath);
        }
    }
}
