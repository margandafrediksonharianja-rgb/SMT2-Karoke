package org.example.karaokeapp.ControlMaster;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.example.karaokeapp.DBConnect.DBConnectZeramix;
import org.example.karaokeapp.model.Karyawan;

import java.sql.CallableStatement;
import java.sql.ResultSet;
import java.sql.Types;
import java.util.regex.Pattern;

public class MasterKaryawanController {

    // ── Form Fields ──────────────────────────────────────────────
    @FXML private TextField idKaryawanTF;       // read-only, auto-generate
    @FXML private TextField namaTF;
    @FXML private ComboBox<String> posisiCB;    // diganti dari TextField -> ComboBox
    @FXML private TextField alamatTF;
    @FXML private TextField emailTF;
    @FXML private TextField nomorTeleponTF;
    @FXML private TextField usernameTF;
    @FXML private PasswordField passwordTF;

    // ── Buttons ──────────────────────────────────────────────────
    @FXML private Button simpanBtn;
    @FXML private Button updateBtn;
    @FXML private Button hapusBtn;
    @FXML private Button resetBtn;

    // ── Search by ID ─────────────────────────────────────────────
    @FXML private TextField searchIdTF;
    @FXML private Button searchBtn;
    @FXML private Button searchResetBtn;

    // ── Table ────────────────────────────────────────────────────
    @FXML private TableView<Karyawan> karyawanTable;
    @FXML private TableColumn<Karyawan, String> colId;
    @FXML private TableColumn<Karyawan, String> colNama;
    @FXML private TableColumn<Karyawan, String> colPosisi;
    @FXML private TableColumn<Karyawan, String> colAlamat;
    @FXML private TableColumn<Karyawan, String> colEmail;
    @FXML private TableColumn<Karyawan, String> colTelepon;
    @FXML private TableColumn<Karyawan, String> colUsername;
    @FXML private TableColumn<Karyawan, String> colStatus;

    private final ObservableList<Karyawan> dataList = FXCollections.observableArrayList();
    private DBConnectZeramix db;

    // Maksimal panjang nomor telepon
    private static final int MAX_TELEPON_LENGTH = 13;

    // Regex validasi format email standar
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    // ─────────────────────────────────────────────────────────────
    @FXML
    public void initialize() {
        db = new DBConnectZeramix();

        // Mapping kolom
        colId.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getIdKaryawan()));

        colNama.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getNama()));

        colPosisi.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getPosisi()));

        colAlamat.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getAlamat()));

        colEmail.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getEmail()));

        colTelepon.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getNomorTelepon()));

        colUsername.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getUsername()));

        colStatus.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getStatus()));

        karyawanTable.setItems(dataList);

        // ── Isi pilihan Posisi ──────────────────────────────────
        posisiCB.setItems(FXCollections.observableArrayList("Manager", "Kasir", "Admin"));

        // ── Validasi input nomor telepon: hanya angka, maks 13 digit ──
        nomorTeleponTF.textProperty().addListener((obs, oldVal, newVal) -> {
            String filtered = newVal.replaceAll("[^0-9]", "");
            if (filtered.length() > MAX_TELEPON_LENGTH) {
                filtered = filtered.substring(0, MAX_TELEPON_LENGTH);
            }
            if (!filtered.equals(newVal)) {
                nomorTeleponTF.setText(filtered);
            }
        });

        // Tekan ENTER di kolom search langsung memicu pencarian
        searchIdTF.setOnAction(e -> handleSearch());

        // ID field read-only
        idKaryawanTF.setEditable(false);
        idKaryawanTF.setStyle("-fx-background-color: #e0e0e0;");

        // Klik baris tabel → isi form
        karyawanTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, selected) -> {
                    if (selected != null) isiFormDariTabel(selected);
                }
        );

        karyawanTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        loadData();
        generateNextId();
    }

    // ── Load semua data dari DB ───────────────────────────────────
    private void loadData() {
        dataList.clear();
        try {
            CallableStatement cs = db.conn.prepareCall("{CALL sp_LihatKaryawan}");
            ResultSet rs = cs.executeQuery();
            while (rs.next()) {
                dataList.add(new Karyawan(
                        rs.getString("ID_Karyawan"),
                        rs.getString("Nama"),
                        rs.getString("Posisi"),
                        rs.getString("Alamat"),
                        rs.getString("Email"),
                        rs.getString("Nomor_telepon"),
                        rs.getString("Username"),
                        rs.getString("Password"),
                        rs.getString("Status")
                ));
            }
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Gagal memuat data: " + e.getMessage());
        }
    }

    // ── SEARCH BY ID (sp_GetKaryawanByID) ──────────────────────────
    @FXML
    private void handleSearch() {
        String keyword = searchIdTF.getText().trim();

        if (keyword.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Masukkan ID Karyawan yang ingin dicari.");
            return;
        }

        try {
            CallableStatement cs = db.conn.prepareCall("{CALL sp_GetKaryawanByID(?)}");
            cs.setString(1, keyword);
            ResultSet rs = cs.executeQuery();

            dataList.clear();
            boolean found = false;

            while (rs.next()) {
                found = true;
                dataList.add(new Karyawan(
                        rs.getString("ID_Karyawan"),
                        rs.getString("Nama"),
                        rs.getString("Posisi"),
                        rs.getString("Alamat"),
                        rs.getString("Email"),
                        rs.getString("Nomor_telepon"),
                        rs.getString("Username"),
                        rs.getString("Password"),
                        rs.getString("Status")
                ));
            }

            if (!found) {
                showAlert(Alert.AlertType.INFORMATION, "Tidak Ditemukan",
                        "Karyawan dengan ID \"" + keyword + "\" tidak ditemukan.");
            }
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Gagal mencari data: " + e.getMessage());
        }
    }

    // ── Kembali menampilkan semua data ──────────────────────────────
    @FXML
    private void handleSearchReset() {
        searchIdTF.clear();
        loadData();
    }

    // ── Generate ID berikutnya (preview di form) ──────────────────
    private void generateNextId() {
        try {
            ResultSet rs = db.stat.executeQuery(
                    "SELECT TOP 1 ID_Karyawan FROM Karyawan ORDER BY ID_Karyawan DESC"
            );
            if (rs.next()) {
                String lastId = rs.getString("ID_Karyawan"); // e.g. "KRY003"
                int num = Integer.parseInt(lastId.substring(3)) + 1;
                idKaryawanTF.setText(String.format("KRY%03d", num));
            } else {
                idKaryawanTF.setText("KRY001");
            }
        } catch (Exception e) {
            idKaryawanTF.setText("KRY001");
        }
    }

    // ── Isi form saat baris dipilih ───────────────────────────────
    private void isiFormDariTabel(Karyawan k) {
        idKaryawanTF.setText(k.getIdKaryawan());
        namaTF.setText(k.getNama());
        posisiCB.setValue(k.getPosisi());
        alamatTF.setText(k.getAlamat());
        emailTF.setText(k.getEmail());
        nomorTeleponTF.setText(k.getNomorTelepon());
        usernameTF.setText(k.getUsername());
        passwordTF.setText(k.getPassword());
    }

    // ── SIMPAN ────────────────────────────────────────────────────
    @FXML
    private void handleSimpan() {
        if (!validasiForm()) return;

        try {
            // sp_TambahKaryawan pakai OUTPUT parameter untuk ID
            CallableStatement cs = db.conn.prepareCall(
                    "{CALL sp_TambahKaryawan(?,?,?,?,?,?,?,?)}"
            );
            cs.setString(1, namaTF.getText().trim());
            cs.setString(2, posisiCB.getValue());
            cs.setString(3, alamatTF.getText().trim());
            cs.setString(4, emailTF.getText().trim());
            cs.setString(5, nomorTeleponTF.getText().trim());
            cs.setString(6, usernameTF.getText().trim());
            cs.setString(7, passwordTF.getText().trim());
            cs.registerOutParameter(8, Types.VARCHAR); // @p_ID_Karyawan_Out

            cs.execute();

            showAlert(Alert.AlertType.INFORMATION, "Sukses", "Karyawan berhasil disimpan.");
            loadData();
            handleReset();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Gagal menyimpan: " + e.getMessage());
        }
    }

    // ── UPDATE ────────────────────────────────────────────────────
    @FXML
    private void handleUpdate() {
        if (idKaryawanTF.getText().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih karyawan dari tabel terlebih dahulu.");
            return;
        }
        if (!validasiForm()) return;

        try {
            CallableStatement cs = db.conn.prepareCall(
                    "{CALL sp_UbahKaryawan(?,?,?,?,?,?,?,?)}"
            );
            cs.setString(1, idKaryawanTF.getText().trim());
            cs.setString(2, namaTF.getText().trim());
            cs.setString(3, posisiCB.getValue());
            cs.setString(4, alamatTF.getText().trim());
            cs.setString(5, emailTF.getText().trim());
            cs.setString(6, nomorTeleponTF.getText().trim());
            cs.setString(7, usernameTF.getText().trim());
            cs.setString(8, passwordTF.getText().trim());

            cs.execute();

            showAlert(Alert.AlertType.INFORMATION, "Sukses", "Data karyawan berhasil diupdate.");
            loadData();
            handleReset();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Gagal update: " + e.getMessage());
        }
    }

    // ── HAPUS (Soft Delete → Non-Aktif) ──────────────────────────
    @FXML
    private void handleHapus() {
        Karyawan selected = karyawanTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih karyawan dari tabel terlebih dahulu.");
            return;
        }

        Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION);
        konfirmasi.setTitle("Konfirmasi Hapus");
        konfirmasi.setHeaderText(null);
        konfirmasi.setContentText("Yakin ingin menonaktifkan karyawan: " + selected.getNama() + "?");
        if (konfirmasi.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        try {
            CallableStatement cs = db.conn.prepareCall("{CALL sp_HapusKaryawan(?)}");
            cs.setString(1, selected.getIdKaryawan());
            cs.execute();

            showAlert(Alert.AlertType.INFORMATION, "Sukses",
                    selected.getNama() + " berhasil dinonaktifkan (soft delete).");
            loadData();
            handleReset();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Gagal menghapus: " + e.getMessage());
        }
    }

    // ── RESET ─────────────────────────────────────────────────────
    @FXML
    private void handleReset() {
        namaTF.clear();
        posisiCB.setValue(null);
        alamatTF.clear();
        emailTF.clear();
        nomorTeleponTF.clear();
        usernameTF.clear();
        passwordTF.clear();
        karyawanTable.getSelectionModel().clearSelection();
        generateNextId();
    }

    // ── Validasi form ─────────────────────────────────────────────
    private boolean validasiForm() {
        if (namaTF.getText().isBlank()
                || posisiCB.getValue() == null
                || emailTF.getText().isBlank()
                || usernameTF.getText().isBlank()
                || passwordTF.getText().isBlank()) {
            showAlert(Alert.AlertType.WARNING, "Peringatan",
                    "Nama, Posisi, Email, Username, dan Password wajib diisi.");
            return false;
        }

        // Validasi format email
        if (!EMAIL_PATTERN.matcher(emailTF.getText().trim()).matches()) {
            showAlert(Alert.AlertType.WARNING, "Peringatan",
                    "Format email tidak valid. Contoh: nama@email.com");
            return false;
        }

        // Validasi nomor telepon: wajib diisi, hanya angka, maksimal 13 digit
        String telepon = nomorTeleponTF.getText().trim();
        if (telepon.isBlank()) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Nomor telepon wajib diisi.");
            return false;
        }
        if (!telepon.matches("[0-9]+")) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Nomor telepon hanya boleh berisi angka.");
            return false;
        }
        if (telepon.length() > MAX_TELEPON_LENGTH) {
            showAlert(Alert.AlertType.WARNING, "Peringatan",
                    "Nomor telepon maksimal " + MAX_TELEPON_LENGTH + " digit.");
            return false;
        }

        return true;
    }

    // ── Helper alert ──────────────────────────────────────────────
    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}