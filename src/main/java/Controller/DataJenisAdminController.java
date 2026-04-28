package Controller;

import Dao.KategoriDao;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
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
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import Model.Kategori;

public class DataJenisAdminController implements Initializable {

    @FXML private Button btnDataBarang;
    @FXML private Button btnDataJenis;
    @FXML private TextField txtNama;
    @FXML private Button btnTambah;
    @FXML private Button btnEdit;
    @FXML private Button btnHapus;
    @FXML private TableView<Kategori> tblProduk;
    @FXML private TableColumn<Kategori, String> thNama;

    private final KategoriDao kategoriDAO = new KategoriDao();
    private ObservableList<Kategori> dataKategori = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        thNama.setCellValueFactory(new PropertyValueFactory<>("nama"));
        tblProduk.setItems(dataKategori);
        loadData();

        // Klik baris tabel → otomatis isi txtNama
        tblProduk.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                txtNama.setText(newVal.getNama());
            }
        });
    }

    private void loadData() {
        try {
            dataKategori.clear();
            dataKategori.addAll(kategoriDAO.getAll());
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Gagal memuat data: " + e.getMessage());
        }
    }

    @FXML
    private void btnTambah(ActionEvent event) {
        String nama = txtNama.getText().trim();

        if (nama.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Nama tidak boleh kosong!");
            return;
        }

        try {
            boolean berhasil = kategoriDAO.tambah(nama);
            if (berhasil) {
                showAlert(Alert.AlertType.INFORMATION, "Data berhasil ditambahkan!");
                txtNama.clear();
                loadData();
            } else {
                showAlert(Alert.AlertType.ERROR, "Gagal menambahkan data!");
            }
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error database: " + e.getMessage());
        }
    }

    @FXML
    private void btnEdit(ActionEvent event) {
        Kategori dipilih = tblProduk.getSelectionModel().getSelectedItem();

        if (dipilih == null) {
            showAlert(Alert.AlertType.ERROR, "Pilih data yang ingin diedit dulu!");
            return;
        }

        String namaBaru = txtNama.getText().trim();

        if (namaBaru.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Nama tidak boleh kosong!");
            return;
        }

        try {
            boolean berhasil = kategoriDAO.update(dipilih.getId_kategori(), namaBaru);
            if (berhasil) {
                showAlert(Alert.AlertType.INFORMATION, "Data berhasil diubah!");
                txtNama.clear();
                tblProduk.getSelectionModel().clearSelection();
                loadData();
            } else {
                showAlert(Alert.AlertType.ERROR, "Gagal mengubah data!");
            }
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error database: " + e.getMessage());
        }
    }

    @FXML
    private void btnHapus(ActionEvent event) {
        Kategori dipilih = tblProduk.getSelectionModel().getSelectedItem();

        if (dipilih == null) {
            showAlert(Alert.AlertType.ERROR, "Pilih data yang ingin dihapus dulu!");
            return;
        }

        Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION);
        konfirmasi.setTitle("Konfirmasi Hapus");
        konfirmasi.setHeaderText(null);
        konfirmasi.setContentText("Yakin ingin menghapus kategori \"" + dipilih.getNama() + "\"?");
        konfirmasi.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    boolean berhasil = kategoriDAO.hapus(dipilih.getId_kategori());
                    if (berhasil) {
                        showAlert(Alert.AlertType.INFORMATION, "Data berhasil dihapus!");
                        txtNama.clear();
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

    @FXML
    private void btnDataBarang(ActionEvent event) {
        loadScene("src/main/java/View/DashboardAdmin.fxml", event);
    }

    @FXML
    private void btnDataJenis(ActionEvent event) {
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