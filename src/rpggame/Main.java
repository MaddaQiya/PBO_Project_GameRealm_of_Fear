package rpggame;

import rpggame.controller.GameController;
import rpggame.view.GameGUI;

/**
 * ================================================================
 *  Class: Main  —  Entry Point Aplikasi
 *
 *  Satu-satunya tugas class ini: membuat View dan Controller,
 *  lalu menyerahkan kendali ke Controller.
 *
 *  Di NetBeans: klik kanan Main.java → Run File
 *  Atau set sebagai Main Class di Project Properties.
 * ================================================================
 */
public class Main {

    public static void main(String[] args) {
        // Gunakan system look-and-feel untuk tampilan lebih native
        try {
            javax.swing.UIManager.setLookAndFeel(
                javax.swing.UIManager.getSystemLookAndFeelClassName()
            );
        } catch (Exception ignored) {}

        // Semua operasi Swing harus berjalan di Event Dispatch Thread (EDT)
        javax.swing.SwingUtilities.invokeLater(() -> {
            GameGUI        view       = new GameGUI();
            GameController controller = new GameController(view);
            view.setVisible(true);
        });
    }
}
