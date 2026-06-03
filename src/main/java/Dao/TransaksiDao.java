package Dao;
import Model.DetailTransaksi;
import Model.Transaksi;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransaksiDao {

    public boolean simpan(Transaksi t, List<DetailTransaksi> details) throws SQLException {
        String sqlTransaksi = "INSERT INTO transaksi (kode_transaksi, total_harga, uang_pembeli, kembalian) "
                            + "VALUES (?, ?, ?, ?)";
        String sqlDetail    = "INSERT INTO detail_transaksi "
                            + "(id_transaksi, id_produk, kode_produk, nama_produk, harga, pcs, total) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        String sqlStok      = "UPDATE produk SET stok = stok - ? WHERE id = ?";
        Connection conn = BaseDao.getCon();
        try {
            conn.setAutoCommit(false);
            int idTransaksi;
            try (PreparedStatement ps = conn.prepareStatement(sqlTransaksi, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, t.getKodeTransaksi());
                ps.setInt(2, t.getTotalHarga());
                ps.setInt(3, t.getUangPembeli());
                ps.setInt(4, t.getKembalian());
                ps.executeUpdate();
                ResultSet rs = ps.getGeneratedKeys();
                rs.next();
                idTransaksi = rs.getInt(1);
            }
            try (PreparedStatement psDetail = conn.prepareStatement(sqlDetail);
                 PreparedStatement psStok   = conn.prepareStatement(sqlStok)) {
                for (DetailTransaksi d : details) {
                    psDetail.setInt(1, idTransaksi);
                    psDetail.setInt(2, d.getIdProduk());
                    psDetail.setString(3, d.getKodeProduk());
                    psDetail.setString(4, d.getNamaProduk());
                    psDetail.setInt(5, d.getHarga());
                    psDetail.setInt(6, d.getPcs());
                    psDetail.setInt(7, d.getTotal());
                    psDetail.addBatch();
                    psStok.setInt(1, d.getPcs());
                    psStok.setInt(2, d.getIdProduk());
                    psStok.addBatch();
                }
                psDetail.executeBatch();
                psStok.executeBatch();
            }
            conn.commit();
            return true;
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
            conn.close();
        }
    }
    // AMBIL DETAIL BARANG BERDASARKAN ID TRANSAKSI UNTUK POP-UP
    public List<DetailTransaksi> getDetailByTransaksiId(int idTransaksi) throws SQLException {
        List<DetailTransaksi> list = new ArrayList<>();
        String sql = "SELECT * FROM detail_transaksi WHERE id_transaksi = ?";
        try (Connection conn = BaseDao.getCon();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTransaksi);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DetailTransaksi d = new DetailTransaksi();
                    d.setId(rs.getInt("id"));
                    d.setIdTransaksi(rs.getInt("id_transaksi"));
                    d.setIdProduk(rs.getInt("id_produk"));
                    d.setKodeProduk(rs.getString("kode_produk"));
                    d.setNamaProduk(rs.getString("nama_produk"));
                    d.setHarga(rs.getInt("harga"));
                    d.setPcs(rs.getInt("pcs"));
                    d.setTotal(rs.getInt("total"));
                    list.add(d);
                }
            }
        }
        return list;
    }
    
    public List<Transaksi> getAllTransaksi() throws SQLException {
        List<Transaksi> list = new ArrayList<>();
        String sql = "SELECT * FROM transaksi ORDER BY tanggal DESC";
        try (Connection conn = BaseDao.getCon();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Transaksi t = new Transaksi();
                t.setId(rs.getInt("id"));
                t.setKodeTransaksi(rs.getString("kode_transaksi"));
                t.setTotalHarga(rs.getInt("total_harga"));
                t.setUangPembeli(rs.getInt("uang_pembeli"));
                t.setKembalian(rs.getInt("kembalian"));
                t.setTanggal(rs.getTimestamp("tanggal").toLocalDateTime());
                list.add(t);
            }
        }
        return list;
    }

    public ResultSet cariProdukByKode(String kode) throws SQLException {
        String sql = "SELECT id, kode, nama, harga, stok, FotoProduk FROM produk WHERE kode = ?";
        Connection conn = BaseDao.getCon();
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, kode);
        return ps.executeQuery();
    }

    // ── Baru: ambil semua kode produk untuk ComboBox ──────────────
    public List<String> getAllKodeProduk() throws SQLException {
        List<String> list = new ArrayList<>();
        String sql = "SELECT kode FROM produk ORDER BY kode";
        Connection conn = BaseDao.getCon();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(rs.getString("kode"));
            }
        } finally {
            conn.close();
        }
        return list;
    }
}