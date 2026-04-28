/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 *
 * @author Hanif Aidil Rachman
 */
public class BaseDao {
        // --- Konfigurasi Database ---
    private static final String DB_NAME = "apptransaksi"; // Ganti jika nama DB berbeda
    private static final String DB_HOST = "localhost";
    private static final String DB_USER = "root";
    private static final String DB_PASS = ""; // Isi password jika ada

    /**
     * Mendapatkan objek Connection ke database.
     */
    public static Connection getCon() {
        Connection con = null;
        try {
            String url = "jdbc:mysql://" + DB_HOST + ":3306/" + DB_NAME;
            con = DriverManager.getConnection(url, DB_USER, DB_PASS);
            
        } catch (SQLException e) {
            System.err.println("Gagal terhubung ke database!");
            e.printStackTrace();
        }
        return con;
    }

    /**
     * Menutup objek Connection.
     */
    public static void closeCon(Connection con) {
        if (con != null) {
            try {
                con.close();
            } catch (SQLException e) {
                System.err.println("Gagal menutup koneksi!");
                e.printStackTrace();
            }
        }
    }
}

