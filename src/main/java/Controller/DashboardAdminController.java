package Controller;

import Dao.KategoriDao;
import Dao.ProdukDao;
import Model.Kategori;
import Model.Produk;
import java.io.File;
import java.io.IOException;
import java.net.URL;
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
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

public class DashboardAdminController implements Initializable {

    @FXML private Button btnDataBarang;
    @FXML private Button btnDataJenis;
    @FXML private TextField txtKode;
    @FXML private TextField txtNama;
    @FXML private TextField txtHarga;
    @FXML private TextField txtStok;
    @FXML private Button btnTambah;
    @FXML private Button btnEdit;
    @FXML private Button btnHapus;
    @FXML private ComboBox<Kategori> cmbKategory;
    @FXML private TableView<Produk> tblProduk;
    @FXML private TableColumn<Produk, String> thKode;
    @FXML private TableColumn<Produk, String> thNama;
    @FXML private TableColumn<Produk, String> thKategory;
    @FXML private TableColumn<Produk, Integer> thHarga;
    @FXML private TableColumn<Produk, Integer> thStok;

    private final ProdukDao produkDAO = new ProdukDao();
    private final KategoriDao kategoriDAO = new KategoriDao();
    private ObservableList<Produk> dataProduk = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupTabel();
        loadKategori();
        loadData();

        // Klik baris tabel → otomatis isi semua field
        tblProduk.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                txtKode.setText(newVal.getKode());
                txtNama.setText(newVal.getNama());
                txtHarga.setText(String.valueOf(newVal.getHarga()));
                txtStok.setText(String.valueOf(newVal.getStok()));

                // Set ComboBox sesuai kategori produk yang dipilih
                cmbKategory.getItems().stream()
                    .filter(k -> k.getId_kategori() == newVal.getId_kategori())
                    .findFirst()
                    .ifPresent(k -> cmbKategory.setValue(k));
            }
        });
    }

    private void setupTabel() {
        thKode.setCellValueFactory(new PropertyValueFactory<>("kode"));
        thNama.setCellValueFactory(new PropertyValueFactory<>("nama"));
        thKategory.setCellValueFactory(new PropertyValueFactory<>("namaKategori"));
        thHarga.setCellValueFactory(new PropertyValueFactory<>("harga"));
        thStok.setCellValueFactory(new PropertyValueFactory<>("stok"));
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

        try {
            int harga = Integer.parseInt(hargaStr);
            int stok = Integer.parseInt(stokStr);
            int id_kategori = kategoriDipilih.getId_kategori();

            boolean berhasil = produkDAO.tambah(kode, nama, id_kategori, harga, stok);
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

        try {
            int harga = Integer.parseInt(hargaStr);
            int stok = Integer.parseInt(stokStr);
            int id_kategori = kategoriDipilih.getId_kategori();

            boolean berhasil = produkDAO.update(dipilih.getId(), kode, nama, id_kategori, harga, stok);
            if (berhasil) {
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
                    boolean berhasil = produkDAO.hapus(dipilih.getId());
                    if (berhasil) {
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

    private void clearFields() {
        txtKode.clear();
        txtNama.clear();
        txtHarga.clear();
        txtStok.clear();
        cmbKategory.setValue(null);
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
}