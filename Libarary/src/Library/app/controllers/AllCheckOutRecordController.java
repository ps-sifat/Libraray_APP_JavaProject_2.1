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
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;
import model.CheckOutRecord;
import model.DataHandler;
import model.Library;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class AllCheckOutRecordController {

    @FXML private TableView<CheckOutRecord> recordsTable;

    @FXML private TableColumn<CheckOutRecord, String> colItemId;
    @FXML private TableColumn<CheckOutRecord, String> colBookName;
    @FXML private TableColumn<CheckOutRecord, String> colMemberId;
    @FXML private TableColumn<CheckOutRecord, String> colMemberName;
    @FXML private TableColumn<CheckOutRecord, String> colActionTime;
    @FXML private TableColumn<CheckOutRecord, String> colStatus;

    private final DateTimeFormatter dtFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    private Library library;

    @FXML
    public void initialize() {
        library = DataHandler.loadLibrary();

        colItemId.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getItemId()));
        colBookName.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getItemName()));
        colMemberId.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getMemberId()));
        colMemberName.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getMemberName()));
        colStatus.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getStatus()));
        colActionTime.setCellValueFactory(cell -> {
            if (cell.getValue().getActionTime() != null) {
                return new SimpleStringProperty(dtFormatter.format(cell.getValue().getActionTime()));
            } else {
                return new SimpleStringProperty("");
            }
        });

        loadRecords();
    }
    @FXML
    private void loadRecords() {
        List<CheckOutRecord> allRecords = library.getAllCheckOutRecords();
        ObservableList<CheckOutRecord> observableList = FXCollections.observableArrayList(allRecords);
        recordsTable.setItems(observableList);
    }
    @FXML
    private void handleBack(ActionEvent event) {
        switchScene("/Library/app/views/admin_dashboard.fxml", event);
    }
    @FXML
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
