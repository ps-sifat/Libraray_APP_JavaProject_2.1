package Library.app.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import model.*;

import java.io.IOException;
import java.util.stream.Collectors;

public class ViewBooksController {

    @FXML private TableView<Book> booksTable;
    @FXML private TableColumn<Book, String> idColumn;
    @FXML private TableColumn<Book, String> titleColumn;
    @FXML private TableColumn<Book, String> categoryColumn;
    @FXML private TableColumn<Book, String> authorsColumn;
    @FXML private TableColumn<Book, String> publisherColumn;
    @FXML private TableColumn<Book, Integer> pagesColumn;

    @FXML private TextField searchField;
    @FXML private Label messageLabel;

    private ObservableList<Book> allBooks; // store all books for filtering

    @FXML
    private void initialize() {
        Library library = DataHandler.loadLibrary();

        if (library == null) {
            messageLabel.setText("Library data not found!");
            return;
        }

        idColumn.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getItemId()));
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        authorsColumn.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleStringProperty(
                        String.join(", ", cell.getValue().getAuthors())
                ));
        publisherColumn.setCellValueFactory(new PropertyValueFactory<>("publisherName"));
        pagesColumn.setCellValueFactory(new PropertyValueFactory<>("numberOfPages"));

        allBooks = FXCollections.observableArrayList(library.getAllBooks());
        booksTable.setItems(allBooks);

        searchField.textProperty().addListener((obs, oldText, newText) -> filterBooks(newText));
    }

    private void filterBooks(String keyword) {
        if (allBooks == null) return;

        if (keyword == null || keyword.isEmpty()) {
            booksTable.setItems(allBooks);
            return;
        }

        String lower = keyword.toLowerCase();

        ObservableList<Book> filtered = FXCollections.observableArrayList(
                allBooks.stream()
                        .filter(book ->
                                book.getItemId().toLowerCase().contains(lower) ||
                                        book.getTitle().toLowerCase().contains(lower) ||
                                        book.getAuthors().stream().anyMatch(a -> a.toLowerCase().contains(lower))
                        )
                        .collect(Collectors.toList())
        );

        booksTable.setItems(filtered);
    }


    @FXML
    private void handleBack(ActionEvent event) {
        switchScene("/Library/app/views/admin_dashboard.fxml", event);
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
            if (messageLabel != null) {
                messageLabel.setText("Error loading scene!");
            }
        }
    }
}
