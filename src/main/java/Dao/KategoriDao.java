package Dao;

import Model.Kategori;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class KategoriDao {

    // Ambil semua data kategori
    public List<Kategori> getAll() throws SQLException {
        List<Kategori> list = new ArrayList<>();
        String sql = "SELECT id_kategori, nama, is_active FROM kategori WHERE is_active = 1";
        try (Connection conn = BaseDao.getCon();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Kategori(
                    rs.getInt("id_kategori"),
                    rs.getString("nama"),
                    rs.getInt("is_active")
                ));
            }
        }
        return list;
    }

    // Tambah kategori baru
    public boolean tambah(String nama) throws SQLException {
        String sql = "INSERT INTO kategori (nama, is_active) VALUES (?, 1)";
        try (Connection conn = BaseDao.getCon();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama);
            return ps.executeUpdate() > 0;
        }
    }

    // Update nama kategori
    public boolean update(int id_kategori, String namaBaru) throws SQLException {
        String sql = "UPDATE kategori SET nama = ? WHERE id_kategori = ?";
        try (Connection conn = BaseDao.getCon();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, namaBaru);
            ps.setInt(2, id_kategori);
            return ps.executeUpdate() > 0;
        }
    }

    // Hapus kategori
    public boolean hapus(int id_kategori) throws SQLException {
        String sql = "DELETE FROM kategori WHERE id_kategori = ?";
        try (Connection conn = BaseDao.getCon();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id_kategori);
            return ps.executeUpdate() > 0;
        }
    }
}