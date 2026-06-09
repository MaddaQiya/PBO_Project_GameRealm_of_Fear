package rpggame.controller;

import rpggame.dao.AccountDAO;
import rpggame.dao.AccountDAOImpl;
import rpggame.dao.DatabaseConnection;
import rpggame.dao.ScoreDAO;
import rpggame.dao.ScoreDAOImpl;
import rpggame.model.*;
import rpggame.model.Character;
import rpggame.view.GameGUI;
import rpggame.util.SoundPlayer;
import rpggame.util.CutsceneManager;
import java.util.List;

import javax.swing.*;
import java.awt.event.ActionEvent;

/**
 * ================================================================
 *  Class: GameController  (Controller Layer)
 *  SOLID SRP : menengahi View ↔ Model ↔ DAO
 *  SOLID DIP : bergantung pada interface DAO, bukan impl konkret
 *
 *  Alur permainan v4:
 *  Login → Opening Cutscene → Battle Loop
 *    └── Musuh mati (bukan bos) → Dialog Relic → musuh berikutnya
 *    └── Bos mati → Item "The Primordial Blood" → cek ending → Ending Panel
 *    └── Player mati → Game Over → kembali login
 * ================================================================
 */
public class GameController {

    private final GameGUI    view;
    private final AccountDAO dao;
    private final ScoreDAO   scoreDao;

    // ── State model ───────────────────────────────────────────────
    private Account currentAccount;
    private Player  player;
    private Enemy   enemy;
    private Item    healPotion;   // Ramuan Merah: HP+30, MP+15

    // ── State permainan ───────────────────────────────────────────
    private int     potionCount   = 3;
    private int     score         = 0;
    private int     enemyCount    = 0;  // jumlah musuh yang sudah dikalahkan
    private boolean playerTurn    = true;
    private int     enemyMaxHp;
    private long    sessionStartMs;

    /**
     * ENEMY_ROSTER — {namaDisplay, spriteKey, tipe, hp}
     * HP disesuaikan dengan rebalancing v4.
     * Index 4 (Abyssal Galmation) adalah bos terakhir.
     */
    private static final String[][] ENEMY_ROSTER = {
        {"Undead",            "undead",           "Undead",  "35"},
        {"Corrupted Knight",  "cknight",          "Knight",  "70"},
        {"Gaping Dragon",     "gapingdragon",     "Dragon", "100"},
        {"Seraphin",          "seraphin",         "Angel",   "75"},
        {"Abyssal Galmation", "abysalgalmation",  "Boss",   "150"},
    };

    // Index bos terakhir di ENEMY_ROSTER (Abyssal Galmation)
    private static final int BOSS_INDEX = 4;
    private boolean inBossFight = false; // flag untuk ganti BGM dan background

    // SFX per musuh (index sesuai ENEMY_ROSTER)
    private static final String[] APPEAR_SFX = {
        "undead_appeared.wav",
        "cknight_appear.wav",
        "gapingdragon_appear.wav",
        "seraphin_appear.wav",
        "abyssalgalmation_appeared.wav",
    };
    private static final String[] ATTACK_SFX = {
        "undead_attack.wav",
        "cknight_attack.wav",
        "gapingdragon_attack.wav",
        "seraphine_attack.wav",
        "abyssalgalmation_attack.wav",
    };
    private static final String[] DEATH_SFX = {
        "undead_death.wav",
        "cknight_death.wav",
        "gapingdragon_death.wav",
        "seraphin_death.wav",
        "abyssalgalmation_death.wav",
    };

    // ─────────────────────────────────────────────────────────────
    public GameController(GameGUI view) {
        this.view     = view;
        this.dao      = new AccountDAOImpl();
        this.scoreDao = new ScoreDAOImpl();
        wireListeners();
        view.showLoginPanel();
    }

    // ── Wiring listener ───────────────────────────────────────────

    private void wireListeners() {
        view.setOnLogin      (this::handleLogin);
        view.setOnRegister   (this::handleRegister);
        view.setOnAttack     (this::handleAttack);
        view.setOnSpecial    (this::handleSpecial);
        view.setOnHeal       (this::handleHeal);
        view.setOnLeaderboard(this::handleLeaderboard);
        view.setOnOpeningNext(this::handleOpeningNext); // tombol "Lanjut" di opening
    }

    // ── Login & Register ──────────────────────────────────────────

    private void handleLogin(ActionEvent e) {
        if ("EXIT".equals(e.getActionCommand())) { handleExit(); return; }
        String u = view.getLoginUsername(), p = view.getLoginPassword();
        if (u.isEmpty() || p.isEmpty()) {
            view.setLoginStatus("Username dan password wajib diisi!", true); return;
        }
        Account acc = dao.getAccount(u);
        if (acc == null) {
            view.setLoginStatus("Akun tidak ditemukan. Silakan daftar.", true); return;
        }
        if (!acc.verifyLogin(u, p)) {
            view.setLoginStatus("Password salah!", true); return;
        }
        currentAccount = acc;
        view.setLoginStatus("Berhasil masuk...", false);

        // Setelah login berhasil → tampilkan Opening Cutscene (bukan langsung battle)
        Timer t = new Timer(600, ev -> view.showOpeningPanel());
        t.setRepeats(false); t.start();
    }

    private void handleRegister(ActionEvent e) {
        String[] input = view.showRegisterDialog();
        if (input == null) return;
        String u = input[0], p = input[1];
        if (u.isEmpty() || p.isEmpty()) {
            view.setLoginStatus("Username/password tidak boleh kosong!", true); return;
        }
        if (dao.getAccount(u) != null) {
            view.setLoginStatus("Username sudah dipakai!", true); return;
        }
        boolean ok = dao.saveAccount(new Account(u, p));
        view.setLoginStatus(ok ? "Akun [" + u + "] berhasil didaftarkan!"
                               : "Gagal mendaftar. Coba lagi.", !ok);
    }

    /**
     * Dipanggil saat tombol "Lanjut ▶" di Opening Panel ditekan.
     * Mulai sesi permainan sesungguhnya.
     */
    private void handleOpeningNext(ActionEvent e) {
        startNewGame();
    }

    // ── Inisialisasi Game ─────────────────────────────────────────

    private void startNewGame() {
        score          = 0;
        enemyCount     = 0;
        potionCount    = 3;
        playerTurn     = true;
        inBossFight    = false;
        sessionStartMs = System.currentTimeMillis();

        // Potion sekarang memulihkan HP+30 DAN MP+15 (Item constructor baru)
        player     = new Player(currentAccount.getUsername(), 50);
        healPotion = new Item("Ramuan Merah", 30, 15);
        spawnEnemy(0);

        view.resetArenaBg();    // Bug fix: reset background dari boss fight sebelumnya
        view.showBattlePanel();
        view.clearLog();
        view.setBattleButtonsEnabled(true);
        view.setScore(score);
        view.setPotionCount(potionCount);
        refreshUI();

        view.appendLog("════════════════════════════════════════");
        view.appendLog("  REALM OF FEAR  —  Petualangan Dimulai");
        view.appendLog("════════════════════════════════════════");
        view.appendLog("Selamat datang, " + player.getName() + "...");
        view.appendLog(enemy.getName() + " menghadangmu!");
        view.appendLog("────────────────────────────────────────");
        view.appendLog("> Giliranmu.");
    }

    private void spawnEnemy(int index) {
        int i      = index % ENEMY_ROSTER.length;
        String[] d = ENEMY_ROSTER[i];
        enemyMaxHp = Integer.parseInt(d[3]);
        enemy      = new Enemy(d[0], enemyMaxHp, d[2]);
        view.setEnemySpriteKey(d[1]);

        // ── Boss Abyssal Galmation: ganti background dan BGM ──────
        if (i == BOSS_INDEX) {
            inBossFight = true;
            view.setArenaBg("abyssalgalmation_background.png");
            SoundPlayer.stopBGM();
            SoundPlayer.playBGM("assets/abyssalgalmation_theme.wav");
        }

        String sfx = APPEAR_SFX[i];
        if (!sfx.isEmpty()) {
            Timer t = new Timer(300, ev -> view.playSFX(sfx));
            t.setRepeats(false); t.start();
        }
    }

    // ── Aksi Battle ───────────────────────────────────────────────

    private void handleAttack(ActionEvent e) {
        if (!playerTurn) return;
        view.showPlayerAction("p_attack");
        view.playSFX("p_attack.wav");
        String log = player.attack(enemy);           // POLYMORPHISM override
        Timer hit = new Timer(200, ev -> view.showHitEffect("p_attack_hit", true));
        hit.setRepeats(false); hit.start();
        view.appendLog(log);
        score += 10;
        afterPlayerAction();
    }

    private void handleSpecial(ActionEvent e) {
        if (!playerTurn) return;
        view.showPlayerAction("p_specialattack");
        view.playSFX("p_specialattack.wav");
        String log = player.attack(enemy, true);     // POLYMORPHISM overload
        Timer hit = new Timer(200, ev -> view.showHitEffect("p_specialattack_hit", true));
        hit.setRepeats(false); hit.start();
        view.appendLog(log);
        score += 25;
        afterPlayerAction();
    }

    private void handleHeal(ActionEvent e) {
        if (!playerTurn) return;
        if (potionCount <= 0) { view.appendLog("[!!] Ramuan sudah habis!"); return; }
        potionCount--;
        view.showPlayerAction("p_potion");
        view.playSFX("p_potion.wav");
        // useItem sekarang memulihkan HP+MP sekaligus
        String log = healPotion.useItem(player);
        view.appendLog(log);
        view.setPotionCount(potionCount);
        afterPlayerAction();
    }

    // ── Alur Pertarungan ──────────────────────────────────────────

    private void afterPlayerAction() {
        view.setScore(score);
        refreshUI();

        if (enemy.isDead()) {
            int i = enemyCount % ENEMY_ROSTER.length;
            String deathSfx = DEATH_SFX[i];
            if (!deathSfx.isEmpty()) view.playSFX(deathSfx);
            view.fadeOutEnemy(() -> handleEnemyDefeated());
            return;
        }

        playerTurn = false;
        view.setBattleButtonsEnabled(false);
        view.appendLog("── Giliran " + enemy.getName() + " ──");

        Timer enemyTurn = new Timer(1100, ev -> {
            int    i   = enemyCount % ENEMY_ROSTER.length;
            String key = ENEMY_ROSTER[i][1];

            view.showEnemyAttack(key + "_attack");
            String atkSfx = ATTACK_SFX[i];
            if (!atkSfx.isEmpty()) view.playSFX(atkSfx);

            String log = enemy.attack(player);       // POLYMORPHISM override Enemy
            view.appendLog(log);

            Timer hit = new Timer(200, ev2 -> view.showHitEffect(key + "_attack_hit", false));
            hit.setRepeats(false); hit.start();

            Timer uiTimer = new Timer(900, upd -> {
                // ── MODE IMMORTAL: khusus username "admin" ────────
                // HP dan MP di-restore ke penuh setelah setiap serangan musuh,
                // sehingga admin tidak bisa mati. Hanya untuk keperluan uji coba.
                if ("admin".equalsIgnoreCase(player.getName())) {
                    player.setHealth(player.getMaxHp());
                    player.setMana(player.getMaxMana());
                    view.appendLog("[DEV] ★ Immortal Mode aktif — HP & MP dipulihkan penuh.");
                }
                // ─────────────────────────────────────────────────
                refreshUI();
                if (player.isDead()) {
                    view.playSFX("p_death.wav");
                    view.showPlayerDeath(() -> handlePlayerDefeated());
                } else {
                    playerTurn = true;
                    view.setBattleButtonsEnabled(true);
                    view.appendLog("> Giliranmu.");
                }
            });
            uiTimer.setRepeats(false); uiTimer.start();
        });
        enemyTurn.setRepeats(false); enemyTurn.start();
    }

    /**
     * Dipanggil setelah animasi fade-out musuh selesai.
     *
     * Alur:
     * - Jika bos terakhir (index BOSS_INDEX) → trigger ending sequence
     * - Jika musuh biasa → tampilkan dialog relic → spawn musuh berikutnya
     */
    private void handleEnemyDefeated() {
        int bonus = enemyMaxHp * 2;
        score += bonus;
        enemyCount++;
        view.setScore(score);
        view.appendLog("────────────────────────────────────────");
        view.appendLog("[MENANG] " + enemy.getName() + " dikalahkan! +" + bonus + " skor.");
        view.appendLog("Total musuh dikalahkan: " + enemyCount);
        view.setBattleButtonsEnabled(false);
        dao.updateHighScore(currentAccount.getUsername(), score);

        // ── Bos terakhir dikalahkan → sequence ending ─────────────
        if (enemyCount >= ENEMY_ROSTER.length) {
            Timer t = new Timer(600, ev -> triggerEndingSequence());
            t.setRepeats(false); t.start();
            return;
        }

        // ── Musuh biasa → dialog relic ────────────────────────────
        Timer t = new Timer(500, ev -> showRelicDialogAndContinue());
        t.setRepeats(false); t.start();
    }

    /**
     * Tampilkan dialog pemilihan relic, terapkan buff ke Player,
     * lalu spawn musuh berikutnya.
     */
    private void showRelicDialogAndContinue() {
        // Tampilkan dialog pilihan relic via View
        String choice = view.showRelicDialog(
            enemy.getName(),
            player.getKhornCount(),
            player.getBeelzebubCount(),
            player.getLuciferCount()
        );

        // Terapkan relic yang dipilih ke Player
        if (!"skip".equals(choice)) {
            String buffLog = player.addRelic(choice);
            if (buffLog != null) {
                view.appendLog(buffLog);
            } else {
                view.appendLog("[RELIC] Stack sudah penuh untuk relic ini!");
            }
        } else {
            view.appendLog("[RELIC] Kamu memilih untuk tidak mengambil relic.");
        }

        // Perbarui UI (MaxHP/MaxMP mungkin sudah berubah karena relic)
        refreshUI();

        // Pulihkan sedikit resource antar ronde
        player.setHealth(player.getHealth() + 15);
        player.restoreMana(10);
        potionCount++;
        view.setPotionCount(potionCount);

        // Spawn musuh berikutnya
        spawnEnemy(enemyCount);
        view.appendLog("════════════════════════════════════════");
        view.appendLog("  Musuh baru: " + enemy.getName());
        view.appendLog("  HP+15 | MP+10 | +1 Ramuan");
        view.appendLog("════════════════════════════════════════");
        refreshUI();
        playerTurn = true;
        view.setBattleButtonsEnabled(true);
        view.appendLog("> Giliranmu.");
    }

    // ── Sistem Ending ─────────────────────────────────────────────

    /**
     * Sequence setelah bos terakhir dikalahkan.
     * Alur:
     * 1. Tampilkan dialog The Primordial Blood (gambar + teks)
     * 2. Tentukan ending berdasarkan relic stack
     * 3. Tampilkan flash relic (1.5 detik)
     * 4. Mulai cutscene ending via CutsceneManager
     */
    private void triggerEndingSequence() {
        // Simpan skor sebelum ke ending
        saveScoreHistory();

        // 1. Dialog The Primordial Blood
        view.showPrimordialBloodDialog();

        // 2. Tentukan ID ending dan relic yang aktif
        int endingId;

        if (player.getKhornCount() == 4) {
            endingId = CutsceneManager.ENDING_KHORN;
            view.appendLog("[ ENDING: WRATH OF KHORN ]");

        } else if (player.getBeelzebubCount() == 4) {
            endingId = CutsceneManager.ENDING_BEELZEBUB;
            view.appendLog("[ ENDING: GLUTTONY OF BEELZEBUB ]");

        } else if (player.getLuciferCount() == 4) {
            endingId = CutsceneManager.ENDING_LUCIFER;
            view.appendLog("[ ENDING: PRIDE OF LUCIFER ]");

        } else {
            endingId = CutsceneManager.ENDING_SLOTH;
            view.appendLog("[ ENDING: GOD OF SLOTH ]");
        }

        // 3. Ambil sequence dari CutsceneManager
        List<CutsceneManager.Frame> sequence = CutsceneManager.getEnding(endingId);

        // Langsung mulai cutscene — gambar relic muncul di Seq 0 masing-masing ending
        view.startCutscene(sequence, () -> view.showLoginPanel());
    }

    // ── Game Over ─────────────────────────────────────────────────

    private void handlePlayerDefeated() {
        view.appendLog("────────────────────────────────────────");
        view.appendLog("[GAME OVER] " + player.getName() + " telah gugur...");
        view.appendLog("Skor akhir: " + score);
        view.setBattleButtonsEnabled(false);
        dao.updateHighScore(currentAccount.getUsername(), score);
        Timer t = new Timer(800, ev -> endSession(false));
        t.setRepeats(false); t.start();
    }

    private void endSession(boolean isWin) {
        // Simpan histori skor SATU KALI di sini
        saveScoreHistory();

        String title = isWin ? "Sesi Selesai" : "GAME OVER";
        String msg   = (isWin ? "Petualangan selesai.\n" : "Kamu telah gugur.\n")
                     + "Musuh dikalahkan: " + enemyCount
                     + "\nSkor: " + score + "\n\nMain lagi?";
        boolean again = view.showConfirm(title, msg);
        if (again) view.showOpeningPanel(); // mulai lagi dari opening
        else       view.showLoginPanel();
    }

    // ── Leaderboard ───────────────────────────────────────────────

    private void handleLeaderboard(ActionEvent e) {
        LeaderboardController lc = new LeaderboardController();
        lc.show();
    }

    // ── Utilities ─────────────────────────────────────────────────

    private void saveScoreHistory() {
        long dur = (System.currentTimeMillis() - sessionStartMs) / 1000;
        scoreDao.addScore(new rpggame.model.ScoreRecord(
            currentAccount.getUsername(), score, dur));
        System.out.println("[Game] Skor tersimpan: " + score + " durasi=" + dur + "s");
    }

    private void handleExit() {
        DatabaseConnection.getInstance().closeConnection();
        SoundPlayer.stopBGM();
        System.exit(0);
    }

    private void refreshUI() {
        view.updatePlayerStatus(
            player.getName(),
            player.getHealth(), player.getMaxHp(),   // MaxHp dinamis (Beelzebub)
            player.getMana(),   player.getMaxMana()   // MaxMp dinamis (Lucifer)
        );
        view.updateEnemyStatus(enemy.getName(), enemy.getEnemyType(),
            enemy.getHealth(), enemyMaxHp);
    }
}
