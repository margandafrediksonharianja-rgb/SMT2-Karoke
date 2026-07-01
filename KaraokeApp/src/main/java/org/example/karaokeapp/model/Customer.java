
package org.example.karaokeapp.model;

public class Customer {
    private String idPelanggan;  // format CUS001, CUS002, dst (auto-generate dari DB)
    private String namaPelanggan, nomorTelepon, alamat, email;

    public Customer(String idPelanggan, String namaPelanggan, String nomorTelepon,
                    String alamat, String email) {
        this.idPelanggan = idPelanggan;
        this.namaPelanggan = namaPelanggan;
        this.nomorTelepon = nomorTelepon;
        this.alamat = alamat;
        this.email = email;
    }

    public String getIdPelanggan()    { return idPelanggan; }
    public String getNamaPelanggan()  { return namaPelanggan; }
    public String getNomorTelepon()   { return nomorTelepon; }
    public String getAlamat()         { return alamat; }
    public String getEmail()          { return email; }

    public void setIdPelanggan(String idPelanggan)      { this.idPelanggan = idPelanggan; }
    public void setNamaPelanggan(String namaPelanggan)  { this.namaPelanggan = namaPelanggan; }
    public void setNomorTelepon(String nomorTelepon)    { this.nomorTelepon = nomorTelepon; }
    public void setAlamat(String alamat)                { this.alamat = alamat; }
    public void setEmail(String email)                  { this.email = email; }
}