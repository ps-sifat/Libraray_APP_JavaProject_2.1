package Library.app.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import model.*;

import java.io.IOException;
import java.util.stream.Collectors;

public class ManageBorrowingController {

    @FXML private TableView<Book> booksTable;
    @FXML private TableColumn<Book, String> idColumn;
    @FXML private TableColumn<Book, String> titleColumn;
    @FXML private TableColumn<Book, String> authorsColumn;
    @FXML private TableColumn<Book, String> statusColumn;

    @FXML private TextField searchField;
    @FXML private Label messageLabel;

    private ObservableList<Book> allBooks;
    Library library;

    @FXML
    private void initialize() {
        library = DataHandler.loadLibrary();

        idColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getItemId()));
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        authorsColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(String.join(", ", c.getValue().getAuthors())));
        statusColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getIsCheckedOut() ? "Checked Out" : "Available"));

        allBooks = FXCollections.observableArrayList((java.util.Collection<? extends model.Book>) library.getAllBooks());
        booksTable.setItems(allBooks);

        searchField.textProperty().addListener((o, oldV, newV) -> filterBooks(newV));
    }

    private void refreshBookList() {
        library = DataHandler.loadLibrary();
        allBooks = FXCollections.observableArrayList((java.util.Collection<? extends model.Book>) library.getAllBooks());
        String currentSearch = searchField.getText();
        if (currentSearch == null || currentSearch.isEmpty()) {
            booksTable.setItems(allBooks);
        } else {
            filterBooks(currentSearch);
        }
    }

    private void filterBooks(String text) {
        if (text == null || text.isEmpty()) {
            booksTable.setItems(allBooks);
            return;
        }

        String lower = text.toLowerCase();

        ObservableList<Book> filtered = FXCollections.observableArrayList(
                allBooks.stream()
                        .filter(b -> b.getItemId().toLowerCase().contains(lower) ||
                                b.getTitle().toLowerCase().contains(lower) ||
                                b.getAuthors().stream().anyMatch(a -> a.toLowerCase().contains(lower))
                        )
                        .collect(Collectors.toList())
        );

        booksTable.setItems(filtered);
    }

    @FXML
    private void handleCheckOut(ActionEvent event) {
        Book selected = booksTable.getSelectionModel().getSelectedItem();
        if (selected == null) { 
            messageLabel.setText("Select a book to check out!"); 
            return; 
        }

        // Reload library to get fresh data
        library = DataHandler.loadLibrary();
        
        try {
            // Find the book in the fresh library data
            Book freshBook = (Book) library.findItem(selected.getItemId());
            
            if (freshBook.getIsCheckedOut()) { 
                messageLabel.setText("Book is already checked out!"); 
                refreshBookList();
                return; 
            }

            Member member = selectMember();
            if (member == null) { 
                messageLabel.setText("No member selected!"); 
                return; 
            }

            library.checkOut(selected.getItemId(), member.getMemberId());
            DataHandler.saveLibrary(library);
            refreshBookList();
            messageLabel.setText("Book checked out successfully to " + member.getName() + "!");
        } catch (Exception e) {
            messageLabel.setText("Check-out error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleCheckIn(ActionEvent event) {
        Book selected = booksTable.getSelectionModel().getSelectedItem();
        if (selected == null) { 
            messageLabel.setText("Select a book to check in!"); 
            return; 
        }
        
        // Reload library to get fresh data
        library = DataHandler.loadLibrary();
        
        try {
            // Find the book in the fresh library data
            Book freshBook = (Book) library.findItem(selected.getItemId());
            
            if (!freshBook.getIsCheckedOut()) { 
                messageLabel.setText("Book is already available!"); 
                refreshBookList();
                return; 
            }
            
            library.checkIn(selected.getItemId());
            DataHandler.saveLibrary(library);
            refreshBookList();
            messageLabel.setText("Book checked in successfully!");
        } catch (Exception e) {
            messageLabel.setText("Check-in error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleExtend(ActionEvent event) {
        Book selected = booksTable.getSelectionModel().getSelectedItem();
        if (selected == null) { 
            messageLabel.setText("Select a book first!"); 
            return; 
        }

        // Reload library to get fresh data
        library = DataHandler.loadLibrary();

        Member member = selectMember();
        if (member == null) { 
            messageLabel.setText("No member selected!"); 
            return; 
        }

        try {
            library.extendCheckOut(selected.getItemId(), member.getMemberId());
            DataHandler.saveLibrary(library);
            refreshBookList();
            messageLabel.setText("Book extended successfully for " + member.getName() + "!");
        } catch (Exception e) {
            messageLabel.setText("Extend error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private Member selectMember() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Library/app/views/select_member_dialog.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setScene(new Scene(root, 450, 500));
            stage.setTitle("Select Member");
            stage.initModality(javafx.stage.Modality.APPLICATION_MODAL);

            SelectMemberDialogController controller = loader.getController();

            stage.showAndWait();
            return controller.getSelectedMember();

        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Error selecting member: " + e.getMessage());
            return null;
        }
    }

    @FXML
    private void handleBack(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Library/app/views/admin_dashboard.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Library Management System - Admin Dashboard");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            messageLabel.setText("Error loading dashboard!");
        }
    }
}
