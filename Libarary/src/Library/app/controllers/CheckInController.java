package Library.app.controllers;

import model.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;

public class CheckInController {

    private static final Logger logger = Logger.getLogger(CheckInController.class.getName());

    @FXML
    private TableView<BorrowedBook> borrowedBooksTable;

    @FXML
    private TableColumn<BorrowedBook, String> titleColumn;

    @FXML
    private TableColumn<BorrowedBook, String> authorColumn;

    @FXML
    private TableColumn<BorrowedBook, String> borrowDateColumn;

    @FXML
    private TableColumn<BorrowedBook, String> dueDateColumn;

    @FXML
    private TableColumn<BorrowedBook, String> statusColumn;

    @FXML
    private Label messageLabel;

    @FXML
    private Label memberNameLabel;

    private Member member;
    private Library library;
    private ObservableList<BorrowedBook> borrowedBooks;

    public void initialize() {
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        authorColumn.setCellValueFactory(new PropertyValueFactory<>("author"));
        borrowDateColumn.setCellValueFactory(new PropertyValueFactory<>("borrowDate"));
        dueDateColumn.setCellValueFactory(new PropertyValueFactory<>("dueDate"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        statusColumn.setCellFactory(column -> new TableCell<BorrowedBook, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    if (item.equals("Overdue")) {
                        setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                    } else {
                        setStyle("");
                    }
                }
            }
        });
    }

    public void setMember(Member member) {
        this.member = member;
        if (memberNameLabel != null) {
            memberNameLabel.setText("Member: " + member.getName());
        }
        loadBorrowedBooks();
    }

    private void loadBorrowedBooks() {
        library = DataHandler.loadLibrary();
        borrowedBooks = FXCollections.observableArrayList();

        if (member == null) return;

        ArrayList<CheckOutRecord> records = library.getCheckOutRecordsForMember(member.getMemberId());
        
        if (records != null) {
            java.util.Set<String> processedItems = new java.util.HashSet<>();
            
            for (int i = records.size() - 1; i >= 0; i--) {
                CheckOutRecord record = records.get(i);
                String itemId = record.getItemId();
                
                if (processedItems.contains(itemId)) continue;
                
                if ("CHECKOUT".equals(record.getStatus()) || "EXTENDED".equals(record.getStatus())) {
                    try {
                        Item item = library.findItem(itemId);
                        if (item.getIsCheckedOut()) {
                            borrowedBooks.add(new BorrowedBook(
                                record.getItemId(),
                                record.getItemName(),
                                String.join(", ", item.getAuthors()),
                                record.getCheckOutTime(),
                                record.getExpectedCheckInTime(),
                                record.isOverdue()
                            ));
                            processedItems.add(itemId);
                        }
                    } catch (InvalidItemException e) {
                        logger.log(Level.WARNING, "Item not found: " + itemId, e);
                    }
                }
            }
        }

        borrowedBooksTable.setItems(borrowedBooks);
        updateMessage();
    }

    private void updateMessage() {
        long overdueCount = borrowedBooks.stream()
                .filter(b -> b.getStatus().equals("Overdue"))
                .count();

        if (overdueCount > 0) {
            messageLabel.setText("You have " + overdueCount + " overdue book(s)!");
            messageLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
        } else {
            messageLabel.setText("You have " + borrowedBooks.size() + " borrowed book(s)");
            messageLabel.setStyle("-fx-text-fill: #4CAF50;");
        }
    }
    @FXML
    private void handleRenewBook(ActionEvent event) {
        BorrowedBook selectedBook = borrowedBooksTable.getSelectionModel().getSelectedItem();

        if (selectedBook == null) {
            showAlert("No Selection", "Please select a book to renew");
            return;
        }

        if (selectedBook.getStatus().equals("Overdue")) {
            showAlert("Cannot Renew", "Cannot renew overdue books. Please return it first.");
            return;
        }

        try {
            library.extendCheckOut(selectedBook.getItemId(), member.getMemberId());
            DataHandler.saveLibrary(library);
            loadBorrowedBooks();
            showAlert("Success", "Book renewed successfully!");
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error renewing book", e);
            showAlert("Error", "Failed to renew book: " + e.getMessage());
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
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Error loading member dashboard", e);
            showAlert("Error", "Error returning to dashboard!");
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public static class BorrowedBook {
        private String itemId;
        private String title;
        private String author;
        private LocalDateTime borrowDate;
        private LocalDateTime dueDate;
        private boolean isOverdue;

        public BorrowedBook(String itemId, String title, String author, LocalDateTime checkOutTime, 
                           LocalDateTime expectedCheckInTime, boolean isOverdue) {
            this.itemId = itemId;
            this.title = title;
            this.author = author;
            this.borrowDate = checkOutTime;
            this.dueDate = expectedCheckInTime;
            this.isOverdue = isOverdue;
        }

        public String getItemId() { return itemId; }
        public String getTitle() { return title; }
        public String getAuthor() { return author; }
        
        public String getBorrowDate() { 
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
            return borrowDate.format(formatter); 
        }
        
        public String getDueDate() { 
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
            return dueDate.format(formatter); 
        }

        public String getStatus() {
            return isOverdue ? "Overdue" : "Active";
        }
    }
}