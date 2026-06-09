package rpggame.dao;

import rpggame.model.ScoreRecord;
import java.util.List;

/**
 * ================================================================
 *  Interface: ScoreDAO  (DAO Layer)
 *  Implementasi: ABSTRACTION (Interface)
 *
 *  SOLID — Interface Segregation Principle (ISP):
 *  Interface ini hanya mendefinisikan operasi yang relevan
 *  untuk tabel score_history: CRUD lengkap.
 *
 *  SOLID — Dependency Inversion Principle (DIP):
 *  LeaderboardController bergantung pada interface ini,
 *  bukan pada ScoreDAOImpl secara langsung. Implementasi
 *  bisa diganti (misal mock untuk testing) tanpa ubah Controller.
 *
 *  ABSTRACTION: Mendefinisikan KONTRAK operasi data skor.
 *  Detail query SQL sepenuhnya tersembunyi di ScoreDAOImpl.
 * ================================================================
 */
public interface ScoreDAO {

    /**
     * CREATE — Menyimpan record skor baru ke database.
     * Dipanggil otomatis oleh GameController saat sesi berakhir
     * (menang atau kalah).
     *
     * @param record Objek ScoreRecord yang akan disimpan
     * @return true jika berhasil disimpan
     */
    boolean addScore(ScoreRecord record);

    /**
     * READ — Mengambil semua record skor, diurutkan dari skor tertinggi.
     * Digunakan oleh LeaderboardController untuk mengisi JTable.
     *
     * @return List berisi semua ScoreRecord, atau list kosong jika tidak ada
     */
    List<ScoreRecord> getAllScores();

    /**
     * READ (filtered) — Mengambil skor milik satu username saja.
     * Berguna untuk menampilkan histori skor pemain yang sedang login.
     *
     * @param username Username yang dicari
     * @return List ScoreRecord milik username tersebut
     */
    List<ScoreRecord> getScoresByUsername(String username);

    /**
     * UPDATE — Memperbarui nilai skor pada record tertentu.
     * Dipanggil dari LeaderboardController saat tombol "Update" ditekan.
     *
     * @param id       ID record yang akan diupdate
     * @param newScore Nilai skor baru
     * @return true jika berhasil diupdate
     */
    boolean updateScore(int id, int newScore);

    /**
     * DELETE — Menghapus satu record berdasarkan ID.
     * Dipanggil dari LeaderboardController saat tombol "Delete" ditekan.
     *
     * @param id ID record yang akan dihapus
     * @return true jika berhasil dihapus
     */
    boolean deleteScore(int id);
}
