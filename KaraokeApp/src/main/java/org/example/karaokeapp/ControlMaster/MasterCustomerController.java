package org.example.karaokeapp.ControlMaster;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.example.karaokeapp.DBConnect.DBConnectZeramix;
import org.example.karaokeapp.model.Customer;

import java.sql.*;

public class MasterCustomerController {

    @FXML private TextField idPelangganTF; // read-only, tampil ID auto-generate
    @FXML private TextField namaTF, teleponTF, alamatTF, emailTF;
    @FXML private TableView<Customer> tabelCustomer;
    @FXML private TableColumn<Customer, String> colId, colNama, colTelepon, colAlamat, colEmail;
    @FXML private Label pesanLabel;

    // Komponen search
    @FXML private TextField searchIdTF;

    private Customer customerDipilih = null;

    @FXML
    public void initialize() {
        // Kolom mengisi penuh lebar tabel — tidak ada kolom kosong di kanan
        tabelCustomer.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // FIX: Gunakan SimpleStringProperty agar kolom bisa render dengan benar
        // dan langsung set style di sini — tidak perlu setCellValueFactory + setCellTextColor terpisah
        colId.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getIdPelanggan()));
        colNama.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getNamaPelanggan()));
        colTelepon.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getNomorTelepon()));
        colAlamat.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getAlamat() != null ? data.getValue().getAlamat() : ""));
        colEmail.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getEmail() != null ? data.getValue().getEmail() : ""));

        // Set style teks kolom (satu kali cukup, tidak perlu Platform.runLater)
        terapkanStyleKolom(colId);
        terapkanStyleKolom(colNama);
        terapkanStyleKolom(colTelepon);
        terapkanStyleKolom(colAlamat);
        terapkanStyleKolom(colEmail);

        // Batasi input telepon hanya angka max 13 karakter
        teleponTF.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.matches("\\d*")) {
                teleponTF.setText(newVal.replaceAll("[^\\d]", ""));
            }
            if (teleponTF.getText().length() > 13) {
                teleponTF.setText(teleponTF.getText().substring(0, 13));
            }
        });

        loadTabel();
        idPelangganTF.setText(generateNextId()); // langsung tampilkan ID berikutnya

        // Klik baris tabel -> isi form
        tabelCustomer.getSelectionModel().selectedItemProperty().addListener((obs, old, c) -> {
            if (c != null) {
                customerDipilih = c;
                idPelangganTF.setText(c.getIdPelanggan()); // tampilkan ID di field abu-abu
                namaTF.setText(c.getNamaPelanggan());
                teleponTF.setText(c.getNomorTelepon());
                alamatTF.setText(c.getAlamat() != null ? c.getAlamat() : "");
                emailTF.setText(c.getEmail() != null ? c.getEmail() : "");
            }
        });
    }

    // ===================== LOAD TABEL =====================
    private void loadTabel() {
        ObservableList<Customer> list = FXCollections.observableArrayList();
        try {
            DBConnectZeramix db = new DBConnectZeramix();
            CallableStatement cs = db.conn.prepareCall("{call sp_LihatCustomer()}");
            ResultSet rs = cs.executeQuery();
            while (rs.next()) {
                list.add(new Customer(
                        rs.getString("ID_Pelanggan"),
                        rs.getString("Nama_Pelanggan"),
                        rs.getString("Nomor_telepon"),
                        rs.getString("Alamat"),
                        rs.getString("Email")
                ));
            }
            // FIX: set null dulu sebelum set list baru — paksa JavaFX render ulang dari awal
            tabelCustomer.setItems(null);
            tabelCustomer.setItems(list);

        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Gagal Memuat Data",
                    "Tidak bisa mengambil data customer.\n" + e.getMessage());
        }
    }

    // ===================== SEARCH BY ID =====================
    @FXML
    private void handleSearch() {
        String id = searchIdTF.getText().trim();

        if (id.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Perhatian",
                    "Masukkan ID Pelanggan terlebih dahulu.");
            return;
        }

        ObservableList<Customer> list = FXCollections.observableArrayList();
        try {
            DBConnectZeramix db = new DBConnectZeramix();
            CallableStatement cs = db.conn.prepareCall("{call sp_GetCustomerByID(?)}");
            cs.setString(1, id);

            ResultSet rs = cs.executeQuery();
            while (rs.next()) {
                list.add(new Customer(
                        rs.getString("ID_Pelanggan"),
                        rs.getString("Nama_Pelanggan"),
                        rs.getString("Nomor_telepon"),
                        rs.getString("Alamat"),
                        rs.getString("Email")
                ));
            }

            if (list.isEmpty()) {
                showAlert(Alert.AlertType.INFORMATION, "Tidak Ditemukan",
                        "Customer dengan ID \"" + id + "\" tidak ditemukan.");
            }

            tabelCustomer.setItems(null);
            tabelCustomer.setItems(list);

        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Gagal Mencari Data",
                    "Terjadi kesalahan saat mencari customer.\n" + e.getMessage());
        }
    }

    @FXML
    private void handleSearchReset() {
        searchIdTF.clear();
        loadTabel();
    }

    // ===================== TAMBAH =====================
    @FXML
    private void handleTambah() {
        if (!validasi()) return;
        try {
            DBConnectZeramix db = new DBConnectZeramix();
            CallableStatement cs = db.conn.prepareCall("{call sp_TambahCustomer(?,?,?,?)}");
            cs.setString(1, namaTF.getText().trim());
            cs.setString(2, teleponTF.getText().trim());
            cs.setString(3, alamatTF.getText().trim());
            cs.setString(4, emailTF.getText().trim());
            cs.executeUpdate();

            showAlert(Alert.AlertType.INFORMATION, "Berhasil",
                    "Customer \"" + namaTF.getText().trim() + "\" berhasil ditambahkan.");
            handleReset();
            loadTabel();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Gagal Tambah",
                    "Terjadi kesalahan saat menambah customer.\n" + e.getMessage());
        }
    }

    // ===================== UPDATE =====================
    @FXML
    private void handleUpdate() {
        if (customerDipilih == null) {
            showAlert(Alert.AlertType.WARNING, "Perhatian",
                    "Pilih customer di tabel terlebih dahulu.");
            return;
        }
        if (!validasi()) return;
        try {
            DBConnectZeramix db = new DBConnectZeramix();
            CallableStatement cs = db.conn.prepareCall("{call sp_UbahCustomer(?,?,?,?,?)}");
            cs.setString(1, customerDipilih.getIdPelanggan());
            cs.setString(2, namaTF.getText().trim());
            cs.setString(3, teleponTF.getText().trim());
            cs.setString(4, alamatTF.getText().trim());
            cs.setString(5, emailTF.getText().trim());
            cs.executeUpdate();

            showAlert(Alert.AlertType.INFORMATION, "Berhasil",
                    "Data customer \"" + namaTF.getText().trim() + "\" berhasil diperbarui.");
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
        if (customerDipilih == null) {
            showAlert(Alert.AlertType.WARNING, "Perhatian",
                    "Pilih customer di tabel terlebih dahulu.");
            return;
        }

        Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION);
        konfirmasi.setTitle("Konfirmasi Hapus");
        konfirmasi.setHeaderText(null);
        konfirmasi.setContentText("Yakin ingin menghapus customer \"" +
                customerDipilih.getNamaPelanggan() + "\"? Data tidak dapat dikembalikan.");
        konfirmasi.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    DBConnectZeramix db = new DBConnectZeramix();
                    CallableStatement cs = db.conn.prepareCall("{call sp_HapusCustomer(?)}");
                    cs.setString(1, customerDipilih.getIdPelanggan());
                    cs.executeUpdate();

                    showAlert(Alert.AlertType.INFORMATION, "Berhasil",
                            "Customer \"" + customerDipilih.getNamaPelanggan() + "\" berhasil dihapus.");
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
        customerDipilih = null;
        idPelangganTF.setText(generateNextId()); // refresh ke ID berikutnya
        namaTF.clear();
        teleponTF.clear();
        alamatTF.clear();
        emailTF.clear();
        pesanLabel.setText("");
        tabelCustomer.getSelectionModel().clearSelection();
    }

    // ===================== VALIDASI =====================
    private boolean validasi() {
        String nama    = namaTF.getText().trim();
        String telepon = teleponTF.getText().trim();
        String email   = emailTF.getText().trim();

        if (nama.isEmpty() || telepon.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validasi Gagal",
                    "Nama dan No. Telepon wajib diisi.");
            return false;
        }
        if (!telepon.matches("\\d+")) {
            showAlert(Alert.AlertType.WARNING, "Validasi Gagal",
                    "Nomor telepon hanya boleh berisi angka.");
            return false;
        }
        if (telepon.length() > 13) {
            showAlert(Alert.AlertType.WARNING, "Validasi Gagal",
                    "Nomor telepon maksimal 13 digit.");
            return false;
        }
        if (!email.isEmpty() && !email.matches("^[\\w.+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}$")) {
            showAlert(Alert.AlertType.WARNING, "Validasi Gagal",
                    "Format email tidak valid.\nContoh yang benar: nama@gmail.com");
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

    // ===================== GENERATE ID BERIKUTNYA =====================
    private String generateNextId() {
        try {
            DBConnectZeramix db = new DBConnectZeramix();
            Statement st = db.conn.createStatement();
            ResultSet rs = st.executeQuery(
                    "SELECT 'CUS' + RIGHT('000' + CAST(" +
                            "ISNULL(MAX(CAST(SUBSTRING(ID_Pelanggan, 4, LEN(ID_Pelanggan)) AS INT)), 0) + 1" +
                            " AS VARCHAR), 3) FROM Customer"
            );
            if (rs.next()) return rs.getString(1);
        } catch (Exception e) {
            // fallback jika tabel masih kosong
        }
        return "CUS001";
    }

    // ===================== STYLE KOLOM =====================
    private void terapkanStyleKolom(TableColumn<Customer, String> col) {
        col.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    setStyle("-fx-text-fill: #333333; -fx-font-size: 13px;");
                }
            }
        });
    }
}
