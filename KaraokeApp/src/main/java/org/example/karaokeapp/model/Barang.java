package org.example.karaokeapp.model;

public class Barang {

    private int    idBarang;
    private int    idRoom;
    private String namaRoom;
    private String namaBarang;
    private String kategoriBarang;
    private double hargaBarang;

    public Barang(int idBarang, int idRoom, String namaRoom,
                  String namaBarang, String kategoriBarang, double hargaBarang) {
        this.idBarang      = idBarang;
        this.idRoom        = idRoom;
        this.namaRoom      = namaRoom;
        this.namaBarang    = namaBarang;
        this.kategoriBarang = kategoriBarang;
        this.hargaBarang   = hargaBarang;
    }

    public int    getIdBarang()       { return idBarang; }
    public int    getIdRoom()         { return idRoom; }
    public String getNamaRoom()       { return namaRoom; }
    public String getNamaBarang()     { return namaBarang; }
    public String getKategoriBarang() { return kategoriBarang; }
    public double getHargaBarang()    { return hargaBarang; }

    public void setIdBarang(int idBarang)             { this.idBarang = idBarang; }
    public void setIdRoom(int idRoom)                 { this.idRoom = idRoom; }
    public void setNamaRoom(String namaRoom)          { this.namaRoom = namaRoom; }
    public void setNamaBarang(String namaBarang)      { this.namaBarang = namaBarang; }
    public void setKategoriBarang(String k)           { this.kategoriBarang = k; }
    public void setHargaBarang(double hargaBarang)    { this.hargaBarang = hargaBarang; }
}