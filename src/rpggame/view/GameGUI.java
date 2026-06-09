package rpggame.view;

import rpggame.util.SoundPlayer;
import rpggame.util.CutsceneManager;
import java.util.List;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;

/**
 * ================================================================
 *  Class: GameGUI  (View Layer)
 *  SOLID SRP: hanya mengurus tampilan & event — nol logika bisnis
 *
 *  ── Sistem Layer Arena ──────────────────────────────────────────
 *  Arena menggunakan JLayeredPane dengan 3 layer:
 *    Layer 0  (DEFAULT)   : background PNG
 *    Layer 10 (PALETTE)   : sprite player & enemy
 *    Layer 20 (MODAL)     : hit-effect overlay (muncul 500ms lalu hilang)
 *
 *  ── Sistem Sprite ───────────────────────────────────────────────
 *  Player idle    : player.png
 *  Player actions : p_attack.png / p_special_attack.png / p_potion.png
 *  Player death   : p_death.png  → fade-out
 *  Hit on enemy   : p_attack_hit.png / p_specialattack_hit.png  (overlay 500ms)
 *
 *  Enemy idle     : {key}.png           (key = undead / cknight / ...)
 *  Enemy attack   : {key}_attack.png    (tampil 800ms lalu kembali idle)
 *  Hit on player  : {key}_attack_hit.png (overlay 500ms)
 *  Enemy death    : fade-out alpha
 *
 *  ── BGM ─────────────────────────────────────────────────────────
 *  Login screen  : title_screen_theme.wav  (loop)
 *  Battle screen : default_battle_theme.wav (loop)
 *
 *  ── SFX ─────────────────────────────────────────────────────────
 *  Semua tombol  : button_click.wav
 *  Player aksi   : p_attack.wav / p_special_attack.wav / p_potion.wav / p_death.wav
 *  Enemy aksi    : {key}_appear.wav / {key}_attack.wav / {key}_death.wav
 * ================================================================
 */
public class GameGUI extends JFrame {

    private static final String A = "assets" + File.separator; // prefix path aset

    // ── Tema warna ────────────────────────────────────────────────
    private static final Color C_BG      = new Color(10,  8,  12);
    private static final Color C_PANEL   = new Color(18, 14,  22);
    private static final Color C_BORDER  = new Color(80, 50,  30);
    private static final Color C_GOLD    = new Color(200,160,  60);
    private static final Color C_RED     = new Color(180, 30,  30);
    private static final Color C_GREEN   = new Color(40, 160,  60);
    private static final Color C_BLUE    = new Color(40,  80, 200);
    private static final Color C_TXT     = new Color(210,200, 185);
    private static final Color C_DIM     = new Color(130,120, 100);
    private static final Color C_HOVER   = new Color(220,160,  50);

    // ── Font ──────────────────────────────────────────────────────
    private static final Font F_TITLE = new Font("Serif",      Font.BOLD,  22);
    private static final Font F_LABEL = new Font("Monospaced", Font.BOLD,  12);
    private static final Font F_LOG   = new Font("Monospaced", Font.PLAIN, 11);
    private static final Font F_BTN   = new Font("Monospaced", Font.BOLD,  12);
    private static final Font F_SMALL = new Font("Monospaced", Font.PLAIN, 10);

    // Ukuran sprite di arena
    private static final int SPW = 170, SPH = 170;
    // Ukuran hit-effect overlay
    private static final int HFW = 130, HFH = 130;

    // ── Posisi absolut di dalam JLayeredPane arena ────────────────
    // Arena: 780 x 210 px
    private static final int PLAYER_X = 50,  PLAYER_Y = 20;
    private static final int ENEMY_X  = 560, ENEMY_Y  = 20;
    // Hit effect diposisikan di atas karakter yang terkena
    private static final int HIT_ON_ENEMY_X  = ENEMY_X  + (SPW-HFW)/2;
    private static final int HIT_ON_ENEMY_Y  = ENEMY_Y  + (SPH-HFH)/2;
    private static final int HIT_ON_PLAYER_X = PLAYER_X + (SPW-HFW)/2;
    private static final int HIT_ON_PLAYER_Y = PLAYER_Y + (SPH-HFH)/2;

    // ── CardLayout ────────────────────────────────────────────────
    private CardLayout cardLayout;
    private JPanel     cardPanel;

    // ── Login Panel ───────────────────────────────────────────────
    private JTextField     fUsername;
    private JPasswordField fPassword;
    private JButton        btnLogin, btnRegister, btnLeaderboard;
    private JLabel         lblStatus;

    // ── Battle Panel — JLayeredPane arena ────────────────────────
    private JLayeredPane arenaLayer;
    private JLabel       bgLabel;          // Layer 0 — background PNG
    private JLabel       playerSprite;     // Layer 10
    private JLabel       enemySprite;      // Layer 10  (custom paint untuk alpha)
    private JLabel       hitEffectLabel;   // Layer 20  (overlay sementara)

    // Alpha untuk fade-out enemy (1f = opak, 0f = transparan)
    private float  enemyAlpha = 1f;
    private Timer  fadeTimer;

    // Sprite cache
    private ImageIcon playerIdleIcon;
    private ImageIcon enemyIdleIcon;
    private String    enemySpriteKey = "undead";

    // ── Battle Panel — Status & Log ───────────────────────────────
    private JLabel       lblPlayerName, lblEnemyName;
    private JProgressBar barPlayerHp, barPlayerMp, barEnemyHp;
    private JLabel       lblPlayerHp, lblPlayerMp, lblEnemyHp;
    private JLabel       lblScore;
    private JTextArea    battleLog;
    private JLabel       lblPotions;

    // ── Tombol aksi ───────────────────────────────────────────────
    private JButton btnAttack, btnSpecial, btnHeal;

    // ── Opening & Ending panel ────────────────────────────────
    private JLabel         lblEndingText;    // teks narasi ending (lama, tidak dipakai lagi)
    private JButton        btnOpeningNext;   // tombol Lanjut di opening

    // ── Cutscene Engine (Ending Visual Novel) ─────────────────────
    // Komponen panel ENDING yang baru — menggantikan buildEndingPanel lama
    private JLabel    csImageLabel;   // Layer gambar (full-size, di-scale)
    private JTextArea csTextArea;     // Kotak narasi teks bawah
    private JButton   csNextBtn;      // Tombol Next / Back to Title
    // State cutscene saat ini
    private List<CutsceneManager.Frame> csSequence;  // urutan frame aktif
    private int       csIndex = 0;                    // frame yang sedang ditampilkan
    private Runnable  csOnFinish;                     // callback saat cutscene selesai

    // ── Listeners (di-inject Controller) ─────────────────────────
    private ActionListener onLogin, onRegister, onAttack, onSpecial, onHeal, onLeaderboard;
    private ActionListener onOpeningNext;

    // =============================================================
    //  CONSTRUCTOR
    // =============================================================

    public GameGUI() {
        playerIdleIcon = loadIcon(A + "player.png", SPW, SPH);
        initFrame();
        buildCards();
        pack();
        setLocationRelativeTo(null);
    }

    // =============================================================
    //  INISIALISASI FRAME
    // =============================================================

    private void initFrame() {
        setTitle("REALM OF FEAR  —  Turn-Based RPG");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setResizable(false);
        getContentPane().setBackground(C_BG);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) {
                if (onLogin != null)
                    onLogin.actionPerformed(
                        new ActionEvent(GameGUI.this, ActionEvent.ACTION_PERFORMED, "EXIT"));
            }
        });
    }

    private void buildCards() {
        cardLayout = new CardLayout();
        cardPanel  = new JPanel(cardLayout);
        cardPanel.setBackground(C_BG);
        cardPanel.add(buildLoginPanel(),  "LOGIN");
        cardPanel.add(buildOpeningPanel(),"OPENING");
        cardPanel.add(buildBattlePanel(), "BATTLE");
        cardPanel.add(buildEndingPanel(), "ENDING");
        add(cardPanel);
    }

    // =============================================================
    //  LOGIN PANEL
    // =============================================================

    private JPanel buildLoginPanel() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(C_BG);
        root.setPreferredSize(new Dimension(520, 420));

        // Judul
        JLabel title = new JLabel("REALM OF FEAR", SwingConstants.CENTER);
        title.setFont(F_TITLE); title.setForeground(C_GOLD);
        title.setBorder(BorderFactory.createEmptyBorder(30,0,4,0));
        JLabel sub = new JLabel("— A Fear & Hunger Inspired RPG —", SwingConstants.CENTER);
        sub.setFont(F_SMALL); sub.setForeground(C_DIM);
        sub.setBorder(BorderFactory.createEmptyBorder(0,0,20,0));
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(C_BG);
        top.add(title, BorderLayout.NORTH);
        top.add(sub,   BorderLayout.SOUTH);

        // Form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(new Color(22,16,28));
        form.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(C_BORDER,1),
            BorderFactory.createEmptyBorder(24,30,20,30)));
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill=GridBagConstraints.HORIZONTAL; gc.insets=new Insets(6,4,6,4); gc.weightx=1;

        fUsername = new JTextField(14);
        fPassword = new JPasswordField(14);
        styleField(fUsername); styleField(fPassword);

        gc.gridx=0;gc.gridy=0; form.add(lbl("USERNAME :"),gc);
        gc.gridx=1;gc.gridy=0; form.add(fUsername,gc);
        gc.gridx=0;gc.gridy=1; form.add(lbl("PASSWORD :"),gc);
        gc.gridx=1;gc.gridy=1; form.add(fPassword,gc);

        lblStatus = new JLabel(" ",SwingConstants.CENTER);
        lblStatus.setFont(F_SMALL); lblStatus.setForeground(C_RED);
        gc.gridx=0;gc.gridy=2;gc.gridwidth=2; form.add(lblStatus,gc);

        btnLogin       = mkBtn("[ MASUK ]",       new Color(100,25,25));
        btnRegister    = mkBtn("[ DAFTAR ]",      new Color(40,40,60));
        // Tombol Leaderboard — membuka LeaderboardGUI
        btnLeaderboard = mkBtn("[ LEADERBOARD ]", new Color(60,40,90));
        JPanel bRow = new JPanel(new FlowLayout(FlowLayout.CENTER,10,0));
        bRow.setBackground(new Color(22,16,28));
        bRow.add(btnLogin); bRow.add(btnRegister);
        gc.gridx=0;gc.gridy=3;gc.gridwidth=2; form.add(bRow,gc);

        // Tombol leaderboard di baris terpisah agar tidak terlalu penuh
        JPanel lbRow = new JPanel(new FlowLayout(FlowLayout.CENTER,10,0));
        lbRow.setBackground(new Color(22,16,28));
        lbRow.add(btnLeaderboard);
        gc.gridx=0;gc.gridy=4;gc.gridwidth=2; form.add(lbRow,gc);

        JLabel hint = new JLabel("Demo: admin/1234  |  hunter/rpg2025",SwingConstants.CENTER);
        hint.setFont(F_SMALL); hint.setForeground(C_DIM);
        hint.setBorder(BorderFactory.createEmptyBorder(10,0,0,0));
        gc.gridx=0;gc.gridy=5;gc.gridwidth=2; form.add(hint,gc);

        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(C_BG); center.add(form);

        // Enter di password field = login
        fPassword.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode()==KeyEvent.VK_ENTER && onLogin!=null)
                    onLogin.actionPerformed(
                        new ActionEvent(btnLogin,ActionEvent.ACTION_PERFORMED,"LOGIN"));
            }
        });
        // SFX klik + delegasi ke Controller
        btnLogin.addActionListener(e -> {
            SoundPlayer.playSFX(A+"button_click.wav");
            if (onLogin!=null) onLogin.actionPerformed(e);
        });
        btnRegister.addActionListener(e -> {
            SoundPlayer.playSFX(A+"button_click.wav");
            if (onRegister!=null) onRegister.actionPerformed(e);
        });
        btnLeaderboard.addActionListener(e -> {
            SoundPlayer.playSFX(A+"button_click.wav");
            if (onLeaderboard!=null) onLeaderboard.actionPerformed(e);
        });

        root.add(top,    BorderLayout.NORTH);
        root.add(center, BorderLayout.CENTER);
        return root;
    }

    // =============================================================
    //  BATTLE PANEL
    // =============================================================

    private JPanel buildBattlePanel() {
        JPanel root = new JPanel(new BorderLayout(6,6));
        root.setBackground(C_BG);
        root.setPreferredSize(new Dimension(780, 680));
        root.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));

        root.add(buildArenaLayered(), BorderLayout.NORTH);
        root.add(buildStatusRow(),    BorderLayout.CENTER);

        JPanel bot = new JPanel(new BorderLayout(0,4));
        bot.setBackground(C_BG);
        bot.add(buildLogPanel(),    BorderLayout.CENTER);
        bot.add(buildActionPanel(), BorderLayout.SOUTH);
        root.add(bot, BorderLayout.SOUTH);
        return root;
    }

    /**
     * Arena menggunakan JLayeredPane sehingga hit-effect overlay (Layer 20)
     * bisa ditimpa di atas sprite (Layer 10) tanpa mengganggu layout.
     *
     * Cara kerja JLayeredPane di sini:
     *  - Semua komponen diposisikan secara absolut (setBounds)
     *  - Layer yang lebih tinggi = lebih depan secara visual
     *  - Saat hit-effect diperlukan: set icon + setVisible(true)
     *    lalu Timer 500ms → setVisible(false)
     */
    private JLayeredPane buildArenaLayered() {
        arenaLayer = new JLayeredPane();
        arenaLayer.setPreferredSize(new Dimension(780, 210));

        // ── Layer 0: background PNG ───────────────────────────────
        bgLabel = new JLabel();
        bgLabel.setBounds(0, 0, 780, 210);
        ImageIcon bgIcon = loadIcon(A + "default_background.png", 780, 210);
        if (bgIcon != null) {
            bgLabel.setIcon(bgIcon);
        } else {
            // Fallback: gradient gelap jika file tidak ada
            bgLabel = new JLabel() {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2=(Graphics2D)g;
                    g2.setPaint(new GradientPaint(0,0,new Color(5,5,20),0,105,new Color(15,10,25)));
                    g2.fillRect(0,0,780,105);
                    g2.setPaint(new GradientPaint(0,105,new Color(25,8,8),0,210,new Color(10,4,4)));
                    g2.fillRect(0,105,780,105);
                    g2.setColor(new Color(100,30,30,160));
                    g2.fillRect(0,103,780,4);
                }
            };
            bgLabel.setBounds(0,0,780,210);
        }
        arenaLayer.add(bgLabel, JLayeredPane.DEFAULT_LAYER);

        // ── Layer 10: sprite player ───────────────────────────────
        playerSprite = new JLabel("", SwingConstants.CENTER);
        playerSprite.setBounds(PLAYER_X, PLAYER_Y, SPW, SPH);
        if (playerIdleIcon != null) playerSprite.setIcon(playerIdleIcon);
        else { playerSprite.setText("[PLAYER]"); playerSprite.setForeground(C_GOLD); playerSprite.setFont(F_LABEL); }
        arenaLayer.add(playerSprite, JLayeredPane.PALETTE_LAYER);

        // ── Layer 10: sprite enemy (custom paint untuk alpha fade) ─
        enemySprite = new JLabel("", SwingConstants.CENTER) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, enemyAlpha));
                super.paintComponent(g2);
                g2.dispose();
            }
        };
        enemySprite.setBounds(ENEMY_X, ENEMY_Y, SPW, SPH);
        enemySprite.setText("[ENEMY]"); enemySprite.setForeground(C_RED); enemySprite.setFont(F_LABEL);
        arenaLayer.add(enemySprite, JLayeredPane.PALETTE_LAYER);

        // ── Layer 20: hit-effect overlay (awalnya tersembunyi) ────
        hitEffectLabel = new JLabel("", SwingConstants.CENTER);
        hitEffectLabel.setBounds(HIT_ON_ENEMY_X, HIT_ON_ENEMY_Y, HFW, HFH);
        hitEffectLabel.setVisible(false);
        arenaLayer.add(hitEffectLabel, JLayeredPane.MODAL_LAYER);

        return arenaLayer;
    }

    private JPanel buildStatusRow() {
        JPanel row = new JPanel(new GridLayout(1,2,8,0));
        row.setBackground(C_BG);

        // Player
        JPanel pp = statusBox(C_BORDER);
        lblPlayerName = new JLabel("PLAYER",SwingConstants.LEFT);
        lblPlayerName.setFont(F_LABEL); lblPlayerName.setForeground(C_GOLD);
        barPlayerHp = mkBar(C_GREEN, 100); barPlayerMp = mkBar(C_BLUE,50);
        lblPlayerHp = statLbl("HP: 100/100"); lblPlayerMp = statLbl("MP:  50/ 50");
        lblScore    = new JLabel("SCORE: 0",SwingConstants.RIGHT);
        lblScore.setFont(F_SMALL); lblScore.setForeground(C_DIM);
        JPanel ph = new JPanel(new BorderLayout());
        ph.setBackground(C_PANEL); ph.add(lblPlayerName,BorderLayout.WEST); ph.add(lblScore,BorderLayout.EAST);
        pp.add(ph); pp.add(lblPlayerHp); pp.add(barPlayerHp); pp.add(lblPlayerMp); pp.add(barPlayerMp);
        row.add(pp);

        // Enemy
        JPanel ep = statusBox(C_RED);
        lblEnemyName = new JLabel("ENEMY",SwingConstants.LEFT);
        lblEnemyName.setFont(F_LABEL); lblEnemyName.setForeground(new Color(220,80,80));
        barEnemyHp = mkBar(new Color(180,40,40),100); lblEnemyHp = statLbl("HP: ???/???");
        ep.add(lblEnemyName); ep.add(lblEnemyHp); ep.add(barEnemyHp);
        row.add(ep);

        JPanel w = new JPanel(new BorderLayout());
        w.setBackground(C_BG); w.setPreferredSize(new Dimension(780,105)); w.add(row);
        return w;
    }

    private JPanel buildLogPanel() {
        battleLog = new JTextArea(7,60);
        battleLog.setEditable(false);
        battleLog.setBackground(new Color(8,6,10)); battleLog.setForeground(C_TXT);
        battleLog.setFont(F_LOG); battleLog.setMargin(new Insets(6,8,6,8));
        battleLog.setLineWrap(true); battleLog.setWrapStyleWord(true);
        JScrollPane sc = new JScrollPane(battleLog);
        sc.setBorder(BorderFactory.createLineBorder(C_BORDER,1));
        JLabel lt = new JLabel("  > CATATAN PERTARUNGAN",SwingConstants.LEFT);
        lt.setFont(F_SMALL); lt.setForeground(C_DIM);
        lt.setBackground(new Color(14,10,18)); lt.setOpaque(true);
        lt.setBorder(BorderFactory.createEmptyBorder(3,4,3,0));
        JPanel lp = new JPanel(new BorderLayout());
        lp.setBackground(C_BG); lp.add(lt,BorderLayout.NORTH); lp.add(sc,BorderLayout.CENTER);
        return lp;
    }

    private JPanel buildActionPanel() {
        btnAttack  = mkBtn("[ SERANG ]",       new Color(100,25,25));
        btnSpecial = mkBtn("[ RITUAL GELAP ]", new Color(50,25,100));
        btnHeal    = mkBtn("[ MINUM RAMUAN ]", new Color(25,70,30));
        lblPotions = new JLabel("Ramuan: 3x");
        lblPotions.setFont(F_SMALL); lblPotions.setForeground(C_DIM);

        JPanel ap = new JPanel(new FlowLayout(FlowLayout.CENTER,10,8));
        ap.setBackground(new Color(14,10,18));
        ap.setBorder(BorderFactory.createMatteBorder(1,0,0,0,C_BORDER));
        ap.add(btnAttack); ap.add(btnSpecial); ap.add(btnHeal); ap.add(lblPotions);

        // SFX klik sebelum delegasi ke Controller
        btnAttack .addActionListener(e -> { SoundPlayer.playSFX(A+"button_click.wav"); if(onAttack !=null) onAttack .actionPerformed(e); });
        btnSpecial.addActionListener(e -> { SoundPlayer.playSFX(A+"button_click.wav"); if(onSpecial!=null) onSpecial.actionPerformed(e); });
        btnHeal   .addActionListener(e -> { SoundPlayer.playSFX(A+"button_click.wav"); if(onHeal   !=null) onHeal   .actionPerformed(e); });
        return ap;
    }

    // =============================================================
    //  PUBLIC API — dipanggil Controller
    // =============================================================

    /** Beralih ke login panel + mulai BGM title screen. */
    public void showLoginPanel() {
        cardLayout.show(cardPanel,"LOGIN");
        setSize(520,420); setLocationRelativeTo(null);
        lblStatus.setText(" "); fUsername.setText(""); fPassword.setText("");
        fUsername.requestFocus();
        SoundPlayer.playBGM(A+"title_screen_theme.wav");
    }

    /** Beralih ke battle panel + ganti BGM ke battle theme. */
    public void showBattlePanel() {
        cardLayout.show(cardPanel,"BATTLE");
        setSize(780,680); setLocationRelativeTo(null);
        SoundPlayer.playBGM(A+"default_battle_theme.wav");
    }

    public void setLoginStatus(String msg, boolean isError) {
        lblStatus.setText(msg);
        lblStatus.setForeground(isError ? C_RED : new Color(80,200,80));
    }

    public void updatePlayerStatus(String name,int hp,int maxHp,int mp,int maxMp) {
        lblPlayerName.setText(name.toUpperCase());
        barPlayerHp.setMaximum(maxHp); barPlayerHp.setValue(Math.max(0,hp));
        barPlayerMp.setMaximum(maxMp); barPlayerMp.setValue(Math.max(0,mp));
        lblPlayerHp.setText(String.format("HP: %3d/%3d",hp,maxHp));
        lblPlayerMp.setText(String.format("MP: %3d/%3d",mp,maxMp));
        if      (hp<=maxHp*0.25) barPlayerHp.setForeground(new Color(200,30,30));
        else if (hp<=maxHp*0.50) barPlayerHp.setForeground(new Color(200,160,30));
        else                     barPlayerHp.setForeground(C_GREEN);
    }

    public void updateEnemyStatus(String name,String type,int hp,int maxHp) {
        lblEnemyName.setText(name.toUpperCase()+"  ["+type+"]");
        barEnemyHp.setMaximum(Math.max(1,maxHp)); barEnemyHp.setValue(Math.max(0,hp));
        lblEnemyHp.setText(String.format("HP: %3d/%3d",hp,maxHp));
    }

    /**
     * Load sprite idle musuh baru + reset alpha (dari fade sebelumnya).
     * Juga putar suara appear musuh tersebut.
     */
    public void setEnemySpriteKey(String key) {
        enemySpriteKey      = key;
        enemyAlpha          = 1f;
        enemyIdleIcon       = loadIcon(A+key+".png", SPW, SPH);
        if (enemyIdleIcon!=null) { enemySprite.setIcon(enemyIdleIcon); enemySprite.setText(""); }
        else { enemySprite.setIcon(null); enemySprite.setText("["+key.toUpperCase()+"]"); enemySprite.setForeground(C_RED); }
        enemySprite.repaint();
    }

    /**
     * Tampilkan sprite aksi player (p_attack/p_special_attack/p_potion)
     * selama 800ms lalu kembali ke idle.
     */
    public void showPlayerAction(String spriteKey) {
        ImageIcon icon = loadIcon(A+spriteKey+".png", SPW, SPH);
        if (icon==null) return;
        playerSprite.setIcon(icon);
        
        // Timer tidak perlu setRepeats(false) karena addActionListener Timer
        // default non-repeating jika dipanggil sekali — tapi untuk safety:
        Timer t = new Timer(800, e -> playerSprite.setIcon(playerIdleIcon));
        t.setRepeats(false); t.start();
        
    }

    /**
     * Tampilkan sprite attack musuh selama 800ms lalu kembali ke idle.
     */
    public void showEnemyAttack(String attackKey) {
        ImageIcon icon = loadIcon(A+attackKey+".png", SPW, SPH);
        if (icon==null) return;
        enemySprite.setIcon(icon);
        Timer t = new Timer(800, e -> enemySprite.setIcon(enemyIdleIcon));
        t.setRepeats(false); t.start();
    }

    /**
     * Tampilkan hit-effect overlay di atas karakter yang terkena serangan.
     *
     * Cara kerja JLayeredPane overlay:
     * 1. Posisikan hitEffectLabel di atas sprite karakter target
     * 2. Set icon hit-effect PNG
     * 3. setVisible(true) → gambar muncul di Layer 20 (paling depan)
     * 4. Timer 500ms → setVisible(false) → efek menghilang
     *
     * @param hitSpriteName  nama file PNG hit effect tanpa ekstensi
     * @param targetIsEnemy  true = efek di atas enemy, false = di atas player
     */
    public void showHitEffect(String hitSpriteName, boolean targetIsEnemy) {
        ImageIcon hitIcon = loadIcon(A+hitSpriteName+".png", HFW, HFH);
        if (hitIcon==null) return;

        // Reposisi overlay sesuai target
        if (targetIsEnemy) {
            hitEffectLabel.setBounds(HIT_ON_ENEMY_X, HIT_ON_ENEMY_Y, HFW, HFH);
        } else {
            hitEffectLabel.setBounds(HIT_ON_PLAYER_X, HIT_ON_PLAYER_Y, HFW, HFH);
        }

        hitEffectLabel.setIcon(hitIcon);
        hitEffectLabel.setVisible(true);

        // Hilangkan setelah 500ms
        Timer t = new Timer(500, e -> hitEffectLabel.setVisible(false));
        t.setRepeats(false); t.start();
    }

    /**
     * Fade-out musuh: alpha 1.0 → 0.0 dalam ~700ms.
     * Setelah selesai jalankan callback (dikirim dari Controller).
     */
    public void fadeOutEnemy(Runnable onComplete) {
        if (fadeTimer!=null) fadeTimer.stop();
        enemyAlpha = 1f;
        fadeTimer  = new Timer(40, null);
        fadeTimer.addActionListener(e -> {
            enemyAlpha -= 0.07f;
            if (enemyAlpha<=0f) {
                enemyAlpha = 0f; fadeTimer.stop();
                enemySprite.setIcon(null); enemySprite.setText("");
                if (onComplete!=null) onComplete.run();
            }
            enemySprite.repaint();
        });
        fadeTimer.start();
    }

    /**
     * Tampilkan p_death.png pada player, tunggu 900ms, panggil callback.
     */
    public void showPlayerDeath(Runnable onComplete) {
        ImageIcon icon = loadIcon(A+"p_death.png", SPW, SPH);
        if (icon!=null) playerSprite.setIcon(icon);
        Timer t = new Timer(900, e -> { if(onComplete!=null) onComplete.run(); });
        t.setRepeats(false); t.start();
    }

    public void appendLog(String msg) {
        battleLog.append(msg+"\n");
        battleLog.setCaretPosition(battleLog.getDocument().getLength());
    }
    public void clearLog()                        { battleLog.setText(""); }
    public void setBattleButtonsEnabled(boolean b){ btnAttack.setEnabled(b); btnSpecial.setEnabled(b); btnHeal.setEnabled(b); }
    public void setPotionCount(int n)             { lblPotions.setText("Ramuan: "+n+"x"); }
    public void setScore(int s)                   { lblScore.setText("SCORE: "+s); }

    // =============================================================
    //  OPENING PANEL — Cutscene narasi sebelum battle pertama
    // =============================================================

    /**
     * Membangun panel opening cutscene.
     * Menampilkan gambar latar + teks narasi + tombol "Lanjut".
     * Dipicu Controller setelah login berhasil.
     */
    private JPanel buildOpeningPanel() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.BLACK);
        root.setPreferredSize(new Dimension(780, 480));

        // ── Gambar latar belakang opening ────────────────────────
        JLabel bgImg = new JLabel("", SwingConstants.CENTER);
        bgImg.setLayout(new BorderLayout());
        ImageIcon openingBg = loadIcon(A + "opening_bg.png", 780, 380);
        if (openingBg != null) {
            bgImg.setIcon(openingBg);
        } else {
            // Fallback jika file tidak ada
            bgImg.setBackground(new Color(5, 3, 8));
            bgImg.setOpaque(true);
            JLabel placeholder = new JLabel("[ opening_bg.png ]", SwingConstants.CENTER);
            placeholder.setForeground(new Color(60, 50, 40));
            placeholder.setFont(new Font("Monospaced", Font.ITALIC, 14));
            bgImg.add(placeholder, BorderLayout.CENTER);
        }
        bgImg.setPreferredSize(new Dimension(780, 380));

        // ── Kotak dialog teks narasi ─────────────────────────────
        JPanel dialogBox = new JPanel(new BorderLayout(10, 0));
        dialogBox.setBackground(new Color(8, 6, 10));
        dialogBox.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(2, 0, 0, 0, new Color(80, 50, 30)),
            BorderFactory.createEmptyBorder(14, 20, 14, 20)
        ));
        dialogBox.setPreferredSize(new Dimension(780, 100));

        // Teks narasi opening
        JTextArea narasi = new JTextArea(
            "Di tengah Perang Seratus Tahun, seorang ksatria yang kelelahan menemukan" + "\n"
          + "sebuah reruntuhan kuno. Tanpa menyadari bahaya, ia melangkah masuk dan" + "\n"
          + "terjebak di alam yang tak dikenal..."
        );
        narasi.setEditable(false);
        narasi.setOpaque(false);
        narasi.setForeground(new Color(210, 200, 185));
        narasi.setFont(new Font("Serif", Font.ITALIC, 14));
        narasi.setWrapStyleWord(true);
        narasi.setLineWrap(true);

        // Tombol "Lanjut ▶"
        btnOpeningNext = new JButton("Lanjut  ▶");
        btnOpeningNext.setBackground(new Color(80, 50, 20));
        btnOpeningNext.setForeground(new Color(200, 160, 60));
        btnOpeningNext.setFont(new Font("Monospaced", Font.BOLD, 12));
        btnOpeningNext.setFocusPainted(false);
        btnOpeningNext.setBorderPainted(false);
        btnOpeningNext.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnOpeningNext.setPreferredSize(new Dimension(110, 30));
        btnOpeningNext.addActionListener(e -> {
            SoundPlayer.playSFX(A + "button_click.wav");
            if (onOpeningNext != null) onOpeningNext.actionPerformed(e);
        });

        dialogBox.add(narasi,        BorderLayout.CENTER);
        dialogBox.add(btnOpeningNext, BorderLayout.EAST);

        root.add(bgImg,     BorderLayout.CENTER);
        root.add(dialogBox, BorderLayout.SOUTH);
        return root;
    }

    // =============================================================
    //  ENDING PANEL — Layar teks narasi penutup
    // =============================================================

    /**
     * Membangun panel ENDING sebagai mesin cutscene visual novel.
     *
     * Layout (BorderLayout, 780x560):
     *  ┌──────────────────────────────────┐
     *  │  csImageLabel  (CENTER, hitam)   │  ← gambar PNG di-scale / layar hitam
     *  ├──────────────────────────────────┤
     *  │  csTextArea    (teks narasi)     │  ← JTextArea transparan, warna emas
     *  │       [ Next / Back to Title ]   │  ← tombol navigasi
     *  └──────────────────────────────────┘
     *
     * Cara pakai dari Controller:
     *   view.startCutscene(sequence, onFinishCallback);
     */
    private JPanel buildEndingPanel() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.BLACK);
        root.setPreferredSize(new Dimension(780, 560));

        // ── Area gambar (CENTER) ──────────────────────────────────
        csImageLabel = new JLabel("", SwingConstants.CENTER);
        csImageLabel.setBackground(Color.BLACK);
        csImageLabel.setOpaque(true);
        csImageLabel.setPreferredSize(new Dimension(780, 380));
        root.add(csImageLabel, BorderLayout.CENTER);

        // ── Kotak teks narasi (SOUTH) ─────────────────────────────
        JPanel textBox = new JPanel(new BorderLayout(10, 0));
        textBox.setBackground(new Color(8, 5, 12));
        textBox.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(2, 0, 0, 0, new Color(80, 50, 30)),
            BorderFactory.createEmptyBorder(12, 18, 12, 18)
        ));

        // JTextArea untuk narasi — transparan, wrap otomatis
        csTextArea = new JTextArea(4, 50);
        csTextArea.setEditable(false);
        csTextArea.setOpaque(false);
        csTextArea.setForeground(new Color(215, 200, 170));
        csTextArea.setFont(new Font("Serif", Font.ITALIC, 14));
        csTextArea.setLineWrap(true);
        csTextArea.setWrapStyleWord(true);
        csTextArea.setFocusable(false);

        // Tombol Next (teks berubah jadi "Back to Title" di frame terakhir)
        csNextBtn = new JButton("[ Next  ▶ ]");
        csNextBtn.setBackground(new Color(60, 40, 15));
        csNextBtn.setForeground(new Color(200, 160, 60));
        csNextBtn.setFont(new Font("Monospaced", Font.BOLD, 12));
        csNextBtn.setFocusPainted(false);
        csNextBtn.setBorderPainted(false);
        csNextBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        csNextBtn.setPreferredSize(new Dimension(180, 34));
        csNextBtn.addActionListener(e -> {
            SoundPlayer.playSFX(A + "button_click.wav");
            advanceCutscene();
        });

        JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        btnWrap.setOpaque(false);
        btnWrap.add(csNextBtn);

        textBox.add(csTextArea, BorderLayout.CENTER);
        textBox.add(btnWrap,    BorderLayout.EAST);
        root.add(textBox, BorderLayout.SOUTH);

        return root;
    }

    // =============================================================
    //  PUBLIC API BARU — dipanggil Controller
    // =============================================================

    /** Tampilkan panel opening cutscene. */
    public void showOpeningPanel() {
        cardLayout.show(cardPanel, "OPENING");
        setSize(780, 480);
        setLocationRelativeTo(null);
    }

    // =============================================================
    //  CUTSCENE ENGINE API
    // =============================================================

    /**
     * Memulai cutscene ending.
     * Hentikan BGM, tampilkan panel ENDING, lalu tampilkan frame pertama.
     *
     * @param sequence  List<Frame> dari CutsceneManager.getEnding(id)
     * @param onFinish  Runnable dipanggil saat user klik tombol di frame terakhir
     *                  (null = kembali ke login panel secara default)
     */
    public void startCutscene(List<CutsceneManager.Frame> sequence, Runnable onFinish) {
        SoundPlayer.stopBGM();          // matikan BGM battle
        this.csSequence = sequence;
        this.csIndex    = 0;
        this.csOnFinish = onFinish;

        cardLayout.show(cardPanel, "ENDING");
        setSize(780, 560);
        setLocationRelativeTo(null);

        showCutsceneFrame(0);           // tampilkan frame pertama
    }

    /**
     * Tampilkan satu frame cutscene berdasarkan index.
     *
     * Cara kerja:
     * - Jika frame.imagePath != null → load PNG dan set ke csImageLabel
     * - Jika null → kosongkan icon, background tetap hitam (layar hitam)
     * - Jika frame.sfxPath != null → putar SFX
     * - Jika ini frame terakhir → ubah tombol menjadi "Back to Title Screen"
     */
    private void showCutsceneFrame(int index) {
        if (csSequence == null || index >= csSequence.size()) return;
        CutsceneManager.Frame frame = csSequence.get(index);

        // ── Gambar ────────────────────────────────────────────────
        if (frame.imagePath != null) {
            ImageIcon img = loadIcon(frame.imagePath, 780, 380);
            csImageLabel.setIcon(img);
        } else {
            // Layar hitam — kosongkan icon
            csImageLabel.setIcon(null);
        }
        csImageLabel.revalidate();
        csImageLabel.repaint();

        // ── Teks narasi ───────────────────────────────────────────
        csTextArea.setText(frame.text);
        csTextArea.setCaretPosition(0); // scroll ke atas

        // ── SFX ───────────────────────────────────────────────────
        if (frame.sfxPath != null) {
            SoundPlayer.playSFX(frame.sfxPath);
        }

        // ── Label tombol: frame terakhir → "Back to Title Screen" ─
        boolean isLast = (index == csSequence.size() - 1);
        csNextBtn.setText(isLast ? "[ Back to Title Screen ]" : "[ Next  ▶ ]");
        csNextBtn.setPreferredSize(isLast ? new Dimension(230, 34) : new Dimension(180, 34));
    }

    /**
     * Maju ke frame berikutnya, atau selesaikan cutscene jika sudah habis.
     * Dipanggil oleh ActionListener tombol Next.
     */
    private void advanceCutscene() {
        csIndex++;
        if (csSequence != null && csIndex < csSequence.size()) {
            showCutsceneFrame(csIndex);
        } else {
            // Cutscene selesai
            if (csOnFinish != null) {
                csOnFinish.run();
            } else {
                showLoginPanel(); // default: kembali ke menu
            }
        }
    }

    /**
     * Tampilkan dialog pemilihan Relic setelah musuh dikalahkan.
     * Mengembalikan pilihan user: "khorn", "beelzebub", "lucifer", atau "skip".
     *
     * Menggunakan JOptionPane dengan tombol custom agar sesuai tema.
     *
     * @param enemyName  Nama musuh yang baru dikalahkan (untuk narasi)
     * @param khornStack Stack Khorn saat ini (untuk info)
     * @param beeStack   Stack Beelzebub saat ini
     * @param lucStack   Stack Lucifer saat ini
     * @return String pilihan: "khorn" | "beelzebub" | "lucifer" | "skip"
     */
    public String showRelicDialog(String enemyName,
                                   int khornStack, int beeStack, int lucStack) {
        // Panel isi dialog
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(15, 10, 22));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        // Header narasi
        JLabel header = new JLabel(
            "<html><center><b style='color:#C8A020;'>"
            + enemyName + " telah jatuh.</b><br>"
            + "<span style='color:#AA9870;font-size:9pt;'>"
            + "Sebuah fragment jatuh dari tubuhnya. Pilih satu:</span></center></html>",
            SwingConstants.CENTER);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        panel.add(header, BorderLayout.NORTH);

        // Grid 3 pilihan relic
        JPanel relicGrid = new JPanel(new GridLayout(1, 3, 8, 0));
        relicGrid.setBackground(new Color(15, 10, 22));

        relicGrid.add(mkRelicCard(
            "Fragment of Wrath", "[ +5 DMG per stack ]", "Stack maks: 4",
            A + "Fragment_of_Wrath.png",
            khornStack, 4, new Color(120, 20, 20)
        ));
        relicGrid.add(mkRelicCard(
            "Fragment of Gluttony", "[ +10 Max HP per stack ]", "Stack maks: 4",
            A + "Fragment_of_Gluttony.png",
            beeStack, 4, new Color(20, 80, 20)
        ));
        relicGrid.add(mkRelicCard(
            "Fragment of Pride", "[ +8 Max MP per stack ]", "Stack maks: 4",
            A + "Fragment_of_Pride.png",
            lucStack, 4, new Color(20, 40, 120)
        ));
        panel.add(relicGrid, BorderLayout.CENTER);

        // Tampilkan dialog dengan 4 tombol
        Object[] options = {
            "Wrath",
            "Gluttony",
            "Pride",
            "Lewati"
        };

        int choice = JOptionPane.showOptionDialog(
            this, panel,
            "✦  Fragment  ✦",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.PLAIN_MESSAGE,
            null,
            options,
            options[3]  // default: Lewati
        );

        return switch (choice) {
            case 0 -> "khorn";
            case 1 -> "beelzebub";
            case 2 -> "lucifer";
            default -> "skip";
        };
    }

    /** Helper: membuat kartu info relic untuk dialog. */
    /**
     * Kartu relic dengan gambar fragment di bagian atas.
     * imagePath = path ke Fragment_of_Xxx.png
     */
    private JPanel mkRelicCard(String name, String subtitle, String buff,
                                String imagePath,
                                int stack, int maxStack, Color accent) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(new Color(22, 16, 30));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(accent, 1),
            BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));

        // Gambar fragment di atas kartu
        JLabel lImg = new JLabel("", SwingConstants.CENTER);
        lImg.setAlignmentX(CENTER_ALIGNMENT);
        ImageIcon fragIcon = loadIcon(imagePath, 70, 70);
        if (fragIcon != null) lImg.setIcon(fragIcon);
        else { lImg.setText("[ ? ]"); lImg.setForeground(new Color(150,130,100)); }

        JLabel lName = new JLabel(name, SwingConstants.CENTER);
        lName.setFont(new Font("Serif", Font.BOLD, 12));
        lName.setForeground(new Color(200, 160, 60));
        lName.setAlignmentX(CENTER_ALIGNMENT);

        JLabel lSub = new JLabel(subtitle, SwingConstants.CENTER);
        lSub.setFont(new Font("Monospaced", Font.ITALIC, 10));
        lSub.setForeground(new Color(150, 130, 100));
        lSub.setAlignmentX(CENTER_ALIGNMENT);

        JLabel lBuff = new JLabel(buff, SwingConstants.CENTER);
        lBuff.setFont(new Font("Monospaced", Font.BOLD, 11));
        lBuff.setForeground(new Color(210, 200, 185));
        lBuff.setAlignmentX(CENTER_ALIGNMENT);

        // Stack indicator: misal "Stack: 2/4"
        JLabel lStack = new JLabel("Stack: " + stack + "/" + maxStack, SwingConstants.CENTER);
        lStack.setFont(new Font("Monospaced", Font.PLAIN, 10));
        lStack.setForeground(stack >= maxStack ? new Color(180, 30, 30)
                                               : new Color(100, 180, 100));
        lStack.setAlignmentX(CENTER_ALIGNMENT);

        card.add(lImg);
        card.add(Box.createVerticalStrut(4));
        card.add(lName);
        card.add(Box.createVerticalStrut(2));
        card.add(lSub);
        card.add(Box.createVerticalStrut(6));
        card.add(lBuff);
        card.add(Box.createVerticalStrut(4));
        card.add(lStack);
        return card;
    }

    /** Setter untuk listener tombol Lanjut di opening. */
    public void setOnOpeningNext(ActionListener al) { onOpeningNext = al; }

    // Memutar SFX dari View
    public void playSFX(String filename) { SoundPlayer.playSFX(A + filename); }

    /**
     * Ganti background arena pertarungan.
     * Dipanggil Controller saat boss Abyssal Galmation muncul.
     * @param bgFilename nama file PNG di folder assets/
     */
    public void setArenaBg(String bgFilename) {
        ImageIcon bg = loadIcon(A + bgFilename, 780, 210);
        if (bg != null) {
            bgLabel.setIcon(bg);
        }
        bgLabel.revalidate();
        bgLabel.repaint();
    }

    /**
     * Reset background arena ke default_background.png.
     * Dipanggil saat kembali dari boss fight.
     */
    public void resetArenaBg() {
        setArenaBg("default_background.png");
    }

    /**
     * Tampilkan dialog The Primordial Blood setelah bos dikalahkan.
     * Memuat gambar The_Primordial_Blood.png dan teks deskripsi.
     */
    public void showPrimordialBloodDialog() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(new Color(10, 6, 16));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        panel.setPreferredSize(new Dimension(420, 300));

        // Gambar item
        JLabel imgLbl = new JLabel("", SwingConstants.CENTER);
        ImageIcon icon = loadIcon(A + "The_Primordial_Blood.png", 130, 130);
        if (icon != null) imgLbl.setIcon(icon);
        else { imgLbl.setText("[The Primordial Blood]"); imgLbl.setForeground(new Color(160,30,30)); }
        imgLbl.setPreferredSize(new Dimension(150, 140));

        // Teks deskripsi
        JPanel txtPanel = new JPanel();
        txtPanel.setLayout(new BoxLayout(txtPanel, BoxLayout.Y_AXIS));
        txtPanel.setBackground(new Color(10, 6, 16));

        JLabel title = new JLabel("The Primordial Blood");
        title.setFont(new Font("Serif", Font.BOLD, 15));
        title.setForeground(new Color(180, 30, 30));

        JTextArea desc = new JTextArea("[Unreadable Runes]\n\nDarah kuno yang mengalir dari tubuh sang dewa.\nSesuatu yang tidak seharusnya dipegang oleh manusia.");
        desc.setEditable(false); desc.setOpaque(false);
        desc.setForeground(new Color(200, 180, 150));
        desc.setFont(new Font("Serif", Font.ITALIC, 12));
        desc.setLineWrap(true); desc.setWrapStyleWord(true);

        txtPanel.add(title);
        txtPanel.add(Box.createVerticalStrut(8));
        txtPanel.add(desc);

        panel.add(imgLbl,   BorderLayout.WEST);
        panel.add(txtPanel, BorderLayout.CENTER);

        JOptionPane.showMessageDialog(this, panel, "✦  Item Ditemukan  ✦", JOptionPane.PLAIN_MESSAGE);
    }

    /**
     * Tampilkan flash panel relic (1.5 detik) sebelum cutscene dimulai.
     * Memperlihatkan gambar Relic_of_Xxx.png sesuai ending yang terpicu.
     *
     * @param relicFilename  nama file PNG, misal "Relic_of_Khorn.png"
     * @param onDone         callback setelah 1.5 detik (memulai cutscene)
     */
    public void showRelicFlash(String relicFilename, Runnable onDone) {
        // Overlay semi-transparan di atas panel battle yang sedang tampil
        JDialog flash = new JDialog(this, true);
        flash.setUndecorated(true);
        flash.setBackground(new Color(0, 0, 0, 0));

        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(new Color(5, 3, 10));
        p.setPreferredSize(new Dimension(320, 320));
        p.setBorder(BorderFactory.createLineBorder(new Color(180, 140, 40), 2));

        JLabel lbl = new JLabel("", SwingConstants.CENTER);
        ImageIcon icon = loadIcon(A + relicFilename, 220, 220);
        if (icon != null) lbl.setIcon(icon);
        else { lbl.setText(relicFilename); lbl.setForeground(C_GOLD); lbl.setFont(F_TITLE); }
        p.add(lbl);

        flash.add(p);
        flash.pack();
        flash.setLocationRelativeTo(this);

        // Timer: tutup dialog setelah 1500ms lalu jalankan callback
        Timer t = new Timer(1500, e -> {
            flash.dispose();
            if (onDone != null) onDone.run();
        });
        t.setRepeats(false); t.start();
        flash.setVisible(true);
    }

    public void showMessage(String title,String msg){ JOptionPane.showMessageDialog(this,msg,title,JOptionPane.PLAIN_MESSAGE); }
    public boolean showConfirm(String title,String msg){ return JOptionPane.showConfirmDialog(this,msg,title,JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION; }
    public String[] showRegisterDialog() {
        JTextField u=new JTextField(12); JPasswordField p=new JPasswordField(12);
        styleField(u); styleField(p);
        JPanel panel=new JPanel(new GridLayout(2,2,5,8)); panel.setBackground(C_PANEL);
        panel.add(lbl("Username:")); panel.add(u); panel.add(lbl("Password:")); panel.add(p);
        int r=JOptionPane.showConfirmDialog(this,panel,"Daftar Akun Baru",JOptionPane.OK_CANCEL_OPTION);
        if(r==JOptionPane.OK_OPTION) return new String[]{u.getText().trim(),new String(p.getPassword())};
        return null;
    }
    public String getLoginUsername(){ return fUsername.getText().trim(); }
    public String getLoginPassword(){ return new String(fPassword.getPassword()); }

    // ── Setter listener ───────────────────────────────────────────
    public void setOnLogin   (ActionListener al){ onLogin=al; }
    public void setOnRegister(ActionListener al){ onRegister=al; }
    public void setOnAttack  (ActionListener al){ onAttack=al; }
    public void setOnSpecial (ActionListener al){ onSpecial=al; }
    public void setOnHeal       (ActionListener al){ onHeal=al; }
    public void setOnLeaderboard(ActionListener al){ onLeaderboard=al; }

    // ── Private helpers ───────────────────────────────────────────

    private ImageIcon loadIcon(String path,int w,int h) {
        File f=new File(path);
        if(!f.exists()){ System.out.println("[View] Tidak ada: "+path); return null; }
        Image img=new ImageIcon(path).getImage().getScaledInstance(w,h,Image.SCALE_SMOOTH);
        return new ImageIcon(img);
    }
    private JPanel statusBox(Color border) {
        JPanel p=new JPanel(); p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));
        p.setBackground(C_PANEL);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(border,1),BorderFactory.createEmptyBorder(8,12,8,12)));
        return p;
    }
    private JProgressBar mkBar(Color c,int max) {
        JProgressBar b=new JProgressBar(0,max); b.setValue(max);
        b.setForeground(c); b.setBackground(new Color(30,30,40));
        b.setBorderPainted(false); b.setStringPainted(false);
        b.setPreferredSize(new Dimension(340,13)); b.setMaximumSize(new Dimension(Integer.MAX_VALUE,13));
        b.setAlignmentX(LEFT_ALIGNMENT); return b;
    }
    private JLabel statLbl(String t) {
        JLabel l=new JLabel(t); l.setFont(F_SMALL); l.setForeground(C_DIM);
        l.setAlignmentX(LEFT_ALIGNMENT); l.setBorder(BorderFactory.createEmptyBorder(3,0,1,0));
        return l;
    }
    private JLabel lbl(String t){ JLabel l=new JLabel(t); l.setFont(F_LABEL); l.setForeground(C_TXT); return l; }
    private JButton mkBtn(String t,Color bg) {
        JButton b=new JButton(t); b.setBackground(bg); b.setForeground(C_TXT); b.setFont(F_BTN);
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(170,36));
        b.addMouseListener(new MouseAdapter(){
            @Override public void mouseEntered(MouseEvent e){b.setForeground(C_HOVER);}
            @Override public void mouseExited (MouseEvent e){b.setForeground(C_TXT);}
        });
        return b;
    }
    private void styleField(JTextField f) {
        f.setBackground(new Color(30,22,38)); f.setForeground(C_TXT); f.setCaretColor(C_GOLD);
        f.setFont(F_LABEL);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(C_BORDER),BorderFactory.createEmptyBorder(4,8,4,8)));
    }
}
