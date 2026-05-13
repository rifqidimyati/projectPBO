package Dao;

import Model.Produk;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProdukDao {

    // Ambil semua produk + nama kategorinya (JOIN dengan tabel kategori)
    public List<Produk> getAll() throws SQLException {
        List<Produk> list = new ArrayList<>();
        String sql = "SELECT p.id, p.kode, p.nama, p.id_kategori, k.nama AS nama_kategori, "
                   + "p.harga, p.stok, p.FotoProduk "
                   + "FROM produk p "
                   + "LEFT JOIN kategori k ON p.id_kategori = k.id_kategori";

        try (Connection conn = BaseDao.getCon();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Produk(
                        rs.getInt("id"),
                        rs.getString("kode"),
                        rs.getString("nama"),
                        rs.getInt("id_kategori"),
                        rs.getString("nama_kategori"),
                        rs.getInt("harga"),
                        rs.getInt("stok"),
                        rs.getString("FotoProduk")
                ));
            }
        }
        return list;
    }

    // Tambah produk baru
    public boolean tambah(String kode, String nama, int id_kategori, int harga, int stok, String fotoProduk) throws SQLException {
        String sql = "INSERT INTO produk (kode, nama, id_kategori, harga, stok, FotoProduk) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = BaseDao.getCon();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kode);
            ps.setString(2, nama);
            ps.setInt(3, id_kategori);
            ps.setInt(4, harga);
            ps.setInt(5, stok);
            ps.setString(6, fotoProduk);
            return ps.executeUpdate() > 0;
        }
    }

    // Update produk
    public boolean update(int id, String kode, String nama, int id_kategori, int harga, int stok, String fotoProduk) throws SQLException {
        String sql = "UPDATE produk SET kode = ?, nama = ?, id_kategori = ?, harga = ?, stok = ?, FotoProduk = ? WHERE id = ?";
        try (Connection conn = BaseDao.getCon();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kode);
            ps.setString(2, nama);
            ps.setInt(3, id_kategori);
            ps.setInt(4, harga);
            ps.setInt(5, stok);
            ps.setString(6, fotoProduk);
            ps.setInt(7, id);
            return ps.executeUpdate() > 0;
        }
    }

    // Hapus produk
    public boolean hapus(int id) throws SQLException {
        String sql = "DELETE FROM produk WHERE id = ?";
        try (Connection conn = BaseDao.getCon();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // Ambil path foto berdasarkan id (untuk dipakai saat hapus file fisik)
    public String getFotoById(int id) throws SQLException {
        String sql = "SELECT FotoProduk FROM produk WHERE id = ?";
        try (Connection conn = BaseDao.getCon();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("FotoProduk");
                }
            }
        }
        return null;
    }
}