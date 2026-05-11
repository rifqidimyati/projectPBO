package Dao;

import Model.Produk;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProdukDao {

    public List<Produk> getAll() throws SQLException {
        List<Produk> list = new ArrayList<>();
        String sql = "SELECT p.id, p.kode, p.nama, p.id_kategori, k.nama AS namaKategori, p.harga, p.stok " +
                     "FROM produk p LEFT JOIN kategori k ON p.id_kategori = k.id_kategori";
        try (Connection conn = BaseDao.getCon();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Produk(
                    rs.getInt("id"),
                    rs.getString("kode"),
                    rs.getString("nama"),
                    rs.getInt("id_kategori"),
                    rs.getString("namaKategori"),
                    rs.getInt("harga"),
                    rs.getInt("stok")
                ));
            }
        }
        return list;
    }

    public boolean tambah(String kode, String nama, int id_kategori, int harga, int stok) throws SQLException {
        String sql = "INSERT INTO produk (kode, nama, id_kategori, harga, stok) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = BaseDao.getCon();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kode);
            ps.setString(2, nama);
            ps.setInt(3, id_kategori);
            ps.setInt(4, harga);
            ps.setInt(5, stok);
            return ps.executeUpdate() > 0;
        }
    }

    // Update produk
    public boolean update(int id, String kode, String nama, int id_kategori, int harga, int stok) throws SQLException {
        String sql = "UPDATE produk SET kode=?, nama=?, id_kategori=?, harga=?, stok=? WHERE id=?";
        try (Connection conn = BaseDao.getCon();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kode);
            ps.setString(2, nama);
            ps.setInt(3, id_kategori);
            ps.setInt(4, harga);
            ps.setInt(5, stok);
            ps.setInt(6, id);
            return ps.executeUpdate() > 0;
        }
    }

    // Hapus produk
    public boolean hapus(int id) throws SQLException {
        String sql = "DELETE FROM produk WHERE id=?";
        try (Connection conn = BaseDao.getCon();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}