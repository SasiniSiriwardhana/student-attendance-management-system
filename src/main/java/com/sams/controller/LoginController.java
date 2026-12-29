package com.sams.controller;

import com.sams.entity.Lecturer;
import com.sams.entity.User;
import com.sams.service.LecturerService;
import com.sams.service.UserService;
import com.sams.service.impl.LecturerServiceImpl;
import com.sams.service.impl.UserServiceImpl;
import com.sams.util.UserSession;
import com.sams.util.ValidationUtil;
import com.sams.util.ViewUtil;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    private final UserService userService = new UserServiceImpl();
    private final LecturerService lecturerService = new LecturerServiceImpl();

    @FXML
    protected void handleLogin(ActionEvent event) {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (ValidationUtil.isBlank(username) || password == null || password.isEmpty()) {
            showError("Please enter username and password.");
            return;
        }

        errorLabel.setVisible(false);
        User user = userService.authenticate(username.trim(), password);

        if (user != null) {
            Lecturer lecturer = null;
            if ("Lecturer".equalsIgnoreCase(user.getRole())) {
                lecturer = lecturerService.getLecturerByUserId(user.getUserId());
            }
            UserSession.setSession(user, lecturer);

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            if ("Admin".equalsIgnoreCase(user.getRole())) {
                ViewUtil.switchScene(stage, "/view/admin_dashboard.fxml", "Admin Dashboard - SAMS");
            } else if ("Lecturer".equalsIgnoreCase(user.getRole())) {
                ViewUtil.switchScene(stage, "/view/lecturer_dashboard.fxml", "Lecturer Dashboard - SAMS");
            } else {
                UserSession.clear();
                showError("Account role is not authorized to access this application.");
            }
        } else {
            passwordField.clear();
            showError("Invalid username or password.");
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }
}
