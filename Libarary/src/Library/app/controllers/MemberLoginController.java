package Library.app.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.*;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.*;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class MemberLoginController {

    private static final Logger logger = Logger.getLogger(MemberLoginController.class.getName());

    @FXML
    private TextField memberIdField;

    @FXML
    private Label messageLabel;

    private Library library;

    @FXML
    public void initialize() {
        library = DataHandler.loadLibrary();
    }

    @FXML
    private void handleLogin() {
        String id = memberIdField.getText().trim();

        if (id.isEmpty()) {
            messageLabel.setText("Please enter your Member ID.");
            messageLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
            return;
        }

        if (id.equals("admin1234")) {
            Member admin = new Member("Admin User", "admin1234");
            messageLabel.setText("Admin login successful!");
            messageLabel.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
            loadMemberDashboard(admin);
            return;
        }

        try {
            Member member = library.findMember(id);
            if (member == null) {
                messageLabel.setText("Member ID not found. Please check and try again.");
                messageLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                return;
            }

            messageLabel.setText("Login successful! Welcome, " + member.getName());
            messageLabel.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
            loadMemberDashboard(member);

        } catch (Exception e) {
            messageLabel.setText("An error occurred. Please try again.");
            messageLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
            logger.log(Level.SEVERE, "Login error", e);
        }
    }

    @FXML
    private void handleBack(ActionEvent event) {
        switchScene("/Library/app/views/library_main.fxml", (Node) event.getSource());
    }

    private void switchScene(String fxmlPath, Node node) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            Stage stage = (Stage) node.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Library Management System");
            stage.show();
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Error loading scene: " + fxmlPath, e);
            messageLabel.setText("Error loading scene!");
            messageLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
        }
    }

    private void loadMemberDashboard(Member member) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Library/app/views/member_dashboard.fxml"));
            Parent root = loader.load();

            MemberDashboardController controller = loader.getController();
            controller.setMember(member);

            Stage stage = (Stage) memberIdField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Library Management System - Member Dashboard");
            stage.show();
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Error loading member dashboard", e);
            messageLabel.setText("Error loading member dashboard!");
            messageLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
        }
    }
}