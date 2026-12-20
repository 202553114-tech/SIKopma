package kopma.model;

import kopma.util.Validasi;

/** Petugas kasir yang login. Association dengan Penjualan. */
public class Kasir {
    private int id;
    private String username;
    private String nama;

    public Kasir() { }

    public Kasir(int id, String username, String nama) {
        this.id = id;
        setUsername(username);
        setNama(nama);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = Validasi.wajibIsi(username, "Username"); }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = Validasi.wajibIsi(nama, "Nama kasir"); }

    @Override public String toString() { return nama; }
}
