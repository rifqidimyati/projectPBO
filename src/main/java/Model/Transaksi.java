package Model;

import java.time.LocalDateTime;
import java.util.List;

public class Transaksi {
    private int id;
    private String kodeTransaksi;
    private int totalHarga;
    private int uangPembeli;
    private int kembalian;
    private LocalDateTime tanggal;
    private List<DetailTransaksi> details;

    public Transaksi() {}

    public Transaksi(String kodeTransaksi, int totalHarga, int uangPembeli, int kembalian) {
        this.kodeTransaksi = kodeTransaksi;
        this.totalHarga = totalHarga;
        this.uangPembeli = uangPembeli;
        this.kembalian = kembalian;
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getKodeTransaksi() { return kodeTransaksi; }
    public void setKodeTransaksi(String kodeTransaksi) { this.kodeTransaksi = kodeTransaksi; }

    public int getTotalHarga() { return totalHarga; }
    public void setTotalHarga(int totalHarga) { this.totalHarga = totalHarga; }

    public int getUangPembeli() { return uangPembeli; }
    public void setUangPembeli(int uangPembeli) { this.uangPembeli = uangPembeli; }

    public int getKembalian() { return kembalian; }
    public void setKembalian(int kembalian) { this.kembalian = kembalian; }

    public LocalDateTime getTanggal() { return tanggal; }
    public void setTanggal(LocalDateTime tanggal) { this.tanggal = tanggal; }

    public List<DetailTransaksi> getDetails() { return details; }
    public void setDetails(List<DetailTransaksi> details) { this.details = details; }
}