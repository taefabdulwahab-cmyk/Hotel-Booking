// Author: Raneem Alharbi
package com.hotel.controller;

import com.hotel.App;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import java.util.function.Predicate;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.stage.Window;

/**
 * LoginController - controls the Login window (View/Login.fxml).
 * Checks the username and password, then opens the Dashboard window.
 */
public class LoginController implements Initializable {

    // ---------- Controls from Login.fxml (linked by fx:id) ----------
    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Button loginButton;

    // Predicate (built-in functional interface): rules for the input
    private final Predicate<String> validUsername = u -> u.length() >= 3;
    private final Predicate<String> validPassword = p -> p.length() >= 4;

    /** Runs automatically after the FXML is loaded */
    @Override
    public void initialize(URL url, ResourceBundle rb) {

        // PROPERTY EVENT (binding): the Login button is disabled until both fields are filled
        loginButton.disableProperty().bind(
                usernameField.textProperty().isEmpty()
                .or(passwordField.textProperty().isEmpty()));

        // KEYBOARD EVENT (lambda): pressing Enter in the password field logs in
        passwordField.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) {
                login();
            }
        });
    }

    /** ACTION EVENT: the Login button (onAction in Login.fxml) */
    @FXML
    protected void handleLoginButtonAction(ActionEvent event) {
        login();
    }

    /** VALIDATION: checks the input, then opens the Dashboard (navigation) */
    private void login() {
        Window owner = loginButton.getScene().getWindow();
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        // 1) Empty fields
        if (username.isEmpty() || password.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, owner, "Form Error!",
                    "Please fill in all fields");
            return;
        }
        // 2) Username length (Predicate)
        if (!validUsername.test(username)) {
            showAlert(Alert.AlertType.ERROR, owner, "Form Error!",
                    "Username must be at least 3 characters");
            return;
        }
        // 3) Password length (Predicate)
        if (!validPassword.test(password)) {
            showAlert(Alert.AlertType.ERROR, owner, "Form Error!",
                    "Password must be at least 4 characters");
            return;
        }

        // NAVIGATION: open the Dashboard window
        try {
            App.setRoot("View/Dashboard");
        } catch (IOException | RuntimeException ex) {
            showAlert(Alert.AlertType.ERROR, owner, "Navigation Error",
                    "Could not open the Dashboard window.");
        }
    }

    /** Shows a message to the user in an Alert dialog */
    public static void showAlert(Alert.AlertType alertType, Window owner,
                                 String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.initOwner(owner);
        alert.show();
    }
}