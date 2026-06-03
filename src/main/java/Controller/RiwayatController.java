package Controller;

import Dao.TransaksiDao;
import Model.DetailTransaksi;
import Model.Transaksi;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class RiwayatController {

    // Komponen dari FXML kamu yang sudah ada
    @FXML private TableView<Transaksi> tblProduk;
    @FXML private TableColumn<Transaksi, String> thNama;      // ID Transaksi / Kode
    @FXML private TableColumn<Transaksi, LocalDateTime> thNama1; // Tanggal
    @FXML private TableColumn<Transaksi, Integer> thNama11;    // Total
    @FXML private TableColumn<Transaksi, Integer> thNama111;   // Uang Pembeli
    @FXML private TableColumn<Transaksi, String> thNama1111;   // Kolom Keterangan/Detail

    private final TransaksiDao dao = new TransaksiDao();
    @FXML
    private Button btnDataBarang;
    @FXML
    private Button btnDataJenis;
    @FXML
    private Button btnRiwayat;
    @FXML
    private Button btnLogout;

    public void initialize() {
        // 1. Map properti dari Model Transaksi ke Kolom TableView FXML kamu
        thNama.setCellValueFactory(new PropertyValueFactory<>("kodeTransaksi"));
        thNama1.setCellValueFactory(new PropertyValueFactory<>("tanggal"));
        thNama11.setCellValueFactory(new PropertyValueFactory<>("totalHarga"));
        thNama111.setCellValueFactory(new PropertyValueFactory<>("uangPembeli"));
        
        // Kasih text default di kolom detail buat penanda info ke user
        thNama1111.setCellFactory(tc -> new javafx.scene.control.TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : "Detail Transaksi");
            }
        });

        // 2. Load data transaksi saat halaman dibuka
        loadDataTransaksi();

        // 3. Deteksi DOUBLE CLICK pada baris tabel untuk pop-up detail
        tblProduk.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) { 
                Transaksi tTerpilih = tblProduk.getSelectionModel().getSelectedItem();
                if (tTerpilih != null) {
                    munculkanPopUpDetailInstan(tTerpilih);
                }
            }
        });
    }

    private void loadDataTransaksi() {
        try {
            List<Transaksi> list = dao.getAllTransaksi();
            ObservableList<Transaksi> data = FXCollections.observableArrayList(list);
            tblProduk.setItems(data);
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Gagal memuat data transaksi: " + e.getMessage());
        }
    }

    private void munculkanPopUpDetailInstan(Transaksi t) {
        // Buat Jendela/Stage Baru secara instan lewat kode Java
        Stage popupStage = new Stage();
        popupStage.initModality(Modality.APPLICATION_MODAL); // Kunci halaman belakang
        popupStage.setTitle("Detail Belanja - " + t.getKodeTransaksi());

        // Header Informasi singkat di dalam pop-up
        Label lblHeader = new Label("Nota: " + t.getKodeTransaksi() + " | Kembali: Rp" + t.getKembalian());
        lblHeader.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");

        // Bikin TableView baru instan khusus penampung DetailTransaksi
        TableView<DetailTransaksi> tblDetail = new TableView<>();
        
        TableColumn<DetailTransaksi, String> colNama = new TableColumn<>("Nama Produk");
        colNama.setCellValueFactory(new PropertyValueFactory<>("namaProduk"));
        colNama.setPrefWidth(150);

        TableColumn<DetailTransaksi, Integer> colHarga = new TableColumn<>("Harga");
        colHarga.setCellValueFactory(new PropertyValueFactory<>("harga"));
        colHarga.setPrefWidth(80);

        TableColumn<DetailTransaksi, Integer> colPcs = new TableColumn<>("Qty");
        colPcs.setCellValueFactory(new PropertyValueFactory<>("pcs"));
        colPcs.setPrefWidth(50);

        TableColumn<DetailTransaksi, Integer> colTotal = new TableColumn<>("Total");
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));
        colTotal.setPrefWidth(90);

        tblDetail.getColumns().addAll(colNama, colHarga, colPcs, colTotal);

        // Ambil data items dari database lewat ID Transaksi induk
        try {
            List<DetailTransaksi> listDetail = dao.getDetailByTransaksiId(t.getId());
            tblDetail.setItems(FXCollections.observableArrayList(listDetail));
        } catch (SQLException e) {
            e.printStackTrace();
            lblHeader.setText("Gagal memuat detail dari database!");
        }

        // Susun Layout Pop-up
        VBox rootLayout = new VBox(10);
        rootLayout.setPadding(new Insets(15));
        rootLayout.getChildren().addAll(lblHeader, tblDetail);

        // Tampilkan Jendela Pop-up ke layar
        Scene scene = new Scene(rootLayout, 390, 300);
        popupStage.setScene(scene);
        popupStage.showAndWait();
    }

    // Method Handler FXML bawaan (biarkan/sesuaikan navigasi kamu)
    @FXML private void btnDataBarang(ActionEvent event) {loadScene("src/main/java/View/DashboardAdmin.fxml", event); }
    @FXML private void btnDataJenis(ActionEvent event) { loadScene("src/main/java/View/DataJenisAdmin.fxml", event); }

     @FXML
    private void btnRiwayat(ActionEvent event) {
        loadScene("src/main/java/View/Riwayat.fxml", event);
    }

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

 private void showAlert(Alert.AlertType type, String pesan) {
        Alert alert = new Alert(type);
        alert.setTitle(type == Alert.AlertType.INFORMATION ? "Sukses" : "Peringatan");
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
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