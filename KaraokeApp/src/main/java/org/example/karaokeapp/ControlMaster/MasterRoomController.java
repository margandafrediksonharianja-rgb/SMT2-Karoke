package org.example.karaokeapp.ControlMaster;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.example.karaokeapp.DBConnect.DBConnectZeramix;
import org.example.karaokeapp.model.Room;

import java.sql.CallableStatement;
import java.sql.ResultSet;

public class MasterRoomController {

    @FXML private TextField namaRoomTF;
    @FXML private TextField kapasitasTF;
    @FXML private TextField tarifWeekdayTF;
    @FXML private TextField tarifWeekendTF;
    @FXML private TextField tambahanPerJamTF;

    @FXML private ComboBox<String> jenisRoomCB;
    @FXML private ComboBox<String> statusCB;

    @FXML private TableView<Room> tabelRoom;

    @FXML private TableColumn<Room, Integer> colId;
    @FXML private TableColumn<Room, String> colNamaRoom;
    @FXML private TableColumn<Room, String> colJenisRoom;
    @FXML private TableColumn<Room, Integer> colKapasitas;
    @FXML private TableColumn<Room, Double> colTarifWeekday;
    @FXML private TableColumn<Room, Double> colTarifWeekend;
    @FXML private TableColumn<Room, Double> colTambahanPerJam;
    @FXML private TableColumn<Room, String> colStatus;

    @FXML private Label pesanLabel;

    private Room roomDipilih = null;

    @FXML
    public void initialize() {

        tabelRoom.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        jenisRoomCB.setItems(FXCollections.observableArrayList(
                "Reguler",
                "VIP",
                "VVIP"
        ));

        statusCB.setItems(FXCollections.observableArrayList(
                "Aktif",
                "Non-Aktif"
        ));

        // ================= MAPPING KOLOM =================

        colId.setCellValueFactory(data ->
                new javafx.beans.property.SimpleIntegerProperty(
                        data.getValue().getIdRoom()
                ).asObject()
        );

        colNamaRoom.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getNamaRoom()
                )
        );

        colJenisRoom.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getJenisRoom()
                )
        );

        colKapasitas.setCellValueFactory(data ->
                new javafx.beans.property.SimpleIntegerProperty(
                        data.getValue().getKapasitas()
                ).asObject()
        );

        colTarifWeekday.setCellValueFactory(data ->
                new javafx.beans.property.SimpleDoubleProperty(
                        data.getValue().getTarifWeekday()
                ).asObject()
        );

        colTarifWeekend.setCellValueFactory(data ->
                new javafx.beans.property.SimpleDoubleProperty(
                        data.getValue().getTarifWeekend()
                ).asObject()
        );

        colTambahanPerJam.setCellValueFactory(data ->
                new javafx.beans.property.SimpleDoubleProperty(
                        data.getValue().getTambahanPerJam()
                ).asObject()
        );

        colStatus.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getStatus()
                )
        );

        // ================= VALIDASI ANGKA =================

        kapasitasTF.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.matches("\\d*")) {
                kapasitasTF.setText(newVal.replaceAll("[^\\d]", ""));
            }
        });

        tarifWeekdayTF.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.matches("\\d*")) {
                tarifWeekdayTF.setText(newVal.replaceAll("[^\\d]", ""));
            }
        });

        tarifWeekendTF.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.matches("\\d*")) {
                tarifWeekendTF.setText(newVal.replaceAll("[^\\d]", ""));
            }
        });

        tambahanPerJamTF.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.matches("\\d*")) {
                tambahanPerJamTF.setText(newVal.replaceAll("[^\\d]", ""));
            }
        });

        loadTabel();

        // ================= KLIK TABEL =================

        tabelRoom.getSelectionModel().selectedItemProperty().addListener((obs, old, r) -> {

            if (r != null) {

                roomDipilih = r;

                namaRoomTF.setText(r.getNamaRoom());
                jenisRoomCB.setValue(r.getJenisRoom());
                kapasitasTF.setText(String.valueOf(r.getKapasitas()));
                tarifWeekdayTF.setText(String.valueOf(r.getTarifWeekday()));
                tarifWeekendTF.setText(String.valueOf(r.getTarifWeekend()));
                tambahanPerJamTF.setText(String.valueOf(r.getTambahanPerJam()));
                statusCB.setValue(r.getStatus());
            }
        });
    }

    // ================= LOAD TABEL =================

    private void loadTabel() {

        ObservableList<Room> list = FXCollections.observableArrayList();

        try {

            DBConnectZeramix db = new DBConnectZeramix();

            CallableStatement cs =
                    db.conn.prepareCall("{call sp_LihatRoom()}");

            ResultSet rs = cs.executeQuery();

            while (rs.next()) {

                list.add(new Room(
                        rs.getInt("ID_Room"),
                        rs.getString("NamaRoom"),
                        rs.getString("JenisRoom"),
                        rs.getInt("Kapasitas"),
                        rs.getDouble("TarifWeekday"),
                        rs.getDouble("TarifWeekend"),
                        rs.getDouble("TambahanPerJam"),
                        rs.getString("Status")
                ));
            }

            tabelRoom.setItems(list);
            tabelRoom.refresh();

        } catch (Exception e) {

            showAlert(Alert.AlertType.ERROR,
                    "Gagal Memuat Data",
                    e.getMessage());
        }
    }

    // ================= TAMBAH =================

    @FXML
    private void handleTambah() {

        if (!validasi()) return;

        try {

            DBConnectZeramix db = new DBConnectZeramix();

            CallableStatement cs =
                    db.conn.prepareCall(
                            "{call sp_TambahRoom(?,?,?,?,?,?,?)}"
                    );

            cs.setString(1, namaRoomTF.getText().trim());
            cs.setString(2, jenisRoomCB.getValue());
            cs.setInt(3, Integer.parseInt(kapasitasTF.getText()));
            cs.setDouble(4, Double.parseDouble(tarifWeekdayTF.getText()));
            cs.setDouble(5, Double.parseDouble(tarifWeekendTF.getText()));
            cs.setDouble(6, Double.parseDouble(tambahanPerJamTF.getText()));
            cs.setString(7, statusCB.getValue());

            cs.executeUpdate();

            showAlert(Alert.AlertType.INFORMATION,
                    "Berhasil",
                    "Room berhasil ditambahkan.");

            handleReset();
            loadTabel();

        } catch (Exception e) {

            showAlert(Alert.AlertType.ERROR,
                    "Gagal Tambah",
                    e.getMessage());
        }
    }

    // ================= UPDATE =================

    @FXML
    private void handleUpdate() {

        if (roomDipilih == null) {

            showAlert(Alert.AlertType.WARNING,
                    "Perhatian",
                    "Pilih room terlebih dahulu.");

            return;
        }

        if (!validasi()) return;

        try {

            DBConnectZeramix db = new DBConnectZeramix();

            CallableStatement cs =
                    db.conn.prepareCall(
                            "{call sp_UbahRoom(?,?,?,?,?,?,?,?)}"
                    );

            cs.setInt(1, roomDipilih.getIdRoom());
            cs.setString(2, namaRoomTF.getText().trim());
            cs.setString(3, jenisRoomCB.getValue());
            cs.setInt(4, Integer.parseInt(kapasitasTF.getText()));
            cs.setDouble(5, Double.parseDouble(tarifWeekdayTF.getText()));
            cs.setDouble(6, Double.parseDouble(tarifWeekendTF.getText()));
            cs.setDouble(7, Double.parseDouble(tambahanPerJamTF.getText()));
            cs.setString(8, statusCB.getValue());

            cs.executeUpdate();

            showAlert(Alert.AlertType.INFORMATION,
                    "Berhasil",
                    "Room berhasil diperbarui.");

            handleReset();
            loadTabel();

        } catch (Exception e) {

            showAlert(Alert.AlertType.ERROR,
                    "Gagal Update",
                    e.getMessage());
        }
    }

    // ================= HAPUS =================

    @FXML
    private void handleHapus() {

        if (roomDipilih == null) {

            showAlert(Alert.AlertType.WARNING,
                    "Perhatian",
                    "Pilih room terlebih dahulu.");

            return;
        }

        Alert konfirmasi =
                new Alert(Alert.AlertType.CONFIRMATION);

        konfirmasi.setTitle("Konfirmasi");
        konfirmasi.setHeaderText(null);
        konfirmasi.setContentText(
                "Yakin ingin menonaktifkan room?"
        );

        konfirmasi.showAndWait().ifPresent(response -> {

            if (response == ButtonType.OK) {

                try {

                    DBConnectZeramix db = new DBConnectZeramix();

                    CallableStatement cs =
                            db.conn.prepareCall(
                                    "{call sp_HapusRoom(?)}"
                            );

                    cs.setInt(1, roomDipilih.getIdRoom());

                    cs.executeUpdate();

                    showAlert(Alert.AlertType.INFORMATION,
                            "Berhasil",
                            "Room berhasil dinonaktifkan.");

                    handleReset();
                    loadTabel();

                } catch (Exception e) {

                    showAlert(Alert.AlertType.ERROR,
                            "Gagal Hapus",
                            e.getMessage());
                }
            }
        });
    }

    // ================= RESET =================

    @FXML
    private void handleReset() {

        roomDipilih = null;

        namaRoomTF.clear();
        kapasitasTF.clear();
        tarifWeekdayTF.clear();
        tarifWeekendTF.clear();
        tambahanPerJamTF.clear();

        jenisRoomCB.setValue(null);
        statusCB.setValue(null);

        pesanLabel.setText("");

        tabelRoom.getSelectionModel().clearSelection();
    }

    // ================= VALIDASI =================

    private boolean validasi() {

        if (namaRoomTF.getText().trim().isEmpty() ||
                jenisRoomCB.getValue() == null ||
                kapasitasTF.getText().trim().isEmpty() ||
                tarifWeekdayTF.getText().trim().isEmpty() ||
                tarifWeekendTF.getText().trim().isEmpty() ||
                tambahanPerJamTF.getText().trim().isEmpty()) {

            showAlert(Alert.AlertType.WARNING,
                    "Validasi",
                    "Semua field wajib diisi.");

            return false;
        }

        return true;
    }

    // ================= ALERT =================

    private void showAlert(Alert.AlertType type,
                           String title,
                           String message) {

        Platform.runLater(() -> {

            Alert alert = new Alert(type);

            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);

            alert.showAndWait();
        });
    }
}