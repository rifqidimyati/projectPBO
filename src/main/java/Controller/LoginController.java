package Controller;

import Dao.UserDao;
import Model.User;
import Model.UserSession;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;

public class LoginController {

    @FXML private TextField txtUsername;
    @FXML private TextField txtPassword;
    @FXML private Button btnLogin;
    @FXML private Button btnBersihkan;
    @FXML private Label lblError;

    private final UserDao userDAO = new UserDao();

    @FXML
    private void btnLogin(ActionEvent event) {
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText().trim();

        // 1. Cek field kosong
        if (username.isEmpty() || password.isEmpty()) {
            tampilError("Username dan password tidak boleh kosong!");
            return;
        }

        try {
            // 2. Cek login ke database
            User user = userDAO.loginUser(username, password);

            if (user != null) {
                // 3. Simpan ke session
                UserSession.setUser(user);

                // 4. Navigasi berdasarkan role
                String role = user.getRole();

                if ("ADMIN".equalsIgnoreCase(role)) {
                    loadScene("src/main/java/View/DashboardAdmin.fxml", event);
                } else if ("KASIR".equalsIgnoreCase(role)) {
                    loadScene("src/main/java/View/DashboardKasir.fxml", event);
                } else {
                    tampilError("Role tidak dikenali!");
                }

            } else {
                tampilError("Username atau password salah!");
                txtPassword.clear();
            }

        } catch (SQLException e) {
            tampilError("Koneksi database gagal!");
            e.printStackTrace();
        }
    }

    @FXML
    private void btnBersihkan(ActionEvent event) {
        txtUsername.clear();
        txtPassword.clear();
        lblError.setVisible(false);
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
            tampilError("Gagal membuka halaman!");
            e.printStackTrace();
        }
    }

    private void tampilError(String pesan) {
        lblError.setText(pesan);
        lblError.setVisible(true);
    }
}