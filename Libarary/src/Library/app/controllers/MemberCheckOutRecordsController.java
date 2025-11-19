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
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import model.*;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;

public class MemberCheckOutRecordsController {

    private static final Logger logger = Logger.getLogger(MemberCheckOutRecordsController.class.getName());

    @FXML private Label lblMemberInfo;
    @FXML private Label lblTotalBorrowed;
    @FXML private Label lblCurrentlyBorrowed;
    @FXML private Label lblOverdueCount;
    @FXML private ComboBox<String> filterCombo;
    @FXML private TableView<CheckOutRecordDisplay> tableRecords;
    @FXML private TableColumn<CheckOutRecordDisplay, String> colItemId;
    @FXML private TableColumn<CheckOutRecordDisplay, String> colItemName;
    @FXML private TableColumn<CheckOutRecordDisplay, String> colActionTime;
    @FXML private TableColumn<CheckOutRecordDisplay, String> colStatus;
    @FXML private TableColumn<CheckOutRecordDisplay, String> colDueDate;
    @FXML private TableColumn<CheckOutRecordDisplay, String> colOverdue;
    @FXML private Label messageLabel;

    private Library library;
    private Member member;
    private ArrayList<CheckOutRecord> allRecords;

    @FXML
    public void initialize() {
        library = DataHandler.loadLibrary();

        logger.info("MemberCheckOutRecordsController initialized");
        logger.info("Library loaded: " + (library != null));

        setupTableColumns();
        setupFilterCombo();
    }

    private void setupTableColumns() {
        colItemId.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getItemId()));
        colItemName.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getItemName()));
        colActionTime.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getActionTime()));
        colStatus.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getStatus()));
        colDueDate.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getDueDate()));
        colOverdue.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getOverdue()));

        // Style status column
        colStatus.setCellFactory(column -> new TableCell<CheckOutRecordDisplay, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    switch (item.toUpperCase()) {
                        case "CHECKOUT" -> setStyle("-fx-text-fill: #FF9800; -fx-font-weight: bold;");
                        case "CHECKIN" -> setStyle("-fx-text-fill: #4CAF50; -fx-font-weight: bold;");
                        case "EXTENDED" -> setStyle("-fx-text-fill: #2196F3; -fx-font-weight: bold;");
                        default -> setStyle("");
                    }
                }
            }
        });

        // Style overdue column
        colOverdue.setCellFactory(column -> new TableCell<CheckOutRecordDisplay, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    if ("Yes".equalsIgnoreCase(item)) {
                        setStyle("-fx-text-fill: #F44336; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: #4CAF50;");
                    }
                }
            }
        });
    }

    private void setupFilterCombo() {
        filterCombo.setItems(FXCollections.observableArrayList(
                "All", "Checked Out", "Checked In", "Extended", "Overdue"
        ));
        filterCombo.setValue("All");
        filterCombo.setOnAction(e -> {
            if (member != null) {
                loadRecords();
            }
        });
    }

    public void setMember(Member member) {
        this.member = member;
        logger.info("Member set: " + (member != null ? member.getName() + " (" + member.getMemberId() + ")" : "null"));
        loadMemberInfoAndRecords();
    }

    private void loadMemberInfoAndRecords() {
        if (member == null) {
            lblMemberInfo.setText("No member logged in");
            tableRecords.setItems(FXCollections.observableArrayList());
            updateStatistics(0, 0, 0);
            messageLabel.setText("Please log in to view checkout records.");
            messageLabel.setStyle("-fx-text-fill: #FF9800;");
            return;
        }

        lblMemberInfo.setText("Member: " + member.getName() + " (ID: " + member.getMemberId() + ")");
        loadRecords();
    }

    private void loadRecords() {
        if (library == null || member == null) {
            logger.warning("Cannot load records: library or member is null");
            return;
        }

        logger.info("Loading records for member: " + member.getMemberId());
        allRecords = library.getCheckOutRecordsForMember(member.getMemberId());

        if (allRecords == null) {
            logger.info("No records found, initializing empty list");
            allRecords = new ArrayList<>();
        } else {
            logger.info("Found " + allRecords.size() + " total records");
        }

        String filter = filterCombo.getValue();
        if (filter == null) filter = "All";

        logger.info("Applying filter: " + filter);

        ObservableList<CheckOutRecordDisplay> displayRecords = FXCollections.observableArrayList();

        int totalRecords = 0;
        int currentlyBorrowed = 0;
        int overdueCount = 0;

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        for (CheckOutRecord rec : allRecords) {
            logger.fine("Processing record: " + rec.getItemId() + " - " + rec.getItemName() + " - " + rec.getStatus());
            totalRecords++;

            boolean isCheckout = rec.getStatus().equalsIgnoreCase("CHECKOUT") ||
                    rec.getStatus().equalsIgnoreCase("EXTENDED");
            boolean isOverdue = rec.isOverdue();

            if (isCheckout) currentlyBorrowed++;
            if (isOverdue) overdueCount++;

            boolean shouldAdd = switch (filter) {
                case "All" -> true;
                case "Checked Out" -> rec.getStatus().equalsIgnoreCase("CHECKOUT");
                case "Checked In" -> rec.getStatus().equalsIgnoreCase("CHECKIN");
                case "Extended" -> rec.getStatus().equalsIgnoreCase("EXTENDED");
                case "Overdue" -> isOverdue;
                default -> false;
            };

            if (shouldAdd) {
                String actionTime = rec.getActionTime().format(dtf);
                String dueDate = isCheckout ? calculateDueDate(rec).format(dtf) : "N/A";
                String overdue = isOverdue ? "Yes" : "No";

                displayRecords.add(new CheckOutRecordDisplay(
                        rec.getItemId(),
                        rec.getItemName(),
                        actionTime,
                        rec.getStatus(),
                        dueDate,
                        overdue,
                        rec
                ));
            }
        }

        logger.info("Displaying " + displayRecords.size() + " records after filtering");
        tableRecords.setItems(displayRecords);
        updateStatistics(totalRecords, currentlyBorrowed, overdueCount);

        if (totalRecords == 0) {
            messageLabel.setText("No checkout records found. Borrow some books to see records here!");
            messageLabel.setStyle("-fx-text-fill: #FF9800;");
        } else if (displayRecords.isEmpty()) {
            messageLabel.setText("No records match the selected filter. Try 'All' to see all records.");
            messageLabel.setStyle("-fx-text-fill: #FF9800;");
        } else {
            messageLabel.setText("Showing " + displayRecords.size() + " of " + totalRecords + " total record(s)");
            messageLabel.setStyle("-fx-text-fill: #2196F3;");
        }
    }

    private LocalDateTime calculateDueDate(CheckOutRecord rec) {
        // Due date is 1 week from checkout, or 2 weeks if extended (simplified)
        LocalDateTime checkoutTime = rec.getActionTime();
        return checkoutTime.plusWeeks(1);
    }

    private void updateStatistics(int total, int borrowed, int overdue) {
        lblTotalBorrowed.setText(String.valueOf(total));
        lblCurrentlyBorrowed.setText(String.valueOf(borrowed));
        lblOverdueCount.setText(String.valueOf(overdue));
    }

    @FXML
    private void handleRefresh(ActionEvent event) {
        logger.info("Refresh button clicked");
        library = DataHandler.loadLibrary();

        if (member != null) {
            loadRecords();
            messageLabel.setText("Records refreshed successfully!");
            messageLabel.setStyle("-fx-text-fill: #4CAF50;");
        } else {
            messageLabel.setText("No member logged in. Cannot refresh records.");
            messageLabel.setStyle("-fx-text-fill: #F44336;");
        }
    }

    @FXML
    private void handleCheckIn(ActionEvent event) {
        CheckOutRecordDisplay selected = tableRecords.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showError("Please select a record to check in");
            return;
        }

        if (!selected.getStatus().equalsIgnoreCase("CHECKOUT") &&
                !selected.getStatus().equalsIgnoreCase("EXTENDED")) {
            showError("This item is not currently checked out");
            return;
        }

        try {
            library.checkIn(selected.getItemId());
            DataHandler.saveLibrary(library);
            loadRecords();
            messageLabel.setText("Item '" + selected.getItemName() + "' checked in successfully!");
            messageLabel.setStyle("-fx-text-fill: #4CAF50;");
        } catch (InvalidItemException | CheckedOutException e) {
            showError("Error checking in: " + e.getMessage());
        }
    }

    @FXML
    private void handleExtend(ActionEvent event) {
        CheckOutRecordDisplay selected = tableRecords.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showError("Please select a record to extend");
            return;
        }

        if (!selected.getStatus().equalsIgnoreCase("CHECKOUT")) {
            showError("Can only extend items that are currently checked out");
            return;
        }

        try {
            library.extendCheckOut(selected.getItemId(), member.getMemberId());
            DataHandler.saveLibrary(library);
            loadRecords();
            messageLabel.setText("Loan for '" + selected.getItemName() + "' extended successfully!");
            messageLabel.setStyle("-fx-text-fill: #4CAF50;");
        } catch (InvalidItemException | CheckedOutException e) {
            showError("Error extending loan: " + e.getMessage());
        }
    }

    @FXML
    private void handleExportRecords(ActionEvent event) {
        if (allRecords == null || allRecords.isEmpty()) {
            showError("No records to export");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Export Records");
        fileChooser.setInitialFileName("checkout_records_" + member.getMemberId() + ".csv");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("CSV Files", "*.csv")
        );

        Stage stage = (Stage) tableRecords.getScene().getWindow();
        File file = fileChooser.showSaveDialog(stage);

        if (file != null) {
            try (FileWriter writer = new FileWriter(file)) {
                writer.write("Item ID,Item Name,Action Time,Status,Overdue\n");

                DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
                for (CheckOutRecord rec : allRecords) {
                    writer.write(String.format("%s,%s,%s,%s,%s\n",
                            rec.getItemId(),
                            rec.getItemName(),
                            rec.getActionTime().format(dtf),
                            rec.getStatus(),
                            rec.isOverdue() ? "Yes" : "No"
                    ));
                }

                messageLabel.setText("Records exported successfully to " + file.getName());
                messageLabel.setStyle("-fx-text-fill: #4CAF50;");
            } catch (IOException e) {
                showError("Error exporting records: " + e.getMessage());
            }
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

    // Inner class for TableView display data
    public static class CheckOutRecordDisplay {
        private final String itemId;
        private final String itemName;
        private final String actionTime;
        private final String status;
        private final String dueDate;
        private final String overdue;
        private final CheckOutRecord record;

        public CheckOutRecordDisplay(String itemId, String itemName, String actionTime,
                                     String status, String dueDate, String overdue,
                                     CheckOutRecord record) {
            this.itemId = itemId;
            this.itemName = itemName;
            this.actionTime = actionTime;
            this.status = status;
            this.dueDate = dueDate;
            this.overdue = overdue;
            this.record = record;
        }

        public String getItemId() { return itemId; }
        public String getItemName() { return itemName; }
        public String getActionTime() { return actionTime; }
        public String getStatus() { return status; }
        public String getDueDate() { return dueDate; }
        public String getOverdue() { return overdue; }
        public CheckOutRecord getRecord() { return record; }
    }
}
