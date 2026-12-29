package com.sams.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ViewUtil {
    private static final Logger LOGGER = Logger.getLogger(ViewUtil.class.getName());
    private static final String STYLESHEET_PATH = "/css/styles.css";

    private ViewUtil() {}

    public static void applyStylesheet(Scene scene) {
        URL cssUrl = ViewUtil.class.getResource(STYLESHEET_PATH);
        if (cssUrl != null && !scene.getStylesheets().contains(cssUrl.toExternalForm())) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }
    }

    public static void switchScene(Stage stage, String fxmlPath, String title) {
        URL resource = ViewUtil.class.getResource(fxmlPath);
        if (resource == null) {
            LOGGER.log(Level.SEVERE, "FXML resource not found: {0}", fxmlPath);
            showError("Navigation Error", "View resource not found: " + fxmlPath);
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(resource);
            Parent root = loader.load();
            Scene scene = new Scene(root, 1024, 768);
            applyStylesheet(scene);
            stage.setTitle(title);
            stage.setScene(scene);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to load view: " + fxmlPath, e);
            showError("Navigation Error", "Could not open view: " + fxmlPath);
        }
    }

    public static void showInfo(String title, String message) {
        showAlert(Alert.AlertType.INFORMATION, title, message);
    }

    public static void showWarning(String title, String message) {
        showAlert(Alert.AlertType.WARNING, title, message);
    }

    public static void showError(String title, String message) {
        showAlert(Alert.AlertType.ERROR, title, message);
    }

    public static boolean confirmDelete(String itemName) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Delete");
        alert.setHeaderText(null);
        alert.setContentText("Are you sure you want to delete this " + itemName + "?");
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    private static void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
