package com.sams.controller;

import com.sams.util.UserSession;
import com.sams.util.ViewUtil;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;

public class LecturerDashboardController {

    @FXML private StackPane contentArea;
    @FXML private Label welcomeLabel;

    @FXML
    public void initialize() {
        if (welcomeLabel != null && UserSession.getCurrentLecturer() != null) {
            welcomeLabel.setText("Welcome, " + UserSession.getCurrentLecturer().getName());
        }
    }

    @FXML
    protected void handleLogout(ActionEvent event) {
        UserSession.clear();
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        ViewUtil.switchScene(stage, "/view/login.fxml", "SAMS Login");
    }

    @FXML
    protected void showMyClasses() {
        loadView("/view/my_classes.fxml");
    }

    @FXML
    protected void showMarkAttendance() {
        loadView("/view/mark_attendance.fxml");
    }

    @FXML
    protected void showReports() {
        loadView("/view/attendance_reports.fxml");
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
