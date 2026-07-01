package org.example.karaokeapp.ControlMaster;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.example.karaokeapp.DBConnect.DBConnectZeramix;
import org.example.karaokeapp.model.Menu;

import java.sql.*;

public class MasterMenuController {

    @FXML private TextField namaMenuTF, hargaTF;
    @FXML private ComboBox<String> kategoriCB, statusCB;
    @FXML private TableView<Menu> tabelMenu;
    @FXML private TableColumn<Menu, Integer> colId;
    @FXML private TableColumn<Menu, String> colNamaMenu, colKategori, colStatus;
    @FXML private TableColumn<Menu, Double> colHarga;
    @FXML private Label pesanLabel;

    private Menu menuDipilih = null;

    @FXML
    public void initialize() {
        tabelMenu.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        kategoriCB.setItems(FXCollections.observableArrayList(
                "Makanan", "Minuman", "Snack", "Paket"));
        statusCB.setItems(FXCollections.observableArrayList("Tersedia", "Tidak Tersedia"));

        // ✅ Mapping pakai lambda seperti MasterKaryawan
        colId.setCellValueFactory(data ->
                new javafx.beans.property.SimpleIntegerProperty(
                        data.getValue().getIdMenu()).asObject()
        );
        colNamaMenu.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getNamaMenu())
        );
        colKategori.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getKategoriMenu())
        );
        colHarga.setCellValueFactory(data ->
                new javafx.beans.property.SimpleDoubleProperty(
                        data.getValue().getHarga()).asObject()
        );
        colStatus.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getStatusMenu())
        );

        // Hanya angka dan titik desimal untuk harga
        hargaTF.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.matches("\\d*\\.?\\d*")) {
                hargaTF.setText(newVal.replaceAll("[^\\d.]", ""));
            }
        });

        loadTabel();

        // Klik baris → isi form
        tabelMenu.getSelectionModel().selectedItemProperty().addListener((obs, old, m) -> {
            if (m != null) {
                menuDipilih = m;
                namaMenuTF.setText(m.getNamaMenu());
                kategoriCB.setValue(m.getKategoriMenu());
                hargaTF.setText(String.valueOf(m.getHarga()));
                statusCB.setValue(m.getStatusMenu());
            }
        });
    }

    // ===================== LOAD TABEL =====================
    private void loadTabel() {
        ObservableList<Menu> list = FXCollections.observableArrayList();
        try {
            DBConnectZeramix db = new DBConnectZeramix();
            CallableStatement cs = db.conn.prepareCall("{call sp_LihatMenu()}");
            ResultSet rs = cs.executeQuery();
            while (rs.next()) {
                System.out.println("ID = " + rs.getInt("ID_Menu"));
                System.out.println("Nama = " + rs.getString("Nama_menu"));

                list.add(new Menu(
                        rs.getInt("ID_Menu"),
                        rs.getString("Nama_menu"),
                        rs.getString("Kategori_menu"),
                        rs.getDouble("Harga"),
                        rs.getString("Status_menu")
                ));
            }
            tabelMenu.setItems(list);
            System.out.println("Items = " + tabelMenu.getItems().size());
            tabelMenu.refresh();

        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Gagal Memuat Data",
                    "Tidak bisa mengambil data menu.\n" + e.getMessage());
        }
    }

    // ===================== TAMBAH =====================
    @FXML
    private void handleTambah() {
        if (!validasi()) return;
        try {
            DBConnectZeramix db = new DBConnectZeramix();
            CallableStatement cs = db.conn.prepareCall("{call sp_TambahMenu(?,?,?,?)}");
            cs.setString(1, namaMenuTF.getText().trim());
            cs.setString(2, kategoriCB.getValue());
            cs.setDouble(3, Double.parseDouble(hargaTF.getText().trim()));
            cs.setString(4, statusCB.getValue() != null ? statusCB.getValue() : "Tersedia");
            cs.executeUpdate();

            showAlert(Alert.AlertType.INFORMATION, "Berhasil",
                    "Menu \"" + namaMenuTF.getText().trim() + "\" berhasil ditambahkan.");
            handleReset();
            loadTabel();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Gagal Tambah",
                    "Terjadi kesalahan saat menambah menu.\n" + e.getMessage());
        }
    }

    // ===================== UPDATE =====================
    @FXML
    private void handleUpdate() {
        if (menuDipilih == null) {
            showAlert(Alert.AlertType.WARNING, "Perhatian",
                    "Pilih menu di tabel terlebih dahulu.");
            return;
        }
        if (!validasi()) return;
        try {
            DBConnectZeramix db = new DBConnectZeramix();
            CallableStatement cs = db.conn.prepareCall("{call sp_UbahMenu(?,?,?,?,?)}");
            cs.setInt(1, menuDipilih.getIdMenu());
            cs.setString(2, namaMenuTF.getText().trim());
            cs.setString(3, kategoriCB.getValue());
            cs.setDouble(4, Double.parseDouble(hargaTF.getText().trim()));
            cs.setString(5, statusCB.getValue());
            cs.executeUpdate();

            showAlert(Alert.AlertType.INFORMATION, "Berhasil",
                    "Menu \"" + namaMenuTF.getText().trim() + "\" berhasil diperbarui.");
            handleReset();
            loadTabel();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Gagal Update",
                    "Terjadi kesalahan saat memperbarui data.\n" + e.getMessage());
        }
    }

    // ===================== HAPUS =====================
    @FXML
    private void handleHapus() {
        if (menuDipilih == null) {
            showAlert(Alert.AlertType.WARNING, "Perhatian",
                    "Pilih menu di tabel terlebih dahulu.");
            return;
        }

        Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION);
        konfirmasi.setTitle("Konfirmasi Hapus");
        konfirmasi.setHeaderText(null);
        konfirmasi.setContentText("Yakin ingin menghapus menu \"" +
                menuDipilih.getNamaMenu() + "\"?");
        konfirmasi.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    DBConnectZeramix db = new DBConnectZeramix();
                    CallableStatement cs = db.conn.prepareCall("{call sp_HapusMenu(?)}");
                    cs.setInt(1, menuDipilih.getIdMenu());
                    cs.executeUpdate();

                    showAlert(Alert.AlertType.INFORMATION, "Berhasil",
                            "Menu \"" + menuDipilih.getNamaMenu() + "\" berhasil dihapus.");
                    handleReset();
                    loadTabel();
                } catch (Exception e) {
                    showAlert(Alert.AlertType.ERROR, "Gagal Hapus",
                            "Terjadi kesalahan saat menghapus data.\n" + e.getMessage());
                }
            }
        });
    }

    // ===================== RESET =====================
    @FXML
    private void handleReset() {
        menuDipilih = null;
        namaMenuTF.clear();
        hargaTF.clear();
        kategoriCB.setValue(null);
        statusCB.setValue(null);
        pesanLabel.setText("");
        tabelMenu.getSelectionModel().clearSelection();
    }

    // ===================== VALIDASI =====================
    private boolean validasi() {
        String nama = namaMenuTF.getText().trim();
        String hargaStr = hargaTF.getText().trim();

        if (nama.isEmpty() || kategoriCB.getValue() == null || hargaStr.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validasi Gagal",
                    "Nama Menu, Kategori, dan Harga wajib diisi.");
            return false;
        }

        try {
            double harga = Double.parseDouble(hargaStr);
            if (harga < 0) {
                showAlert(Alert.AlertType.WARNING, "Validasi Gagal",
                        "Harga tidak boleh negatif.");
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Validasi Gagal",
                    "Harga harus berupa angka. Contoh: 15000 atau 15000.50");
            return false;
        }

        return true;
    }

    // ===================== ALERT HELPER =====================
    private void showAlert(Alert.AlertType type, String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(type);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }
}