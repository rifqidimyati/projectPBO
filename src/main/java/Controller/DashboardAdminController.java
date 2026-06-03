package Controller;

import Dao.KategoriDao;
import Dao.ProdukDao;
import Model.Kategori;
import Model.Produk;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class DashboardAdminController implements Initializable {

    @FXML private Button btnDataBarang;
    @FXML private Button btnDataJenis;
    private TextField txtKode;
    @FXML private TextField txtNama;
    @FXML private TextField txtHarga;
    @FXML private TextField txtStok;
    @FXML private Button btnTambah;
    @FXML private Button btnEdit;
    @FXML private Button btnHapus;
    @FXML private Button btnTambahProduk;
    @FXML private ComboBox<Kategori> cmbKategory;
    @FXML private ImageView imgFoto;

    @FXML private TableView<Produk> tblProduk;
    @FXML private TableColumn<Produk, String> thKode;
    @FXML private TableColumn<Produk, String> thNama;
    @FXML private TableColumn<Produk, String> thKategory;
    @FXML private TableColumn<Produk, Integer> thHarga;
    @FXML private TableColumn<Produk, Integer> thStok;
    @FXML private TableColumn<Produk, String> thFoto;

    private final ProdukDao produkDAO = new ProdukDao();
    private final KategoriDao kategoriDAO = new KategoriDao();
    private ObservableList<Produk> dataProduk = FXCollections.observableArrayList();

    // Folder penyimpanan foto (otomatis dibuat di root project)
    private static final String FOLDER_FOTO = "foto_produk";
    private String pathFotoTerpilih; // path foto yang sedang dipilih user
    @FXML
    private Button btnRiwayat;
    @FXML
    private ComboBox<?> cmbKode;
    @FXML
    private Button Logout;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Pastikan folder foto_produk ada
        File folder = new File(FOLDER_FOTO);
        if (!folder.exists()) {
            folder.mkdirs();
        }

        setupTabel();
        loadKategori();
        loadData();

        // Klik baris tabel → otomatis isi semua field termasuk foto
        tblProduk.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                txtKode.setText(newVal.getKode());
                txtNama.setText(newVal.getNama());
                txtHarga.setText(String.valueOf(newVal.getHarga()));
                txtStok.setText(String.valueOf(newVal.getStok()));

                cmbKategory.getItems().stream()
                    .filter(k -> k.getId_kategori() == newVal.getId_kategori())
                    .findFirst()
                    .ifPresent(k -> cmbKategory.setValue(k));

                // Tampilkan foto produk yang dipilih
                pathFotoTerpilih = newVal.getFotoProduk();
                if (pathFotoTerpilih != null && !pathFotoTerpilih.isEmpty()) {
                    File f = new File(pathFotoTerpilih);
                    if (f.exists()) {
                        imgFoto.setImage(new Image(f.toURI().toString()));
                    } else {
                        imgFoto.setImage(null);
                    }
                } else {
                    imgFoto.setImage(null);
                }
            }
        });
    }

    private void setupTabel() {
        thKode.setCellValueFactory(new PropertyValueFactory<>("kode"));
        thNama.setCellValueFactory(new PropertyValueFactory<>("nama"));
        thKategory.setCellValueFactory(new PropertyValueFactory<>("namaKategori"));
        thHarga.setCellValueFactory(new PropertyValueFactory<>("harga"));
        thStok.setCellValueFactory(new PropertyValueFactory<>("stok"));
        thFoto.setCellValueFactory(new PropertyValueFactory<>("fotoProduk"));

        // Render kolom foto sebagai thumbnail
        thFoto.setCellFactory(col -> new TableCell<Produk, String>() {
            private final ImageView iv = new ImageView();
            {
                iv.setFitHeight(50);
                iv.setFitWidth(50);
                iv.setPreserveRatio(true);
            }

            @Override
            protected void updateItem(String path, boolean empty) {
                super.updateItem(path, empty);
                if (empty || path == null || path.isEmpty()) {
                    setGraphic(null);
                    setText(null);
                } else {
                    File file = new File(path);
                    if (file.exists()) {
                        iv.setImage(new Image(file.toURI().toString()));
                        setGraphic(iv);
                        setText(null);
                    } else {
                        setGraphic(null);
                        setText("(tidak ada)");
                    }
                }
            }
        });

        tblProduk.setItems(dataProduk);
    }

    private void loadKategori() {
        try {
            List<Kategori> listKategori = kategoriDAO.getAll();
            ObservableList<Kategori> kategoriList = FXCollections.observableArrayList(listKategori);
            cmbKategory.setItems(kategoriList);

            cmbKategory.setCellFactory(lv -> new ListCell<>() {
                @Override
                protected void updateItem(Kategori item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? null : item.getNama());
                }
            });
            cmbKategory.setButtonCell(new ListCell<>() {
                @Override
                protected void updateItem(Kategori item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? null : item.getNama());
                }
            });

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Gagal memuat kategori: " + e.getMessage());
        }
    }

    private void loadData() {
        try {
            dataProduk.clear();
            dataProduk.addAll(produkDAO.getAll());
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Gagal memuat data: " + e.getMessage());
        }
    }

    @FXML
    private void btnTambahProduk(ActionEvent event) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Pilih Foto Produk");
        fc.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
        );
        Stage stage = (Stage) btnTambahProduk.getScene().getWindow();
        File file = fc.showOpenDialog(stage);

        if (file != null) {
            try {
                // Salin file ke folder foto_produk dengan nama unik
                String ext = getExtension(file.getName());
                String namaFile = "produk_" + System.currentTimeMillis() + "." + ext;
                Path tujuan = Paths.get(FOLDER_FOTO, namaFile);
                Files.copy(file.toPath(), tujuan, StandardCopyOption.REPLACE_EXISTING);

                pathFotoTerpilih = tujuan.toString();
                imgFoto.setImage(new Image(tujuan.toUri().toString()));
            } catch (IOException e) {
                showAlert(Alert.AlertType.ERROR, "Gagal menyalin foto: " + e.getMessage());
            }
        }
    }

    @FXML
    private void btnTambah(ActionEvent event) {
        String kode = txtKode.getText().trim();
        String nama = txtNama.getText().trim();
        String hargaStr = txtHarga.getText().trim();
        String stokStr = txtStok.getText().trim();
        Kategori kategoriDipilih = cmbKategory.getValue();

        if (kode.isEmpty() || nama.isEmpty() || hargaStr.isEmpty() || stokStr.isEmpty() || kategoriDipilih == null) {
            showAlert(Alert.AlertType.ERROR, "Semua field harus diisi!");
            return;
        }

        if (pathFotoTerpilih == null || pathFotoTerpilih.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Pilih foto produk terlebih dahulu!");
            return;
        }

        try {
            int harga = Integer.parseInt(hargaStr);
            int stok = Integer.parseInt(stokStr);
            int id_kategori = kategoriDipilih.getId_kategori();

            boolean berhasil = produkDAO.tambah(kode, nama, id_kategori, harga, stok, pathFotoTerpilih);
            if (berhasil) {
                showAlert(Alert.AlertType.INFORMATION, "Data berhasil ditambahkan!");
                clearFields();
                loadData();
            } else {
                showAlert(Alert.AlertType.ERROR, "Gagal menambahkan data!");
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Harga dan Stok harus berupa angka!");
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error database: " + e.getMessage());
        }
    }

    @FXML
    private void btnEdit(ActionEvent event) {
        Produk dipilih = tblProduk.getSelectionModel().getSelectedItem();

        if (dipilih == null) {
            showAlert(Alert.AlertType.ERROR, "Pilih data yang ingin diedit dulu!");
            return;
        }

        String kode = txtKode.getText().trim();
        String nama = txtNama.getText().trim();
        String hargaStr = txtHarga.getText().trim();
        String stokStr = txtStok.getText().trim();
        Kategori kategoriDipilih = cmbKategory.getValue();

        if (kode.isEmpty() || nama.isEmpty() || hargaStr.isEmpty() || stokStr.isEmpty() || kategoriDipilih == null) {
            showAlert(Alert.AlertType.ERROR, "Semua field harus diisi!");
            return;
        }

        // Kalau user tidak pilih foto baru, pakai foto lama
        String fotoFinal = (pathFotoTerpilih != null && !pathFotoTerpilih.isEmpty())
                ? pathFotoTerpilih
                : dipilih.getFotoProduk();

        if (fotoFinal == null || fotoFinal.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Foto produk tidak boleh kosong!");
            return;
        }

        try {
            int harga = Integer.parseInt(hargaStr);
            int stok = Integer.parseInt(stokStr);
            int id_kategori = kategoriDipilih.getId_kategori();

            // Kalau foto diganti, hapus file foto lama
            String fotoLama = dipilih.getFotoProduk();
            boolean fotoBerubah = fotoLama != null && !fotoLama.equals(fotoFinal);

            boolean berhasil = produkDAO.update(dipilih.getId(), kode, nama, id_kategori, harga, stok, fotoFinal);
            if (berhasil) {
                if (fotoBerubah) {
                    hapusFileFoto(fotoLama);
                }
                showAlert(Alert.AlertType.INFORMATION, "Data berhasil diubah!");
                clearFields();
                tblProduk.getSelectionModel().clearSelection();
                loadData();
            } else {
                showAlert(Alert.AlertType.ERROR, "Gagal mengubah data!");
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Harga dan Stok harus berupa angka!");
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error database: " + e.getMessage());
        }
    }

    @FXML
    private void btnHapus(ActionEvent event) {
        Produk dipilih = tblProduk.getSelectionModel().getSelectedItem();

        if (dipilih == null) {
            showAlert(Alert.AlertType.ERROR, "Pilih data yang ingin dihapus dulu!");
            return;
        }

        Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION);
        konfirmasi.setTitle("Konfirmasi Hapus");
        konfirmasi.setHeaderText(null);
        konfirmasi.setContentText("Yakin ingin menghapus produk \"" + dipilih.getNama() + "\"?");
        konfirmasi.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    String fotoLama = dipilih.getFotoProduk();
                    boolean berhasil = produkDAO.hapus(dipilih.getId());
                    if (berhasil) {
                        // Hapus juga file fotonya
                        hapusFileFoto(fotoLama);

                        showAlert(Alert.AlertType.INFORMATION, "Data berhasil dihapus!");
                        clearFields();
                        tblProduk.getSelectionModel().clearSelection();
                        loadData();
                    } else {
                        showAlert(Alert.AlertType.ERROR, "Gagal menghapus data!");
                    }
                } catch (SQLException e) {
                    showAlert(Alert.AlertType.ERROR, "Error database: " + e.getMessage());
                }
            }
        });
    }

    private void hapusFileFoto(String path) {
        if (path != null && !path.isEmpty()) {
            File f = new File(path);
            if (f.exists()) {
                f.delete();
            }
        }
    }

    private void clearFields() {
        txtKode.clear();
        txtNama.clear();
        txtHarga.clear();
        txtStok.clear();
        cmbKategory.setValue(null);
        imgFoto.setImage(null);
        pathFotoTerpilih = null;
    }

    @FXML
    private void btnDataBarang(ActionEvent event) {
        // sudah di halaman ini
    }

    @FXML
    private void btnDataJenis(ActionEvent event) {
        loadScene("src/main/java/View/DataJenisAdmin.fxml", event);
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
            showAlert(Alert.AlertType.ERROR, "Gagal membuka halaman!");
            e.printStackTrace();
        }
    }

    private void showAlert(Alert.AlertType type, String pesan) {
        Alert alert = new Alert(type);
        alert.setTitle(type == Alert.AlertType.INFORMATION ? "Sukses" : "Peringatan");
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }

    private String getExtension(String fileName) {
        int i = fileName.lastIndexOf('.');
        return (i > 0) ? fileName.substring(i + 1) : "png";
    }

    @FXML
    private void btnRiwayat(ActionEvent event) {
        loadScene("src/main/java/View/Riwayat.fxml", event);
    }

    @FXML
private void Logout(ActionEvent event) {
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