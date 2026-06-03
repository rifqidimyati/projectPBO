package Controller;

import Dao.TransaksiDao;
import Model.DetailTransaksi;
import Model.Produk;
import Model.Transaksi;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class TransaksiController implements Initializable {

    @FXML private ComboBox<String> cmbKode;  // isi: kode produk
    @FXML private TextField txtNama;
    @FXML private TextField txtPCS;
    @FXML private TextField txtHarga;
    @FXML private TextField txtTotalHarga;
    @FXML private TextField txtStok11;
    @FXML private TextField txtStok111;
    @FXML private ImageView imgFoto;

    @FXML private TableView<DetailTransaksi> tblProduk;
    @FXML private TableColumn<DetailTransaksi, String>  thKode;
    @FXML private TableColumn<DetailTransaksi, String>  thNama;
    @FXML private TableColumn<DetailTransaksi, Integer> thHarga;
    @FXML private TableColumn<DetailTransaksi, Integer> thPCS;
    @FXML private TableColumn<DetailTransaksi, Integer> thTotal;

    @FXML private Button btnDataBarang;
    @FXML private Button btnGoToPageTransaksi;
    @FXML private Button btnTambahKeranjang;
    @FXML private Button btnTransaksi;

    private final TransaksiDao transaksiDao = new TransaksiDao();
    private final ObservableList<DetailTransaksi> keranjang = FXCollections.observableArrayList();

    private int idProdukDipilih = -1;
    private int stokTersedia    = 0;
    @FXML
    private Button btnLogout;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Bind kolom tabel
        thKode.setCellValueFactory(new PropertyValueFactory<>("kodeProduk"));
        thNama.setCellValueFactory(new PropertyValueFactory<>("namaProduk"));
        thHarga.setCellValueFactory(new PropertyValueFactory<>("harga"));
        thPCS.setCellValueFactory(new PropertyValueFactory<>("pcs"));
        thTotal.setCellValueFactory(new PropertyValueFactory<>("total"));

        tblProduk.setItems(keranjang);

        // Load semua kode produk ke ComboBox
        loadKodeProduk();

        // Listener: saat user pilih kode dari ComboBox, auto-fill nama, harga, foto
        cmbKode.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && !newVal.isEmpty()) {
                cariProduk(newVal);
            }
        });

        // Auto-hitung kembalian saat uang pembeli diketik
        txtStok11.textProperty().addListener((obs, lama, baru) -> hitungKembalian());

        // Field read-only
        txtNama.setEditable(false);
        txtHarga.setEditable(false);
        txtTotalHarga.setEditable(false);
        txtStok111.setEditable(false);
    }

    private void loadKodeProduk() {
        try {
            List<String> listKode = transaksiDao.getAllKodeProduk();
            cmbKode.setItems(FXCollections.observableArrayList(listKode));
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Gagal memuat daftar produk: " + e.getMessage());
        }
    }

    private void cariProduk(String kode) {
        // Reset dulu sebelum isi ulang
        txtNama.clear();
        txtHarga.clear();
        imgFoto.setImage(null);
        idProdukDipilih = -1;
        stokTersedia = 0;

        try {
            ResultSet rs = transaksiDao.cariProdukByKode(kode);
            if (rs.next()) {
                idProdukDipilih = rs.getInt("id");
                stokTersedia    = rs.getInt("stok");

                txtNama.setText(rs.getString("nama"));
                txtHarga.setText(String.valueOf(rs.getInt("harga")));

                String fotoPath = rs.getString("FotoProduk");
                if (fotoPath != null && !fotoPath.isEmpty()) {
                    File f = new File(fotoPath);
                    if (f.exists()) {
                        imgFoto.setImage(new Image(f.toURI().toString()));
                    }
                }

                txtPCS.requestFocus();
            }
        } catch (SQLException ex) {
            showAlert(Alert.AlertType.ERROR, "Error Database", ex.getMessage());
        }
    }

    @FXML
    private void btnTambahKeranjang() {
        if (idProdukDipilih == -1) {
            showAlert(Alert.AlertType.WARNING, "Pilih Produk", "Pilih kode produk terlebih dahulu.");
            cmbKode.requestFocus();
            return;
        }

        String pcsStr = txtPCS.getText().trim();
        if (pcsStr.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "PCS Kosong", "Isi jumlah PCS terlebih dahulu.");
            txtPCS.requestFocus();
            return;
        }

        int pcs;
        try {
            pcs = Integer.parseInt(pcsStr);
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Format Salah", "PCS harus berupa angka.");
            txtPCS.clear();
            txtPCS.requestFocus();
            return;
        }

        if (pcs <= 0) {
            showAlert(Alert.AlertType.WARNING, "PCS Tidak Valid", "PCS harus lebih dari 0.");
            txtPCS.clear();
            txtPCS.requestFocus();
            return;
        }

        int pcsKeranjang = keranjang.stream()
                .filter(d -> d.getIdProduk() == idProdukDipilih)
                .mapToInt(DetailTransaksi::getPcs)
                .sum();

        if (pcs + pcsKeranjang > stokTersedia) {
            showAlert(Alert.AlertType.WARNING, "Stok Tidak Cukup",
                      "Stok tersedia: " + stokTersedia +
                      "\nSudah di keranjang: " + pcsKeranjang +
                      "\nMaksimal bisa tambah: " + (stokTersedia - pcsKeranjang));
            txtPCS.clear();
            txtPCS.requestFocus();
            return;
        }

        int harga = Integer.parseInt(txtHarga.getText().trim());
        String kode = cmbKode.getValue();

        Optional<DetailTransaksi> existing = keranjang.stream()
                .filter(d -> d.getIdProduk() == idProdukDipilih)
                .findFirst();

        if (existing.isPresent()) {
            DetailTransaksi d = existing.get();
            int baru = d.getPcs() + pcs;
            d.setPcs(baru);
            d.setTotal(d.getHarga() * baru);
            tblProduk.refresh();
        } else {
            keranjang.add(new DetailTransaksi(
                    idProdukDipilih,
                    kode,
                    txtNama.getText().trim(),
                    harga, pcs
            ));
        }

        updateTotalHarga();
        resetFormProduk();
        cmbKode.requestFocus();
    }

    @FXML
    private void btnTransaksi() {
        if (keranjang.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Keranjang Kosong", "Tambahkan produk ke keranjang terlebih dahulu.");
            return;
        }

        String uangStr = txtStok11.getText().trim();
        if (uangStr.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Uang Pembeli", "Isi uang pembeli terlebih dahulu.");
            txtStok11.requestFocus();
            return;
        }

        int uangPembeli;
        try {
            uangPembeli = Integer.parseInt(uangStr);
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Format Salah", "Uang pembeli harus berupa angka.");
            txtStok11.clear();
            txtStok11.requestFocus();
            return;
        }

        int totalHarga = Integer.parseInt(txtTotalHarga.getText().trim());

        if (uangPembeli < totalHarga) {
            showAlert(Alert.AlertType.WARNING, "Uang Kurang",
                      "Uang pembeli tidak cukup.\nKurang: Rp " + String.format("%,d", (totalHarga - uangPembeli)));
            txtStok11.requestFocus();
            return;
        }

        int kembalian = uangPembeli - totalHarga;
        String kodeTransaksi = "TRX-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        Transaksi transaksi = new Transaksi(kodeTransaksi, totalHarga, uangPembeli, kembalian);

        try {
            boolean ok = transaksiDao.simpan(transaksi, new ArrayList<>(keranjang));
            if (ok) {
                txtStok111.setText(String.format("%,d", kembalian));
                showAlert(Alert.AlertType.INFORMATION, "Transaksi Berhasil",
                          "Kode Transaksi : " + kodeTransaksi +
                          "\nTotal Harga   : Rp " + String.format("%,d", totalHarga) +
                          "\nUang Pembeli  : Rp " + String.format("%,d", uangPembeli) +
                          "\nKembalian     : Rp " + String.format("%,d", kembalian));
                resetSemua();
            }
        } catch (SQLException ex) {
            showAlert(Alert.AlertType.ERROR, "Gagal Menyimpan Transaksi", ex.getMessage());
        }
    }

    @FXML
    private void btnDataBarang(ActionEvent event) {
        loadScene("src/main/java/View/DashboardKasir.fxml", event);
    }

    @FXML
    private void btnGoToPageTransaksi() {
        // sudah di halaman ini
    }

    private void loadScene(String path, ActionEvent event) {
        try {
            URL url = new File(path).toURI().toURL();
            Parent root = FXMLLoader.load(url);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.centerOnScreen();
            stage.show();
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Gagal", "Gagal membuka halaman!");
            e.printStackTrace();
        }
    }

    private void updateTotalHarga() {
        int total = keranjang.stream().mapToInt(DetailTransaksi::getTotal).sum();
        txtTotalHarga.setText(String.valueOf(total));
        hitungKembalian();
    }

    private void hitungKembalian() {
        try {
            int total = txtTotalHarga.getText().isEmpty() ? 0 : Integer.parseInt(txtTotalHarga.getText().trim());
            int uang  = txtStok11.getText().isEmpty()     ? 0 : Integer.parseInt(txtStok11.getText().trim());
            txtStok111.setText(uang >= total ? String.valueOf(uang - total) : "0");
        } catch (NumberFormatException ignored) {}
    }

    private void resetFormProduk() {
        cmbKode.setValue(null);
        txtNama.clear();
        txtPCS.clear();
        txtHarga.clear();
        imgFoto.setImage(null);
        idProdukDipilih = -1;
        stokTersedia = 0;
    }

    private void resetSemua() {
        keranjang.clear();
        txtTotalHarga.clear();
        txtStok11.clear();
        txtStok111.clear();
        resetFormProduk();
    }

    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    @FXML
    private void btnLogout(ActionEvent event) {
          // 1. Tampilkan konfirmasi pop-up biar tidak sengaja kepencet
    Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
    alert.setTitle("Konfirmasi Logout");
    alert.setHeaderText(null);
    alert.setContentText("Apakah Anda yakin ingin keluar dari sistem?");

    // 2. Jika user menekan tombol OK, jalankan proses logout
    alert.showAndWait().ifPresent(response -> {
        if (response == ButtonType.OK) {
            // Arahkan kembali ke file login kamu
            loadScene("src/main/java/View/Login.fxml", event);
        }
    });
    }
}