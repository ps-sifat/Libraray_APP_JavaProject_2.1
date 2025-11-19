package Library.app.controllers;

import model.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;

public class SearchBookController {

    private static final Logger logger = Logger.getLogger(SearchBookController.class.getName());

    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<String> searchTypeCombo;

    @FXML
    private TableView<Book> bookTable;

    @FXML
    private TableColumn<Book, String> itemIdColumn;

    @FXML
    private TableColumn<Book, String> titleColumn;

    @FXML
    private TableColumn<Book, String> authorColumn;

    @FXML
    private TableColumn<Book, String> categoryColumn;

    @FXML
    private TableColumn<Book, String> pagesColumn;

    @FXML
    private TableColumn<Book, String> publishDateColumn;

    @FXML
    private TableColumn<Book, String> statusColumn;

    @FXML
    private Label messageLabel;

    private Library library;
    private Member member;
    private ObservableList<Book> allBooks;

    public void initialize() {
        library = DataHandler.loadLibrary();

        searchTypeCombo.setItems(FXCollections.observableArrayList(
                "Title", "Author", "Category"
        ));
        searchTypeCombo.setValue("Title");

        itemIdColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getItemId()));

        titleColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getTitle()));

        authorColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(String.join(", ", cellData.getValue().getAuthors())));

        categoryColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getCategory()));

        pagesColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(String.valueOf(cellData.getValue().getNumberOfPages())));

        publishDateColumn.setCellValueFactory(cellData -> {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            return new SimpleStringProperty(cellData.getValue().getPublishDate().format(formatter));
        });

        statusColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getIsCheckedOut() ? "Checked Out" : "Available"));

        statusColumn.setCellFactory(column -> new TableCell<Book, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    if (item.equals("Available")) {
                        setStyle("-fx-text-fill: #4CAF50; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: #F44336; -fx-font-weight: bold;");
                    }
                }
            }
        });

        loadAllBooks();
    }

    public void setMember(Member member) {
        this.member = member;
    }

    private void loadAllBooks() {
        ArrayList<Book> books = library.getAllBooks();
        allBooks = FXCollections.observableArrayList(books);
        bookTable.setItems(allBooks);
        messageLabel.setText("Showing " + allBooks.size() + " book(s)");
        messageLabel.setStyle("-fx-text-fill: #2196F3;");
    }

    @FXML
    private void handleSearch(ActionEvent event) {
        performSearch();
    }

    @FXML
    private void handleKeyPressed(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            performSearch();
        }
    }

    private void performSearch() {
        String searchText = searchField.getText().trim();
        String searchType = searchTypeCombo.getValue();

        if (searchText.isEmpty()) {
            loadAllBooks();
            return;
        }

        ObservableList<Book> filteredBooks = FXCollections.observableArrayList();

        for (Book book : allBooks) {
            boolean match = false;
            switch (searchType) {
                case "Title":
                    match = book.getTitle().toLowerCase().contains(searchText.toLowerCase());
                    break;
                case "Author":
                    match = book.isAnAuthor(searchText);
                    break;
                case "Category":
                    match = book.getCategory().toLowerCase().contains(searchText.toLowerCase());
                    break;
            }
            if (match) {
                filteredBooks.add(book);
            }
        }

        bookTable.setItems(filteredBooks);
        if (filteredBooks.isEmpty()) {
            messageLabel.setText("No books found matching '" + searchText + "'");
            messageLabel.setStyle("-fx-text-fill: #FF9800;");
        } else {
            messageLabel.setText("Found " + filteredBooks.size() + " book(s) matching '" + searchText + "'");
            messageLabel.setStyle("-fx-text-fill: #4CAF50;");
        }
    }

    @FXML
    private void handleShowAll(ActionEvent event) {
        searchField.clear();
        loadAllBooks();
    }

    @FXML
    private void handleRefresh(ActionEvent event) {
        library = DataHandler.loadLibrary();
        loadAllBooks();
        messageLabel.setText("Data refreshed successfully!");
        messageLabel.setStyle("-fx-text-fill: #4CAF50;");
    }

    @FXML
    private void handleBorrowBook(ActionEvent event) {
        Book selectedBook = bookTable.getSelectionModel().getSelectedItem();

        if (selectedBook == null) {
            showError("Please select a book to borrow");
            return;
        }

        if (selectedBook.getIsCheckedOut()) {
            showError("This book is already checked out");
            return;
        }

        if (member == null) {
            showError("No member logged in");
            return;
        }

        try {
            library.checkOut(selectedBook.getItemId(), member.getMemberId());
            DataHandler.saveLibrary(library);

            loadAllBooks();

            messageLabel.setText("Book '" + selectedBook.getTitle() + "' borrowed successfully!");
            messageLabel.setStyle("-fx-text-fill: #4CAF50;");
        } catch (InvalidItemException | CheckedOutException e) {
            showError("Error borrowing book: " + e.getMessage());
        }
    }

    @FXML
    private void handleBack(ActionEvent event) {
        switchToMemberDashboard(event);
    }

    private void switchToMemberDashboard(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Library/app/views/member_dashboard.fxml"));
            Parent root = loader.load();

            MemberDashboardController controller = loader.getController();
            controller.setMember(member);

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Error loading member dashboard", e);
            showError("Error returning to dashboard!");
        }
    }

    private void showError(String message) {
        messageLabel.setText(message);
        messageLabel.setStyle("-fx-text-fill: #F44336;");
    }
}