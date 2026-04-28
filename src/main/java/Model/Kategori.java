package Model;

public class Kategori {
    private int id_kategori;
    private String nama;
    private int is_active;

    // Konstruktor kosong
    public Kategori() {}

    // Konstruktor tambah data baru
    public Kategori(String nama) {
        this.nama = nama;
        this.is_active = 1;
    }

    // Konstruktor lengkap
    public Kategori(int id_kategori, String nama, int is_active) {
        this.id_kategori = id_kategori;
        this.nama = nama;
        this.is_active = is_active;
    }

    // GETTER
    public int getId_kategori() { return id_kategori; }
    public String getNama() { return nama; }
    public int getIs_active() { return is_active; }

    // SETTER
    public void setId_kategori(int id_kategori) { this.id_kategori = id_kategori; }
    public void setNama(String nama) { this.nama = nama; }
    public void setIs_active(int is_active) { this.is_active = is_active; }
}