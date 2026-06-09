package rpggame.controller;

import rpggame.dao.ScoreDAO;
import rpggame.dao.ScoreDAOImpl;
import rpggame.model.ScoreRecord;
import rpggame.view.LeaderboardGUI;

import java.awt.event.ActionEvent;
import java.util.List;

/**
 * ================================================================
 *  Class: LeaderboardController  (Controller Layer)
 *
 *  SOLID — Single Responsibility Principle (SRP):
 *  Hanya bertugas menghubungkan LeaderboardGUI (View) dan
 *  ScoreDAO (Data Layer). Tidak ada query SQL atau kode Swing di sini.
 *
 *  SOLID — Dependency Inversion Principle (DIP):
 *  Bergantung pada ScoreDAO (interface), bukan ScoreDAOImpl (konkret).
 *
 *  Pola MVC (Controller):
 *  1. Menerima event dari View (tombol ditekan)
 *  2. Memanggil method DAO yang sesuai
 *  3. Menyuruh View memperbarui tampilan
 *
 *  Cara pakai dari GameController:
 *    LeaderboardController lc = new LeaderboardController();
 *    lc.show();
 * ================================================================
 */
public class LeaderboardController {

    // DIP: bergantung pada interface, bukan implementasi konkret
    private final ScoreDAO        dao;
    private final LeaderboardGUI  view;

    public LeaderboardController() {
        this.dao  = new ScoreDAOImpl();
        this.view = new LeaderboardGUI();
        wireListeners();
        loadData(); // langsung muat data saat dibuat
    }

    // =============================================================
    //  WIRING — inject ActionListener ke View
    // =============================================================

    private void wireListeners() {
        view.setOnDelete (this::handleDelete);
        view.setOnUpdate (this::handleUpdate);
        view.setOnRefresh(this::handleRefresh);
        view.setOnBack   (this::handleBack);
    }

    // =============================================================
    //  TAMPILKAN JENDELA
    // =============================================================

    /** Tampilkan LeaderboardGUI dan muat data terbaru. */
    public void show() {
        loadData();
        view.setVisible(true);
    }

    // =============================================================
    //  EVENT HANDLERS
    // =============================================================

    /**
     * DELETE — Hapus record yang dipilih dari tabel.
     *
     * Alur:
     * 1. Ambil ID baris terpilih dari View
     * 2. Tampilkan konfirmasi
     * 3. Panggil dao.deleteScore(id)
     * 4. Reload tabel
     */
    private void handleDelete(ActionEvent e) {
        int id = view.getSelectedId();
        if (id < 0) {
            view.showError("Pilih baris yang ingin dihapus terlebih dahulu.");
            return;
        }

        // Ambil data baris yang dipilih untuk ditampilkan di konfirmasi
        int  row      = view.getSelectedRow();
        // Ambil username & score dari tabel untuk pesan konfirmasi
        // (melalui dao untuk data akurat)
        List<ScoreRecord> all = dao.getAllScores();
        String username = "?";
        int    score    = 0;
        for (ScoreRecord r : all) {
            if (r.getId() == id) { username = r.getUsername(); score = r.getScore(); break; }
        }

        if (!view.confirmDelete(username, score)) return;

        boolean ok = dao.deleteScore(id);
        if (ok) {
            view.showInfo("Record berhasil dihapus.");
            loadData(); // refresh tabel
        } else {
            view.showError("Gagal menghapus record. Coba lagi.");
        }
    }

    /**
     * UPDATE — Ubah nilai skor record yang dipilih.
     *
     * Alur:
     * 1. Ambil ID baris terpilih
     * 2. Tampilkan JOptionPane input skor baru (melalui View)
     * 3. Panggil dao.updateScore(id, newScore)
     * 4. Reload tabel
     */
    private void handleUpdate(ActionEvent e) {
        int id = view.getSelectedId();
        if (id < 0) {
            view.showError("Pilih baris yang ingin diedit terlebih dahulu.");
            return;
        }

        // Ambil skor saat ini untuk ditampilkan di dialog
        int currentScore = 0;
        for (ScoreRecord r : dao.getAllScores()) {
            if (r.getId() == id) { currentScore = r.getScore(); break; }
        }

        int newScore = view.promptNewScore(currentScore);
        if (newScore < 0) return; // dibatalkan atau input tidak valid

        boolean ok = dao.updateScore(id, newScore);
        if (ok) {
            view.showInfo("Skor berhasil diperbarui menjadi " + newScore + ".");
            loadData();
        } else {
            view.showError("Gagal memperbarui skor. Coba lagi.");
        }
    }

    /**
     * REFRESH — Muat ulang data dari database.
     */
    private void handleRefresh(ActionEvent e) {
        loadData();
    }

    /**
     * BACK — Tutup jendela leaderboard.
     */
    private void handleBack(ActionEvent e) {
        view.dispose();
    }

    // =============================================================
    //  LOAD DATA — READ dari DAO → isi JTable
    // =============================================================

    /**
     * Mengambil semua record dari DAO dan mengonversinya ke format
     * Object[][] yang dibutuhkan oleh LeaderboardGUI.setTableData().
     *
     * Format tiap baris: {nomor_urut, id, username, score, playTime}
     * Kolom "id" (index 1) tersembunyi di tampilan tapi dipakai
     * Controller saat delete/update untuk identifikasi record.
     */
    private void loadData() {
        List<ScoreRecord> records = dao.getAllScores();
        Object[][] data = new Object[records.size()][5];

        for (int i = 0; i < records.size(); i++) {
            ScoreRecord r = records.get(i);
            data[i][0] = i + 1;                      // Nomor urut (rank)
            data[i][1] = r.getId();                   // ID (tersembunyi)
            data[i][2] = r.getUsername();             // Username
            data[i][3] = r.getScore();                // Skor
            data[i][4] = r.getDurationFormatted();    // Durasi bermain
        }

        view.setTableData(data);
    }
}
