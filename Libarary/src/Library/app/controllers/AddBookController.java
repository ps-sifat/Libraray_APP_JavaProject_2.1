package Library.app.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.DataHandler;
import model.Library;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;

public class AddBookController {

    @FXML private TextField titleField;
    @FXML private TextField categoryField;
    @FXML private TextField authorsField;
    @FXML private TextField publisherField;
    @FXML private TextField pagesField;
    @FXML private Label messageLabel;

    private Library library;


    public void setLibrary(Library library) {
        this.library = library;
    }

    @FXML
    private void initialize() {
        if (library == null) {
            library = DataHandler.loadLibrary();
        }
    }

    @FXML
    private void handleAddBook(ActionEvent event) {
        try {
            String title = titleField.getText().trim();
            String category = categoryField.getText().trim();
            String publisher = publisherField.getText().trim();
            String pagesText = pagesField.getText().trim();
            String authorsText = authorsField.getText().trim();

            if (title.isEmpty() || category.isEmpty() || publisher.isEmpty() ||
                    pagesText.isEmpty() || authorsText.isEmpty()) {
                messageLabel.setText("All fields are required.");
                return;
            }

            int pages;
            try {
                pages = Integer.parseInt(pagesText);
            } catch (NumberFormatException ex) {
                messageLabel.setText("Pages must be a number.");
                return;
            }

            ArrayList<String> authors = new ArrayList<>(Arrays.asList(authorsText.split(",")));

            library.addBook(title, category, authors, LocalDate.now(), publisher, pages);
            DataHandler.saveLibrary(library);

            messageLabel.setText("Book added successfully!");
            System.out.println(title);
            clearFields();

        } catch (Exception e) {
            messageLabel.setText("Error adding book: " + e.getMessage());
        }
    }

    private void clearFields() {
        titleField.clear();
        categoryField.clear();
        authorsField.clear();
        publisherField.clear();
        pagesField.clear();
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

            try {
                controller.getClass()
                        .getMethod("setLibrary", Library.class)
                        .invoke(controller, this.library);
            } catch (NoSuchMethodException ignored) {
            }

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            messageLabel.setText("Could not open page.");
            e.printStackTrace();
        } catch (Exception e) {
            messageLabel.setText("Unexpected error.");
            e.printStackTrace();
        }
    }
}
