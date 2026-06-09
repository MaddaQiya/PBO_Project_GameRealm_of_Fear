package rpggame.dao;

import rpggame.model.Account;

/**
 * ================================================================
 *  Interface: AccountDAO
 *  Implementasi: ABSTRACTION (Interface)
 *
 *  SOLID — Interface Segregation Principle (ISP):
 *  Interface ini hanya mendefinisikan operasi yang benar-benar
 *  dibutuhkan untuk akun: simpan, ambil, dan update skor.
 *  Tidak ada method yang tidak relevan dipaksakan ke implementor.
 *
 *  SOLID — Dependency Inversion Principle (DIP):
 *  GameController bergantung pada INTERFACE ini (abstraksi),
 *  bukan pada AccountDAOImpl (konkret). Ini memungkinkan:
 *  - Mengganti implementasi (SQLite → MySQL) tanpa ubah Controller
 *  - Mudah membuat mock untuk unit testing
 *
 *  ABSTRACTION: Interface mendefinisikan KONTRAK (apa yang bisa
 *  dilakukan) tanpa menentukan CARA melakukannya. Detail SQL
 *  sepenuhnya tersembunyi di balik interface ini.
 * ================================================================
 */
public interface AccountDAO {

    /**
     * Menyimpan akun baru ke database.
     * Jika username sudah ada, operasi diabaikan (INSERT OR IGNORE).
     *
     * @param acc Objek Account yang akan disimpan
     * @return true jika berhasil disimpan, false jika gagal
     */
    boolean saveAccount(Account acc);

    /**
     * Mengambil data akun berdasarkan username dari database.
     * Digunakan saat proses login untuk verifikasi.
     *
     * @param username Username yang dicari
     * @return Objek Account jika ditemukan, null jika tidak ada
     */
    Account getAccount(String username);

    /**
     * Memperbarui high score akun di database.
     * Dipanggil oleh Controller saat sesi permainan selesai.
     *
     * @param username  Username akun yang akan diupdate
     * @param newScore  Nilai skor baru
     * @return true jika berhasil diupdate
     */
    boolean updateHighScore(String username, int newScore);
}
