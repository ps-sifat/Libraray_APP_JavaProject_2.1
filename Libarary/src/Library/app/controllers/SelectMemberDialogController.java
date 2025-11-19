package Library.app.controllers;

import model.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class SelectMemberDialogController {

    @FXML private TableView<Member> memberTable;
    @FXML private TableColumn<Member, String> idColumn;
    @FXML private TableColumn<Member, String> nameColumn;
    @FXML private TextField searchField;

    private Member selectedMember;
    private boolean confirmed = false;

    @FXML
    public void initialize() {
        Library library = DataHandler.loadLibrary();

        idColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getMemberId()));
        nameColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getName()));

        ObservableList<Member> memberList = FXCollections.observableArrayList(
            (java.util.Collection<? extends model.Member>) library.getMembers());

        FilteredList<Member> filteredData = new FilteredList<>(memberList, p -> true);
        
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(member -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }
                String lowerCaseFilter = newValue.toLowerCase();
                return member.getName().toLowerCase().contains(lowerCaseFilter)
                        || member.getMemberId().toLowerCase().contains(lowerCaseFilter);
            });
        });

        memberTable.setItems(filteredData);
        
        memberTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                selectedMember = newSelection;
            }
        });

        memberTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && selectedMember != null) {
                handleSelect(null);
            }
        });
    }

    @FXML
    private void handleSelect(ActionEvent event) {
        if (selectedMember != null) {
            confirmed = true;
            closeDialog();
        }
    }

    @FXML
    private void handleCancel(ActionEvent event) {
        confirmed = false;
        selectedMember = null;
        closeDialog();
    }

    private void closeDialog() {
        Stage stage = (Stage) memberTable.getScene().getWindow();
        stage.close();
    }

    public Member getSelectedMember() {
        return confirmed ? selectedMember : null;
    }
}
