package Model;

public class DetailTransaksi {
    private int id;
    private int idTransaksi;
    private int idProduk;
    private String kodeProduk;
    private String namaProduk;
    private int harga;
    private int pcs;
    private int total;

    public DetailTransaksi() {}

    public DetailTransaksi(int idProduk, String kodeProduk, String namaProduk, int harga, int pcs) {
        this.idProduk = idProduk;
        this.kodeProduk = kodeProduk;
        this.namaProduk = namaProduk;
        this.harga = harga;
        this.pcs = pcs;
        this.total = harga * pcs;
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdTransaksi() { return idTransaksi; }
    public void setIdTransaksi(int idTransaksi) { this.idTransaksi = idTransaksi; }

    public int getIdProduk() { return idProduk; }
    public void setIdProduk(int idProduk) { this.idProduk = idProduk; }

    public String getKodeProduk() { return kodeProduk; }
    public void setKodeProduk(String kodeProduk) { this.kodeProduk = kodeProduk; }

    public String getNamaProduk() { return namaProduk; }
    public void setNamaProduk(String namaProduk) { this.namaProduk = namaProduk; }

    public int getHarga() { return harga; }
    public void setHarga(int harga) { this.harga = harga; }

    public int getPcs() { return pcs; }
    public void setPcs(int pcs) { this.pcs = pcs; }

    public int getTotal() { return total; }
    public void setTotal(int total) { this.total = total; }
}