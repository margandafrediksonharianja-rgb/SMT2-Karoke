package org.example.karaokeapp.ControlMaster;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.example.karaokeapp.DBConnect.DBConnectZeramix;
import org.example.karaokeapp.model.Barang;

import java.sql.CallableStatement;
import java.sql.ResultSet;
import java.text.NumberFormat;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class MasterInventarisController {

    // ============ FXML Fields ============
    @FXML private ComboBox<String>  roomCB;
    @FXML private TextField         namaBarangTF;
    @FXML private ComboBox<String>  kategoriCB;
    @FXML private TextField         hargaTF;

    @FXML private TableView<Barang>             tabelBarang;
    @FXML private TableColumn<Barang, Integer>  colId;
    @FXML private TableColumn<Barang, String>   colRoom;
    @FXML private TableColumn<Barang, String>   colNama;
    @FXML private TableColumn<Barang, String>   colKategori;
    @FXML private TableColumn<Barang, String>   colHarga;

    @FXML private Label pesanLabel;

    // ============ State ============
    private Barang barangDipilih = null;

    // Map namaRoom -> idRoom (untuk ComboBox room)
    private final Map<String, Integer> roomMap = new LinkedHashMap<>();

    // ============ INITIALIZE ============
    @FXML
    public void initialize() {
        tabelBarang.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Isi ComboBox Kategori
        kategoriCB.setItems(FXCollections.observableArrayList(
                "Sound System", "Elektronik", "Furniture",
                "Perlengkapan F&B", "Lainnya"
        ));

        // Validasi harga: hanya angka dan titik
        hargaTF.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.matches("[\\d.]*")) {
                hargaTF.setText(newVal.replaceAll("[^\\d.]", ""));
            }
        });

        // Mapping kolom tabel
        colId.setCellValueFactory(data ->
                new javafx.beans.property.SimpleIntegerProperty(
                        data.getValue().getIdBarang()).asObject());
        colRoom.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getNamaRoom()));
        colNama.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getNamaBarang()));
        colKategori.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getKategoriBarang()));
        // Kolom harga: tampilkan format Rupiah
        colHarga.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        formatRupiah(data.getValue().getHargaBarang())));

        // Load data room untuk ComboBox
        loadRoomComboBox();

        // Load data tabel
        loadTabel();

        // Klik baris tabel → isi form
        tabelBarang.getSelectionModel().selectedItemProperty().addListener((obs, old, b) -> {
            if (b != null) {
                barangDipilih = b;
                roomCB.setValue(b.getNamaRoom());
                namaBarangTF.setText(b.getNamaBarang());
                kategoriCB.setValue(b.getKategoriBarang());
                hargaTF.setText(String.valueOf((long) b.getHargaBarang()));
            }
        });
    }

    // ============ LOAD COMBOBOX ROOM ============
    private void loadRoomComboBox() {
        roomMap.clear();
        try {
            DBConnectZeramix db = new DBConnectZeramix();
            CallableStatement cs = db.conn.prepareCall("{call sp_LihatRoom()}");
            ResultSet rs = cs.executeQuery();
            while (rs.next()) {
                roomMap.put(rs.getString("Nama_Room"), rs.getInt("ID_Room"));
            }
            roomCB.setItems(FXCollections.observableArrayList(roomMap.keySet()));
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Gagal Load Room",
                    "Tidak bisa mengambil data room.\n" + e.getMessage());
        }
    }

    // ============ LOAD TABEL ============
    private void loadTabel() {
        ObservableList<Barang> list = FXCollections.observableArrayList();
        try {
            DBConnectZeramix db = new DBConnectZeramix();
            CallableStatement cs = db.conn.prepareCall("{call sp_LihatBarang()}");
            ResultSet rs = cs.executeQuery();
            while (rs.next()) {
                list.add(new Barang(
                        rs.getInt("ID_Barang"),
                        rs.getInt("ID_Room"),
                        rs.getString("Nama_Room"),
                        rs.getString("Nama_barang"),
                        rs.getString("Kategori_barang"),
                        rs.getDouble("Harga_barang")
                ));
            }
            tabelBarang.setItems(list);
            tabelBarang.refresh();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Gagal Memuat Data",
                    "Tidak bisa mengambil data barang.\n" + e.getMessage());
        }
    }

    // ============ TAMBAH ============
    @FXML
    private void handleTambah() {
        if (!validasi()) return;
        try {
            int idRoom = roomMap.get(roomCB.getValue());
            DBConnectZeramix db = new DBConnectZeramix();
            CallableStatement cs = db.conn.prepareCall("{call sp_TambahBarang(?,?,?,?)}");
            cs.setInt(1, idRoom);
            cs.setString(2, namaBarangTF.getText().trim());
            cs.setString(3, kategoriCB.getValue());
            cs.setDouble(4, Double.parseDouble(hargaTF.getText().trim()));
            cs.executeUpdate();

            showAlert(Alert.AlertType.INFORMATION, "Berhasil",
                    "Barang \"" + namaBarangTF.getText().trim() + "\" berhasil ditambahkan.");
            handleReset();
            loadTabel();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Gagal Tambah",
                    "Terjadi kesalahan saat menambah data.\n" + e.getMessage());
        }
    }

    // ============ UPDATE ============
    @FXML
    private void handleUpdate() {
        if (barangDipilih == null) {
            showAlert(Alert.AlertType.WARNING, "Perhatian",
                    "Pilih barang di tabel terlebih dahulu.");
            return;
        }
        if (!validasi()) return;
        try {
            int idRoom = roomMap.get(roomCB.getValue());
            DBConnectZeramix db = new DBConnectZeramix();
            CallableStatement cs = db.conn.prepareCall("{call sp_UbahBarang(?,?,?,?,?)}");
            cs.setInt(1, barangDipilih.getIdBarang());
            cs.setInt(2, idRoom);
            cs.setString(3, namaBarangTF.getText().trim());
            cs.setString(4, kategoriCB.getValue());
            cs.setDouble(5, Double.parseDouble(hargaTF.getText().trim()));
            cs.executeUpdate();

            showAlert(Alert.AlertType.INFORMATION, "Berhasil",
                    "Data barang \"" + namaBarangTF.getText().trim() + "\" berhasil diperbarui.");
            handleReset();
            loadTabel();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Gagal Update",
                    "Terjadi kesalahan saat memperbarui data.\n" + e.getMessage());
        }
    }

    // ============ HAPUS ============
    @FXML
    private void handleHapus() {
        if (barangDipilih == null) {
            showAlert(Alert.AlertType.WARNING, "Perhatian",
                    "Pilih barang di tabel terlebih dahulu.");
            return;
        }
        Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION);
        konfirmasi.setTitle("Konfirmasi Hapus");
        konfirmasi.setHeaderText(null);
        konfirmasi.setContentText("Yakin ingin menghapus barang \"" +
                barangDipilih.getNamaBarang() + "\"?");
        konfirmasi.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    DBConnectZeramix db = new DBConnectZeramix();
                    CallableStatement cs = db.conn.prepareCall("{call sp_HapusBarang(?)}");
                    cs.setInt(1, barangDipilih.getIdBarang());
                    cs.executeUpdate();

                    showAlert(Alert.AlertType.INFORMATION, "Berhasil",
                            "Barang \"" + barangDipilih.getNamaBarang() + "\" berhasil dihapus.");
                    handleReset();
                    loadTabel();
                } catch (Exception e) {
                    showAlert(Alert.AlertType.ERROR, "Gagal Hapus",
                            "Terjadi kesalahan saat menghapus data.\n" + e.getMessage());
                }
            }
        });
    }

    // ============ RESET ============
    @FXML
    private void handleReset() {
        barangDipilih = null;
        roomCB.setValue(null);
        namaBarangTF.clear();
        kategoriCB.setValue(null);
        hargaTF.clear();
        pesanLabel.setText("");
        tabelBarang.getSelectionModel().clearSelection();
    }

    // ============ VALIDASI ============
    private boolean validasi() {
        if (roomCB.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Validasi Gagal", "Room wajib dipilih.");
            return false;
        }
        if (namaBarangTF.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validasi Gagal", "Nama barang wajib diisi.");
            return false;
        }
        if (kategoriCB.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Validasi Gagal", "Kategori wajib dipilih.");
            return false;
        }
        if (hargaTF.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validasi Gagal", "Harga wajib diisi.");
            return false;
        }
        try {
            double harga = Double.parseDouble(hargaTF.getText().trim());
            if (harga < 0) {
                showAlert(Alert.AlertType.WARNING, "Validasi Gagal", "Harga tidak boleh negatif.");
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Validasi Gagal", "Harga harus berupa angka.");
            return false;
        }
        return true;
    }

    // ============ HELPER ============
    private String formatRupiah(double nominal) {
        NumberFormat fmt = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        return fmt.format(nominal);
    }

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