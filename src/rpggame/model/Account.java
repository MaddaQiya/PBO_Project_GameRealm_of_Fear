package rpggame.model;

/**
 * ================================================================
 *  Class: Account  (Model Layer)
 *  Implementasi: ENCAPSULATION
 *
 *  SOLID — Single Responsibility Principle (SRP):
 *  Class ini hanya menyimpan data akun pengguna. Validasi
 *  dan logika bisnis ada di Controller, bukan di sini.
 *
 *  ENCAPSULATION: Semua atribut private, akses dikontrol
 *  melalui getter dan setter publik.
 * ================================================================
 */
public class Account {

    // ENCAPSULATION: atribut private — tidak bisa diakses langsung
    private String username;
    private String password;
    private int    highScore;  // Skor tertinggi yang tersimpan di DB

    /**
     * Constructor lengkap — digunakan saat memuat data dari database.
     */
    public Account(String username, String password, int highScore) {
        this.username  = username;
        this.password  = password;
        this.highScore = highScore;
    }

    /**
     * Constructor ringkas — digunakan saat registrasi akun baru.
     * High score diset ke 0 sebagai nilai awal.
     */
    public Account(String username, String password) {
        this(username, password, 0);
    }

    // ── Getter & Setter (ENCAPSULATION) ──────────────────────────

    public String getUsername()  { return username; }
    public String getPassword()  { return password; }
    public int    getHighScore() { return highScore; }

    public void setHighScore(int highScore) {
        if (highScore >= 0) this.highScore = highScore;
    }

    /**
     * Memverifikasi kredensial login.
     * Membandingkan input dengan data yang tersimpan di objek ini.
     *
     * @param inputUser Username yang diinput
     * @param inputPass Password yang diinput
     * @return true jika keduanya cocok
     */
    public boolean verifyLogin(String inputUser, String inputPass) {
        return this.username.equals(inputUser) && this.password.equals(inputPass);
    }

    @Override
    public String toString() {
        return "Account{username='" + username + "', highScore=" + highScore + "}";
    }
}
