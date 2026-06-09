package rpggame.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * ================================================================
 *  Class: DatabaseConnection  (MySQL version)
 *  Pola Desain: SINGLETON
 *
 *  SOLID — Single Responsibility Principle (SRP):
 *  Class ini HANYA bertanggung jawab mengatur satu koneksi
 *  ke database MySQL. Tidak ada logika bisnis di sini.
 *
 *  SOLID — Dependency Inversion Principle (DIP):
 *  Layer lain (DAO, Controller) bergantung pada class ini
 *  melalui getConnection(), bukan membuat koneksi sendiri.
 *
 *  Catatan MySQL:
 *  - Driver: mysql-connector-java (taruh di folder lib/)
 *  - Buat database "rpggame" dan jalankan schema.sql di phpMyAdmin dulu
 *  - Sesuaikan DB_USER dan DB_PASS dengan konfigurasi lokal kamu
 * ================================================================
 */
public class DatabaseConnection {

    // ── Konfigurasi koneksi MySQL ─────────────────────────────────
    // Ganti DB_USER dan DB_PASS sesuai setting XAMPP/phpMyAdmin kamu
    private static final String DB_URL  = "jdbc:mysql://localhost:3306/rpggame"
                                        + "?useSSL=false&serverTimezone=UTC"
                                        + "&allowPublicKeyRetrieval=true";
    private static final String DB_USER = "root";   // username MySQL kamu
    private static final String DB_PASS = "";        // password MySQL kamu (kosong = default XAMPP)

    // SINGLETON: satu instance untuk seluruh aplikasi
    private static DatabaseConnection instance;
    private Connection connection;

    /** Constructor private — kunci pola Singleton. */
    private DatabaseConnection() {
        try {
            // Muat driver MySQL JDBC
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Buka koneksi ke MySQL
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
            System.out.println("[DB] Koneksi MySQL berhasil ke database 'rpggame'");

        } catch (ClassNotFoundException e) {
            System.err.println("[DB] ERROR: mysql-connector-java.jar tidak ditemukan di lib/");
            System.err.println("     Download di: https://dev.mysql.com/downloads/connector/j/");
            throw new RuntimeException("MySQL JDBC driver tidak tersedia.", e);
        } catch (SQLException e) {
            System.err.println("[DB] ERROR koneksi MySQL: " + e.getMessage());
            System.err.println("     Pastikan XAMPP/MySQL sudah berjalan dan database 'rpggame' sudah dibuat.");
            throw new RuntimeException("Gagal membuka koneksi database.", e);
        }
    }

    /** Mengembalikan satu-satunya instance (thread-safe). */
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    /** Mengembalikan objek Connection aktif untuk dipakai DAO. */
    public Connection getConnection() {
        return connection;
    }

    /** Menutup koneksi dengan aman saat aplikasi ditutup. */
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[DB] Koneksi MySQL ditutup.");
            }
        } catch (SQLException e) {
            System.err.println("[DB] Gagal menutup koneksi: " + e.getMessage());
        }
    }
}
