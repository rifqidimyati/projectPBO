package Model;

public class User {
    // Sesuai kolom di tabel users
    private int id_user;
    private String username;
    private String password;
    private String full_name;
    private String role;
    private int is_active;

    // 1. Konstruktor Kosong
    public User() {
    }

    // 2. Konstruktor Login (yang dipakai LoginController)
    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    // 3. Konstruktor Lengkap
    public User(int id_user, String username, String password, String full_name, String role, int is_active) {
        this.id_user = id_user;
        this.username = username;
        this.password = password;
        this.full_name = full_name;
        this.role = role;
        this.is_active = is_active;
    }

    // --- GETTER ---
    public int getId_user() { return id_user; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getFull_name() { return full_name; }
    public String getRole() { return role; }
    public int getIs_active() { return is_active; }

    // --- SETTER ---
    public void setId_user(int id_user) { this.id_user = id_user; }
    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
    public void setFull_name(String full_name) { this.full_name = full_name; }
    public void setRole(String role) { this.role = role; }
    public void setIs_active(int is_active) { this.is_active = is_active; }
}