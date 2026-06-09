package rpggame.dao;

import rpggame.model.ScoreRecord;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ================================================================
 *  Class: ScoreDAOImpl  (DAO Layer)
 *  Implementasi konkret ScoreDAO untuk MySQL.
 *
 *  Perubahan v2:
 *  - Kolom play_time (DATETIME) → duration_seconds (INT)
 *    Menyimpan durasi sesi dalam detik, bukan timestamp absolut
 *  - Tidak ada masalah timezone karena kolom bukan datetime
 *  - initTable() membuat ulang skema tabel yang benar
 * ================================================================
 */
public class ScoreDAOImpl implements ScoreDAO {

    private final Connection conn;

    public ScoreDAOImpl() {
        this.conn = DatabaseConnection.getInstance().getConnection();
        initTable();
    }

    /**
     * Buat tabel score_history jika belum ada.
     * Skema baru: duration_seconds INT (bukan play_time DATETIME)
     *
     * Jika tabel lama (dengan play_time) masih ada, ALTER TABLE
     * dijalankan untuk menambah kolom baru — tabel tidak dihapus
     * agar data lama tidak hilang.
     */
    private void initTable() {
        // Buat tabel baru jika belum ada sama sekali
        String create = """
            CREATE TABLE IF NOT EXISTS score_history (
                id               INT         AUTO_INCREMENT PRIMARY KEY,
                username         VARCHAR(50) NOT NULL,
                score            INT         NOT NULL DEFAULT 0,
                duration_seconds INT         NOT NULL DEFAULT 0,
                FOREIGN KEY (username) REFERENCES accounts(username)
                    ON DELETE CASCADE ON UPDATE CASCADE
            )
            """;
        try (Statement s = conn.createStatement()) {
            s.execute(create);

            // Migrasi: tambah kolom baru jika tabel lama pakai play_time
            // (aman dijalankan berulang karena pakai IF NOT EXISTS logic via try-catch)
            try {
                s.execute("ALTER TABLE score_history ADD COLUMN duration_seconds INT NOT NULL DEFAULT 0");
                System.out.println("[DB] Kolom duration_seconds ditambahkan (migrasi).");
            } catch (SQLException ignored) {
                // Kolom sudah ada — tidak masalah
            }

            System.out.println("[DB] Tabel score_history siap.");
        } catch (SQLException e) {
            System.err.println("[ScoreDAO] initTable error: " + e.getMessage());
        }
    }

    // ── CREATE ────────────────────────────────────────────────────

    @Override
    public boolean addScore(ScoreRecord record) {
        String sql = "INSERT INTO score_history (username, score, duration_seconds) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, record.getUsername());
            ps.setInt   (2, record.getScore());
            ps.setLong  (3, record.getDurationSeconds());
            int rows = ps.executeUpdate();
            System.out.println("[ScoreDAO] addScore: " + record.getUsername()
                + " score=" + record.getScore()
                + " durasi=" + record.getDurationFormatted()
                + " rows=" + rows);
            return rows > 0;
        } catch (SQLException e) {
            System.err.println("[ScoreDAO] addScore error: " + e.getMessage());
            return false;
        }
    }

    // ── READ ──────────────────────────────────────────────────────

    @Override
    public List<ScoreRecord> getAllScores() {
        List<ScoreRecord> list = new ArrayList<>();
        // Urutkan: skor tertinggi dulu, jika sama durasi terpendek lebih atas
        String sql = "SELECT id, username, score, duration_seconds "
                   + "FROM score_history ORDER BY score DESC, duration_seconds ASC";
        try (Statement s = conn.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("[ScoreDAO] getAllScores error: " + e.getMessage());
        }
        return list;
    }

    @Override
    public List<ScoreRecord> getScoresByUsername(String username) {
        List<ScoreRecord> list = new ArrayList<>();
        String sql = "SELECT id, username, score, duration_seconds "
                   + "FROM score_history WHERE username = ? ORDER BY score DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("[ScoreDAO] getScoresByUsername error: " + e.getMessage());
        }
        return list;
    }

    // ── UPDATE ────────────────────────────────────────────────────

    @Override
    public boolean updateScore(int id, int newScore) {
        String sql = "UPDATE score_history SET score = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, newScore);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[ScoreDAO] updateScore error: " + e.getMessage());
            return false;
        }
    }

    // ── DELETE ────────────────────────────────────────────────────

    @Override
    public boolean deleteScore(int id) {
        String sql = "DELETE FROM score_history WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[ScoreDAO] deleteScore error: " + e.getMessage());
            return false;
        }
    }

    // ── Helper ────────────────────────────────────────────────────

    private ScoreRecord mapRow(ResultSet rs) throws SQLException {
        return new ScoreRecord(
            rs.getInt   ("id"),
            rs.getString("username"),
            rs.getInt   ("score"),
            rs.getLong  ("duration_seconds")
        );
    }
}
