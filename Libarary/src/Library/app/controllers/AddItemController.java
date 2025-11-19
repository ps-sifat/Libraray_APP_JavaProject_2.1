package Library.app.controllers;


import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;

public class AddItemController {
    @FXML
    private Label messageLabel;
    @FXML
    private void handleBack(ActionEvent event) {
        switchScene("/Library/app/views/admin_dashboard.fxml", (Node) event.getSource());
    }
    @FXML
    private void handleAddBook(ActionEvent event) {
        switchScene("/Library/app/views/add_book.fxml", (Node) event.getSource());
    }

    @FXML
    private void handleAddPublication(ActionEvent event) {
        switchScene("/Library/app/views/add_publication.fxml", (Node) event.getSource());
    }

    private void switchScene(String fxmlPath, Node node) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            Stage stage = (Stage) node.getScene().getWindow();
            Scene scene = new Scene(root, 800, 600);
            stage.setScene(scene);
            stage.setTitle("Library Management System");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            if (messageLabel != null) {
                messageLabel.setText("Error loading scene!");
            }
        }
    }
}
