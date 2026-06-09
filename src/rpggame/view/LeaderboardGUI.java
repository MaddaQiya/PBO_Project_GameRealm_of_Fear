package rpggame.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.*;

/**
 * ================================================================
 *  Class: LeaderboardGUI  (View Layer — extends JFrame)
 *  Implementasi: GUI Swing dengan JTable
 *
 *  SOLID — Single Responsibility Principle (SRP):
 *  Class ini HANYA mengurus tampilan leaderboard dan menangkap
 *  event tombol. Tidak ada logika database atau query di sini.
 *
 *  Komponen utama:
 *  - JTable + DefaultTableModel → menampilkan data score_history
 *  - Tombol Delete  → hapus baris terpilih
 *  - Tombol Update  → edit skor baris terpilih via JOptionPane
 *  - Tombol Refresh → muat ulang data dari DB
 *  - Tombol Back    → kembali ke Title Screen
 *
 *  Pola MVC (View):
 *  - Menyediakan getter untuk input user (baris terpilih, nilai baru)
 *  - Menyediakan setter untuk update tampilan tabel
 *  - Listener di-inject dari luar oleh LeaderboardController
 * ================================================================
 */
public class LeaderboardGUI extends JFrame {

    // ── Warna tema (sama dengan GameGUI) ─────────────────────────
    private static final Color C_BG     = new Color(10,  8,  12);
    private static final Color C_PANEL  = new Color(18, 14,  22);
    private static final Color C_BORDER = new Color(80, 50,  30);
    private static final Color C_GOLD   = new Color(200,160,  60);
    private static final Color C_RED    = new Color(180, 30,  30);
    private static final Color C_TXT    = new Color(210,200, 185);
    private static final Color C_DIM    = new Color(130,120, 100);
    private static final Color C_HOVER  = new Color(220,160,  50);
    private static final Color C_ROW_ODD  = new Color(22, 18, 30);
    private static final Color C_ROW_EVEN = new Color(30, 24, 42);
    private static final Color C_SEL    = new Color(80,  50, 100);

    // ── Font ──────────────────────────────────────────────────────
    private static final Font F_TITLE  = new Font("Serif",      Font.BOLD,  20);
    private static final Font F_LABEL  = new Font("Monospaced", Font.BOLD,  12);
    private static final Font F_TABLE  = new Font("Monospaced", Font.PLAIN, 12);
    private static final Font F_BTN    = new Font("Monospaced", Font.BOLD,  12);
    private static final Font F_SMALL  = new Font("Monospaced", Font.PLAIN, 10);

    // Nama kolom tabel — urutan harus cocok dengan setTableData()
    private static final String[] COLUMNS = {"#", "ID", "Username", "Score", "Durasi Bermain"};

    // ── Komponen utama ────────────────────────────────────────────
    private JTable             table;
    private DefaultTableModel  tableModel;
    private JLabel             lblTotal;
    private JButton            btnDelete, btnUpdate, btnRefresh, btnBack;

    // ── Listener di-inject oleh LeaderboardController ────────────
    private ActionListener onDelete, onUpdate, onRefresh, onBack;

    // =============================================================
    //  CONSTRUCTOR
    // =============================================================

    public LeaderboardGUI() {
        initFrame();
        buildUI();
        pack();
        setLocationRelativeTo(null);
    }

    // =============================================================
    //  INISIALISASI
    // =============================================================

    private void initFrame() {
        setTitle("REALM OF FEAR  —  Leaderboard & Histori Skor");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);
        getContentPane().setBackground(C_BG);
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBackground(C_BG);
        root.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        root.setPreferredSize(new Dimension(780, 520));

        root.add(buildHeaderPanel(), BorderLayout.NORTH);
        root.add(buildTablePanel(),  BorderLayout.CENTER);
        root.add(buildButtonPanel(), BorderLayout.SOUTH);

        add(root);
    }

    // ── Header ────────────────────────────────────────────────────

    private JPanel buildHeaderPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(C_BG);
        p.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));

        JLabel title = new JLabel("⚔  LEADERBOARD  ⚔", SwingConstants.CENTER);
        title.setFont(F_TITLE);
        title.setForeground(C_GOLD);

        lblTotal = new JLabel("Total record: 0", SwingConstants.RIGHT);
        lblTotal.setFont(F_SMALL);
        lblTotal.setForeground(C_DIM);

        p.add(title,   BorderLayout.CENTER);
        p.add(lblTotal, BorderLayout.EAST);
        return p;
    }

    // ── Tabel ─────────────────────────────────────────────────────

    /**
     * Panel tabel JTable dengan DefaultTableModel.
     *
     * DefaultTableModel dipilih karena:
     * - Mendukung addRow() / removeRow() / setValueAt() secara dinamis
     * - Cocok untuk data yang datang dari database via DAO
     * - Mudah di-refresh tanpa membuat ulang komponen
     *
     * Kolom "ID" (index 1) disembunyikan dari tampilan tapi tetap ada
     * di model agar Controller bisa ambil ID saat baris dipilih.
     */
    private JPanel buildTablePanel() {
        // DefaultTableModel dengan kolom tidak bisa diedit langsung
        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false; // semua sel read-only, edit via tombol Update
            }
        };

        table = new JTable(tableModel);
        styleTable();

        // Sembunyikan kolom ID (index 1) — ada di model tapi tidak terlihat user
        table.getColumnModel().getColumn(1).setMinWidth(0);
        table.getColumnModel().getColumn(1).setMaxWidth(0);
        table.getColumnModel().getColumn(1).setWidth(0);

        // Atur lebar kolom yang terlihat
        table.getColumnModel().getColumn(0).setPreferredWidth(35);  // #
        table.getColumnModel().getColumn(2).setPreferredWidth(150); // Username
        table.getColumnModel().getColumn(3).setPreferredWidth(90);  // Score
        table.getColumnModel().getColumn(4).setPreferredWidth(160); // Waktu

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBackground(C_BG);
        scroll.getViewport().setBackground(C_BG);
        scroll.setBorder(BorderFactory.createLineBorder(C_BORDER, 1));

        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(C_BG);
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    /**
     * Styling tabel agar sesuai tema gelap Fear & Hunger.
     */
    private void styleTable() {
        table.setBackground(C_ROW_ODD);
        table.setForeground(C_TXT);
        table.setFont(F_TABLE);
        table.setRowHeight(26);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 2));
        table.setSelectionBackground(C_SEL);
        table.setSelectionForeground(Color.WHITE);
        table.setFillsViewportHeight(true);

        // Header tabel
        table.getTableHeader().setBackground(new Color(30, 20, 40));
        table.getTableHeader().setForeground(C_GOLD);
        table.getTableHeader().setFont(F_LABEL);
        table.getTableHeader().setReorderingAllowed(false);

        // Renderer untuk warna baris bergantian (zebra stripes)
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object val, boolean sel, boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, sel, focus, row, col);
                if (sel) {
                    c.setBackground(C_SEL);
                    c.setForeground(Color.WHITE);
                } else {
                    c.setBackground(row % 2 == 0 ? C_ROW_EVEN : C_ROW_ODD);
                    // Warna khusus untuk kolom Score (index 3)
                    c.setForeground(col == 3 ? C_GOLD : C_TXT);
                }
                ((JLabel) c).setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                ((JLabel) c).setHorizontalAlignment(
                    col == 0 || col == 3 ? SwingConstants.CENTER : SwingConstants.LEFT);
                return c;
            }
        });
    }

    // ── Tombol ────────────────────────────────────────────────────

    private JPanel buildButtonPanel() {
        btnDelete  = mkBtn("[ HAPUS ]",   C_RED);
        btnUpdate  = mkBtn("[ EDIT SKOR ]", new Color(50, 80, 140));
        btnRefresh = mkBtn("[ REFRESH ]", new Color(30, 80, 50));
        btnBack    = mkBtn("[ KEMBALI ]", new Color(60, 45, 20));

        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        p.setBackground(new Color(14, 10, 18));
        p.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, C_BORDER));
        p.add(btnDelete); p.add(btnUpdate); p.add(btnRefresh); p.add(btnBack);

        // Wire ke listener yang di-inject Controller
        btnDelete .addActionListener(e -> { if (onDelete  != null) onDelete .actionPerformed(e); });
        btnUpdate .addActionListener(e -> { if (onUpdate  != null) onUpdate .actionPerformed(e); });
        btnRefresh.addActionListener(e -> { if (onRefresh != null) onRefresh.actionPerformed(e); });
        btnBack   .addActionListener(e -> { if (onBack    != null) onBack   .actionPerformed(e); });
        return p;
    }

    // =============================================================
    //  PUBLIC API — dipanggil oleh LeaderboardController
    // =============================================================

    /**
     * Mengisi ulang tabel dengan data baru dari database.
     * Menghapus semua baris lama terlebih dahulu, lalu tambah baru.
     *
     * @param data Array 2D: tiap baris = {nomor, id, username, score, playTime}
     */
    public void setTableData(Object[][] data) {
        // Hapus semua baris lama
        tableModel.setRowCount(0);

        // Tambahkan baris baru
        for (Object[] row : data) {
            tableModel.addRow(row);
        }

        lblTotal.setText("Total record: " + data.length);
    }

    /**
     * Mengembalikan index baris yang sedang dipilih di tabel.
     * @return index baris (0-based), atau -1 jika tidak ada yang dipilih
     */
    public int getSelectedRow() {
        return table.getSelectedRow();
    }

    /**
     * Mengambil nilai ID dari baris yang dipilih (kolom ID tersembunyi).
     * @return ID record, atau -1 jika tidak ada baris dipilih
     */
    public int getSelectedId() {
        int row = table.getSelectedRow();
        if (row < 0) return -1;
        Object val = tableModel.getValueAt(row, 1); // kolom 1 = ID (tersembunyi)
        return val != null ? (int) val : -1;
    }

    /**
     * Menampilkan dialog input untuk mengubah skor.
     * @param currentScore Skor saat ini (ditampilkan sebagai placeholder)
     * @return Skor baru yang diinput, atau -1 jika dibatalkan/invalid
     */
    public int promptNewScore(int currentScore) {
        String input = JOptionPane.showInputDialog(
            this,
            "Masukkan skor baru (skor saat ini: " + currentScore + "):",
            "Edit Skor",
            JOptionPane.QUESTION_MESSAGE
        );
        if (input == null || input.isBlank()) return -1;
        try {
            int val = Integer.parseInt(input.trim());
            return val >= 0 ? val : -1;
        } catch (NumberFormatException e) {
            showError("Input tidak valid. Masukkan angka.");
            return -1;
        }
    }

    /**
     * Menampilkan dialog konfirmasi sebelum menghapus.
     * @param username Username pemilik record
     * @param score    Skor record yang akan dihapus
     * @return true jika user mengkonfirmasi
     */
    public boolean confirmDelete(String username, int score) {
        return JOptionPane.showConfirmDialog(
            this,
            "Hapus record milik " + username + " (Skor: " + score + ")?\n"
            + "Tindakan ini tidak bisa dibatalkan.",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        ) == JOptionPane.YES_OPTION;
    }

    public void showInfo (String msg) { JOptionPane.showMessageDialog(this, msg, "Info",  JOptionPane.INFORMATION_MESSAGE); }
    public void showError(String msg) { JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE); }

    // ── Setter listener ───────────────────────────────────────────
    public void setOnDelete (ActionListener al) { onDelete  = al; }
    public void setOnUpdate (ActionListener al) { onUpdate  = al; }
    public void setOnRefresh(ActionListener al) { onRefresh = al; }
    public void setOnBack   (ActionListener al) { onBack    = al; }

    // ── Helper ────────────────────────────────────────────────────
    private JButton mkBtn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg); b.setForeground(C_TXT); b.setFont(F_BTN);
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(145, 36));
        b.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { b.setForeground(C_HOVER); }
            @Override public void mouseExited (MouseEvent e) { b.setForeground(C_TXT); }
        });
        return b;
    }
}
