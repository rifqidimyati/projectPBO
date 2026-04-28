package Model;  // ← huruf besar M, sesuai folder kamu

import Model.User;  // ← import User dari package Model

public class UserSession {
    
    private static User user;

    // Cek apakah user sudah login
    public static boolean isLoggedIn() {
        return user != null;
    }

    // Ambil data user yang sedang login
    public static User getUser() {
        return user;
    }

    // Set user saat login berhasil
    public static void setUser(User userSession) {
        user = userSession;
    }

    // Hapus session saat logout
    public static void logout() {
        user = null;
    }
}