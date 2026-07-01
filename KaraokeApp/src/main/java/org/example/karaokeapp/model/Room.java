package org.example.karaokeapp.model;

public class Room {

    private int idRoom;
    private String namaRoom;
    private String jenisRoom;
    private int kapasitas;
    private double tarifWeekday;
    private double tarifWeekend;
    private double tambahanPerJam;
    private String status;

    public Room(int idRoom,
                String namaRoom,
                String jenisRoom,
                int kapasitas,
                double tarifWeekday,
                double tarifWeekend,
                double tambahanPerJam,
                String status) {

        this.idRoom = idRoom;
        this.namaRoom = namaRoom;
        this.jenisRoom = jenisRoom;
        this.kapasitas = kapasitas;
        this.tarifWeekday = tarifWeekday;
        this.tarifWeekend = tarifWeekend;
        this.tambahanPerJam = tambahanPerJam;
        this.status = status;
    }

    // Getter

    public int getIdRoom() {
        return idRoom;
    }

    public String getNamaRoom() {
        return namaRoom;
    }

    public String getJenisRoom() {
        return jenisRoom;
    }

    public int getKapasitas() {
        return kapasitas;
    }

    public double getTarifWeekday() {
        return tarifWeekday;
    }

    public double getTarifWeekend() {
        return tarifWeekend;
    }

    public double getTambahanPerJam() {
        return tambahanPerJam;
    }

    public String getStatus() {
        return status;
    }

    // Setter

    public void setIdRoom(int idRoom) {
        this.idRoom = idRoom;
    }

    public void setNamaRoom(String namaRoom) {
        this.namaRoom = namaRoom;
    }

    public void setJenisRoom(String jenisRoom) {
        this.jenisRoom = jenisRoom;
    }

    public void setKapasitas(int kapasitas) {
        this.kapasitas = kapasitas;
    }

    public void setTarifWeekday(double tarifWeekday) {
        this.tarifWeekday = tarifWeekday;
    }

    public void setTarifWeekend(double tarifWeekend) {
        this.tarifWeekend = tarifWeekend;
    }

    public void setTambahanPerJam(double tambahanPerJam) {
        this.tambahanPerJam = tambahanPerJam;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}