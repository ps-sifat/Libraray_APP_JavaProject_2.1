package Library.app.controllers;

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
import javafx.stage.Stage;
import model.*;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;

public class RecordsController {

    private static final Logger logger = Logger.getLogger(RecordsController.class.getName());

    @FXML
    private TableView<RecordDisplay> recordsTable;

    @FXML
    private TableColumn<RecordDisplay, String> itemIdColumn;

    @FXML
    private TableColumn<RecordDisplay, String> itemNameColumn;

    @FXML
    private TableColumn<RecordDisplay, String> actionTimeColumn;

    @FXML
    private TableColumn<RecordDisplay, String> statusColumn;

    @FXML
    private TableColumn<RecordDisplay, String> overdueColumn;

    @FXML
    private Label memberNameLabel;

    @FXML
    private Label totalBorrowedLabel;

    @FXML
    private Label currentlyBorrowedLabel;

    @FXML
    private Label overdueCountLabel;

    @FXML
    private Label messageLabel;

    private Library library;
    private Member member;

    public void initialize() {
        System.out.println("RecordsController initialized");
        library = DataHandler.loadLibrary();
        System.out.println("Library loaded: " + (library != null));

        // Initialize table columns
        itemIdColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getItemId()));

        itemNameColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getItemName()));

        actionTimeColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getActionTime()));

        statusColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getStatus()));

        overdueColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getOverdue()));

        statusColumn.setCellFactory(column -> new TableCell<RecordDisplay, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    switch (item) {
                        case "CHECKOUT":
                            setStyle("-fx-text-fill: #FF9800; -fx-font-weight: bold;");
                            break;
                        case "CHECKIN":
                            setStyle("-fx-text-fill: #4CAF50; -fx-font-weight: bold;");
                            break;
                        case "EXTENDED":
                            setStyle("-fx-text-fill: #2196F3; -fx-font-weight: bold;");
                            break;
                        default:
                            setStyle("");
                    }
                }
            }
        });

        overdueColumn.setCellFactory(column -> new TableCell<RecordDisplay, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    if (item.equals("Yes")) {
                        setStyle("-fx-text-fill: #F44336; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: #4CAF50;");
                    }
                }
            }
        });
    }

    public void setMember(Member member) {
        this.member = member;
        System.out.println("Member set in RecordsController: " + (member != null ? member.getName() + " (" + member.getMemberId() + ")" : "null"));
        if (member != null) {
            memberNameLabel.setText("Member: " + member.getName() + " (ID: " + member.getMemberId() + ")");
            loadRecords();
        }
    }

    private void loadRecords() {
        System.out.println("Loading records...");
        if (library == null || member == null) {
            System.out.println("Cannot load records: library=" + library + ", member=" + member);
            messageLabel.setText("Unable to load records.");
            messageLabel.setStyle("-fx-text-fill: #F44336;");
            return;
        }

        System.out.println("Getting records for member: " + member.getMemberId());
        ArrayList<CheckOutRecord> records = library.getCheckOutRecordsForMember(member.getMemberId());
        System.out.println("Records retrieved: " + (records != null ? records.size() : "null"));

        if (records == null || records.isEmpty()) {
            totalBorrowedLabel.setText("0");
            currentlyBorrowedLabel.setText("0");
            overdueCountLabel.setText("0");
            messageLabel.setText("No borrowing records found. Start borrowing books to see your history!");
            messageLabel.setStyle("-fx-text-fill: #FF9800;");
            recordsTable.setItems(FXCollections.observableArrayList());
            return;
        }

        ObservableList<RecordDisplay> displayRecords = FXCollections.observableArrayList();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        int totalRecords = 0;
        int currentlyBorrowed = 0;
        int overdueCount = 0;

        for (CheckOutRecord rec : records) {
            totalRecords++;

            boolean isCheckout = rec.getStatus().equalsIgnoreCase("CHECKOUT") ||
                    rec.getStatus().equalsIgnoreCase("EXTENDED");
            boolean isOverdue = rec.isOverdue();

            if (isCheckout) currentlyBorrowed++;
            if (isOverdue) overdueCount++;

            String actionTime = rec.getActionTime().format(dtf);
            String overdue = isOverdue ? "Yes" : "No";

            displayRecords.add(new RecordDisplay(
                    rec.getItemId(),
                    rec.getItemName(),
                    actionTime,
                    rec.getStatus(),
                    overdue
            ));
        }

        recordsTable.setItems(displayRecords);
        totalBorrowedLabel.setText(String.valueOf(totalRecords));
        currentlyBorrowedLabel.setText(String.valueOf(currentlyBorrowed));
        overdueCountLabel.setText(String.valueOf(overdueCount));

        messageLabel.setText("Showing all " + totalRecords + " record(s)");
        messageLabel.setStyle("-fx-text-fill: #2196F3;");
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
            stage.setTitle("Library Management System");
            stage.show();
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Error loading member dashboard", e);
            messageLabel.setText("Error returning to dashboard!");
            messageLabel.setStyle("-fx-text-fill: #F44336;");
        }
    }

    // Display class for TableView
    public static class RecordDisplay {
        private final String itemId;
        private final String itemName;
        private final String actionTime;
        private final String status;
        private final String overdue;

        public RecordDisplay(String itemId, String itemName, String actionTime,
                             String status, String overdue) {
            this.itemId = itemId;
            this.itemName = itemName;
            this.actionTime = actionTime;
            this.status = status;
            this.overdue = overdue;
        }

        public String getItemId() { return itemId; }
        public String getItemName() { return itemName; }
        public String getActionTime() { return actionTime; }
        public String getStatus() { return status; }
        public String getOverdue() { return overdue; }
    }
}