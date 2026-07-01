package org.example.karaokeapp.model;

public class Menu {
    private int idMenu;
    private String namaMenu;
    private String kategoriMenu;
    private double harga;
    private String statusMenu;

    public Menu(int idMenu, String namaMenu, String kategoriMenu,
                double harga, String statusMenu) {
        this.idMenu       = idMenu;
        this.namaMenu     = namaMenu;
        this.kategoriMenu = kategoriMenu;
        this.harga        = harga;
        this.statusMenu   = statusMenu;
    }

    public int    getIdMenu()       { return idMenu; }
    public String getNamaMenu()     { return namaMenu; }
    public String getKategoriMenu() { return kategoriMenu; }
    public double getHarga()        { return harga; }
    public String getStatusMenu()   { return statusMenu; }

    public void setIdMenu(int idMenu)             { this.idMenu = idMenu; }
    public void setNamaMenu(String namaMenu)       { this.namaMenu = namaMenu; }
    public void setKategoriMenu(String k)          { this.kategoriMenu = k; }
    public void setHarga(double harga)             { this.harga = harga; }
    public void setStatusMenu(String statusMenu)   { this.statusMenu = statusMenu; }
}