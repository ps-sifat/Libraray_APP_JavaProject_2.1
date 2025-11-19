package Library.app.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.DataHandler;
import model.Library;
import model.Publication;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;

public class AddPublicationController {

    @FXML private TextField titleField;
    @FXML private TextField categoryField;
    @FXML private TextField authorsField;
    @FXML private DatePicker publishDatePicker;
    @FXML private TextField publisherField;
    @FXML private Label messageLabel;

    private Library library;

    // Optional: can be called by previous controller
    public void setLibrary(Library library) {
        this.library = library;
    }

    @FXML
    private void initialize() {
        if (library == null) {
            library = DataHandler.loadLibrary();
        }
        messageLabel.setText("");
    }

    @FXML
    private void handleAddPublication(ActionEvent event) {
        try {
            String title = titleField.getText().trim();
            String category = categoryField.getText().trim();
            String authorsText = authorsField.getText().trim();
            LocalDate publishDate = publishDatePicker.getValue();
            String publisher = publisherField.getText().trim();

            if (title.isEmpty() || category.isEmpty() || authorsText.isEmpty() ||
                    publishDate == null || publisher.isEmpty()) {
                messageLabel.setText("All fields are required.");
                return;
            }

            ArrayList<String> authors = new ArrayList<>(Arrays.asList(authorsText.split(",")));

            Publication pub = new Publication(title, category, authors, publishDate,publisher);
            library.addItem(pub);
            DataHandler.saveLibrary(library);

            messageLabel.setText("Publication added successfully!");
            clearFields();

        } catch (Exception e) {
            messageLabel.setText("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void clearFields() {
        titleField.clear();
        categoryField.clear();
        authorsField.clear();
        publishDatePicker.setValue(null);
        publisherField.clear();
    }

    @FXML
    private void handleBack(ActionEvent event) {
        switchScene("/Library/app/views/add_item.fxml", event);
    }

    private void switchScene(String fxmlPath, ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            Object controller = loader.getController();
            // Pass library if next controller has setLibrary()
            try {
                controller.getClass()
                        .getMethod("setLibrary", Library.class)
                        .invoke(controller, this.library);
            } catch (NoSuchMethodException ignored) {}

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            messageLabel.setText("Error loading page.");
            e.printStackTrace();
        } catch (Exception e) {
            messageLabel.setText("Unexpected error.");
            e.printStackTrace();
        }
    }
}
