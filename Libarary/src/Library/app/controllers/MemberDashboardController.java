package Library.app.controllers;

import model.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.*;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class MemberDashboardController {

    private static final Logger logger = Logger.getLogger(MemberDashboardController.class.getName());

    @FXML
    private Label messageLabel;

    private Member member;
    private Library library;

    public void setLibrary(Library library) {
        this.library = library;
    }

    public void setMember(Member member) {
        this.member = member;
        updateGreeting();
    }

    private void updateGreeting() {
        if (member != null) {
            if (member.getMemberId().equals("admin1234")) {
                messageLabel.setText("Hi, Admin");
                messageLabel.setTextFill(Color.GOLD);
                messageLabel.setStyle("-fx-font-weight: bold; -fx-effect: dropshadow(gaussian, gold, 10, 0.3, 0, 0);");
            } else {
                messageLabel.setText("Hi, " + member.getName());
                messageLabel.setTextFill(Color.BLACK);
                messageLabel.setStyle("-fx-font-weight: normal;");
            }
        }
    }

    @FXML
    private void handleSearchBook(ActionEvent event) {
        switchScene("/Library/app/views/member_search_book.fxml", event, SearchBookController.class);
    }

    @FXML
    private void handleCheckIn(ActionEvent event) {
        switchScene("/Library/app/views/member_check_in.fxml", event, CheckInController.class);
    }

    @FXML
    private void handleRecords(ActionEvent event) {
        System.out.println("Records button clicked");
        System.out.println("Current member: " + (member != null ? member.getName() : "null"));
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Library/app/views/member_records.fxml"));
            System.out.println("Loading member_records.fxml...");
            Parent root = loader.load();
            System.out.println("FXML loaded successfully");

            RecordsController controller = loader.getController();
            System.out.println("Controller retrieved: " + (controller != null));
            controller.setMember(member);

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = new Scene(root, 1000, 700);
            stage.setScene(scene);
            stage.setTitle("Library Management System - My Records");
            stage.show();
            System.out.println("Scene switched successfully");
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Error loading records", e);
            e.printStackTrace();
            messageLabel.setText("Error loading records!");
        }
    }

    @FXML
    private void handleBack(ActionEvent event) {
        switchSceneSimple("/Library/app/views/member_login.fxml", (Node) event.getSource());
    }

    private <T> void switchScene(String fxmlPath, ActionEvent event, Class<T> controllerClass) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            Object controller = loader.getController();
            if (controller instanceof SearchBookController) {
                ((SearchBookController) controller).setMember(member);
            } else if (controller instanceof CheckInController) {
                ((CheckInController) controller).setMember(member);
            } else if (controller instanceof RecordsController) {
                ((RecordsController) controller).setMember(member);
            }

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = new Scene(root, 1000, 700);
            stage.setScene(scene);
            stage.setTitle("Library Management System");
            stage.show();
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Error loading scene: " + fxmlPath, e);
            messageLabel.setText("Error loading scene!");
        }
    }

    private void switchSceneSimple(String fxmlPath, Node node) {
        try {
            java.net.URL url = getClass().getResource(fxmlPath);
            System.out.println("Loading FXML from: " + url);
            FXMLLoader loader = new FXMLLoader(url);
            Parent root = loader.load();
            Stage stage = (Stage) node.getScene().getWindow();
            Scene scene = new Scene(root, 800, 600);
            stage.setScene(scene);
            stage.setTitle("Library Management System");
            stage.show();
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Error loading scene: " + fxmlPath, e);
            messageLabel.setText("Error loading scene!");
        }
    }
}