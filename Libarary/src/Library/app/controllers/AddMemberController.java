package Library.app.controllers;

import model.*;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;

import java.io.IOException;

public class AddMemberController {

    @FXML
    private TextField nameField;

    @FXML
    private TextField idField;

    @FXML
    private Label messageLabel;

    private Library library;

    @FXML
    public void initialize() {
        library = DataHandler.loadLibrary();

        // Press Enter on nameField to move to idField
        nameField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                idField.requestFocus(); // Move focus to ID field
            }
        });

        // Press Enter on idField to add member
        idField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                handleAddMember();
            }
        });
    }

    @FXML
    private void handleAddMember() {
        String name = nameField.getText().trim();
        String id = idField.getText().trim();

        if (name.isEmpty() || id.isEmpty()) {
            messageLabel.setText("Please enter both name and ID.");
            messageLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        if (library.findMember(id) != null) {
            messageLabel.setStyle("-fx-text-fill: red;");
            messageLabel.setText("Member with this ID already exists.");
            return;
        }

        library.addMember(name, id);

        DataHandler.saveLibrary(library);
        messageLabel.setStyle("-fx-text-fill: green;");
        messageLabel.setText("Member added successfully!");
        System.out.println("All Members in Library:");
        for (Member m : library.getMembers()) {
            System.out.println(" - " + m);
        }
        nameField.clear();
        idField.clear();
        nameField.requestFocus(); // Return focus to name field for next entry
    }

    @FXML
    private void handleBack(ActionEvent event) {
        switchScene((Node) event.getSource());
    }

    private void switchScene(Node node) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Library/app/views/admin_dashboard.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) node.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Library Management System");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            messageLabel.setText("Error loading scene!");
        }
    }
}