package org.example.karaokeapp.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DashboardManajerController {

    @FXML private BorderPane rootPane;
    @FXML private Label namaLabel;
    @FXML private Label roleLabel;
    @FXML private Label loginTerakhirLabel;

    @FXML private ComboBox<String> cariBerdasarkanCB;
    @FXML private TextField searchTF;

    @FXML private Button btnTransaksiRoom;
    @FXML private Button btnTransaksiFnb;
    @FXML private Button btnTransaksiDenda;
    @FXML private Button btnLogout;

    private Button[] menuButtons;
    private int selectedIndex = 0;

    @FXML
    public void initialize() {
        menuButtons = new Button[]{
                btnTransaksiRoom, btnTransaksiFnb, btnTransaksiDenda
        };

        cariBerdasarkanCB.getItems().addAll("ID Transaksi", "Nama Customer", "Tanggal", "Status");
        cariBerdasarkanCB.getSelectionModel().selectFirst();

        updateSelection();

        // Pasang key listener setelah scene benar-benar siap
        rootPane.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                newScene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
                    if (event.getCode() == KeyCode.UP) {
                        if (selectedIndex > 0) {
                            selectedIndex--;
                            updateSelection();
                        }
                        event.consume();
                    } else if (event.getCode() == KeyCode.DOWN) {
                        if (selectedIndex < menuButtons.length - 1) {
                            selectedIndex++;
                            updateSelection();
                        }
                        event.consume();
                    } else if (event.getCode() == KeyCode.ENTER) {
                        menuButtons[selectedIndex].fire();
                        event.consume();
                    }
                });

                javafx.application.Platform.runLater(() -> rootPane.requestFocus());
            }
        });
    }

    private void updateSelection() {
        for (Button btn : menuButtons) {
            btn.getStyleClass().remove("sidebar-item-active");
            if (!btn.getStyleClass().contains("sidebar-item")) {
                btn.getStyleClass().add("sidebar-item");
            }
        }

        Button aktif = menuButtons[selectedIndex];
        aktif.getStyleClass().remove("sidebar-item");
        aktif.getStyleClass().add("sidebar-item-active");

        javafx.application.Platform.runLater(() -> rootPane.requestFocus());
    }

    private void loadPage(String path) {
        try {
            Parent page = FXMLLoader.load(getClass().getResource(path));
            rootPane.setCenter(page);
            javafx.application.Platform.runLater(() -> rootPane.requestFocus());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void setDataKaryawan(String nama, String posisi) {
        namaLabel.setText(nama.toUpperCase());
        roleLabel.setText(posisi);
        loginTerakhirLabel.setText("Login Terakhir : " +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMMM yyyy")));
    }

    @FXML
    private void handleSearch(ActionEvent event) {
        String kriteria = cariBerdasarkanCB.getValue();
        String keyword  = searchTF.getText().trim();
        // TODO: jalankan query pencarian berdasarkan kriteria dan keyword
        System.out.println("Cari berdasarkan: " + kriteria + " | Keyword: " + keyword);
    }

    @FXML
    private void showTransaksiRoom(ActionEvent event) {
        selectedIndex = 0;
        updateSelection();
        loadPage("/Transaksi/TransaksiSesiRoom.fxml");
    }

    @FXML
    private void showTransaksiFnb(ActionEvent event) {
        selectedIndex = 1;
        updateSelection();
        loadPage("/Transaksi/TransaksiOrderFnb.fxml");
    }

    @FXML
    private void showTransaksiDenda(ActionEvent event) {
        selectedIndex = 2;
        updateSelection();
        loadPage("/Transaksi/TransaksiDenda.fxml");
    }

    @FXML
    private void handleLogout(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/view/Login.fxml"));
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.setMaximized(true);
        stage.show();
    }
}