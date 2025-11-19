package Library.app.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class AdminDashboardController {

    @FXML
    private TextField adminIdField;

    @FXML
    private void handleBack(ActionEvent event) {
        switchScene("/Library/app/views/admin_login.fxml", event);
    }

    @FXML
    private void handleAddMember(ActionEvent event) {
        switchScene("/Library/app/views/add_member.fxml", event);
    }

    @FXML
    private void handleAddItem(ActionEvent event) {
        switchScene("/Library/app/views/add_item.fxml", event);
    }
    @FXML
    private void handleCheckInOutExtend(ActionEvent event){
        switchScene("/Library/app/views/manage_borrowing.fxml", event);
    }
    @FXML
    private void handleViewMembers(ActionEvent event) {
        switchScene("/Library/app/views/view_all_member.fxml", event);
    }

    @FXML
    private void handleViewBooks(ActionEvent event) {
        switchScene("/Library/app/views/view_books.fxml", event);
    }
    @FXML
    private void handleRecordHistory(ActionEvent event) {
        switchScene("/Library/app/views/admin_All_Check_Out_Record.fxml", event);
    }

    private void switchScene(String fxmlPath, ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Library Management System");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Error loading scene: " + fxmlPath);
        }
    }
}
