package rpggame.dao;

import rpggame.model.Account;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * ================================================================
 *  Class: AccountDAOImpl  (MySQL version)
 *  Implementasi SQL PreparedStatement untuk tabel accounts.
 *  Versi ini memiliki debug output yang lebih detail.
 * ================================================================
 */
public class AccountDAOImpl implements AccountDAO {

    private final Connection conn;

    public AccountDAOImpl() {
        this.conn = DatabaseConnection.getInstance().getConnection();
    }

    @Override
    public boolean saveAccount(Account acc) {
        // Pastikan koneksi masih aktif sebelum query
        try {
            if (conn == null || conn.isClosed()) {
                System.err.println("[DAO] saveAccount: koneksi database NULL atau sudah tertutup!");
                return false;
            }
        } catch (SQLException ex) {
            System.err.println("[DAO] saveAccount: gagal cek koneksi: " + ex.getMessage());
            return false;
        }

        String sql = "INSERT IGNORE INTO accounts (username, password, high_score) VALUES (?, ?, ?)";
        System.out.println("[DAO] saveAccount: mencoba simpan username='" + acc.getUsername() + "'");

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, acc.getUsername());
            ps.setString(2, acc.getPassword());
            ps.setInt   (3, acc.getHighScore());

            int affected = ps.executeUpdate();
            System.out.println("[DAO] saveAccount: rows affected = " + affected);

            if (affected == 0) {
                System.out.println("[DAO] saveAccount: username mungkin sudah ada (INSERT IGNORE diabaikan)");
            }
            return affected > 0;

        } catch (SQLException e) {
            // Cetak detail error SQL lengkap
            System.err.println("[DAO] saveAccount ERROR!");
            System.err.println("      SQL State : " + e.getSQLState());
            System.err.println("      Error Code: " + e.getErrorCode());
            System.err.println("      Message   : " + e.getMessage());
            return false;
        }
    }

    @Override
    public Account getAccount(String username) {
        String sql = "SELECT username, password, high_score FROM accounts WHERE username = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Account(
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getInt   ("high_score")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("[DAO] getAccount ERROR: " + e.getMessage());
        }
        return null;
    }

    @Override
    public boolean updateHighScore(String username, int newScore) {
        String sql = "UPDATE accounts SET high_score = ? WHERE username = ? AND high_score < ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt   (1, newScore);
            ps.setString(2, username);
            ps.setInt   (3, newScore);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[DAO] updateHighScore ERROR: " + e.getMessage());
            return false;
        }
    }
}
