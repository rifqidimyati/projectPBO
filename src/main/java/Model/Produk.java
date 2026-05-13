package Model;

public class Produk {
    private int id;
    private String kode;
    private String nama;
    private int id_kategori;
    private String namaKategori; // untuk tampil di tabel
    private int harga;
    private int stok;
    private String fotoProduk; // path file foto

    public Produk() {}

    public Produk(int id, String kode, String nama, int id_kategori, String namaKategori,
                  int harga, int stok, String fotoProduk) {
        this.id = id;
        this.kode = kode;
        this.nama = nama;
        this.id_kategori = id_kategori;
        this.namaKategori = namaKategori;
        this.harga = harga;
        this.stok = stok;
        this.fotoProduk = fotoProduk;
    }

    // GETTER
    public int getId() { return id; }
    public String getKode() { return kode; }
    public String getNama() { return nama; }
    public int getId_kategori() { return id_kategori; }
    public String getNamaKategori() { return namaKategori; }
    public int getHarga() { return harga; }
    public int getStok() { return stok; }
    public String getFotoProduk() { return fotoProduk; }

    // SETTER
    public void setId(int id) { this.id = id; }
    public void setKode(String kode) { this.kode = kode; }
    public void setNama(String nama) { this.nama = nama; }
    public void setId_kategori(int id_kategori) { this.id_kategori = id_kategori; }
    public void setNamaKategori(String namaKategori) { this.namaKategori = namaKategori; }
    public void setHarga(int harga) { this.harga = harga; }
    public void setStok(int stok) { this.stok = stok; }
    public void setFotoProduk(String fotoProduk) { this.fotoProduk = fotoProduk; }
}