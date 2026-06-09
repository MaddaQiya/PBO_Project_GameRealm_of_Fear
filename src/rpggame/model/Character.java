package rpggame.model;

/**
 * ================================================================
 *  Abstract Class: Character  (Model Layer)
 *  Implementasi: ABSTRACTION + ENCAPSULATION
 *
 *  ABSTRACTION: Dideklarasikan abstract sehingga tidak bisa
 *  diinstansiasi langsung. Method attack() dideklarasikan abstract,
 *  memaksa setiap subclass mendefinisikan logika serangannya sendiri.
 *
 *  ENCAPSULATION: Atribut name dan health private. Subclass
 *  mengakses melalui getter/setter yang diwarisi.
 *
 *  SOLID — Open/Closed Principle (OCP):
 *  Class ini terbuka untuk ekstensi (tambah subclass baru)
 *  tapi tertutup untuk modifikasi (tidak perlu diubah jika
 *  ada tipe karakter baru).
 * ================================================================
 */
public abstract class Character {

    // ENCAPSULATION: private — hanya bisa diakses via getter/setter
    private String name;
    private int    health;

    public static final int MAX_HEALTH = 100;

    /**
     * Constructor base yang dipanggil subclass via super().
     */
    public Character(String name, int health) {
        this.name   = name;
        this.health = Math.max(0, Math.min(health, 999)); // clamp 0–999
    }

    // ── Getter & Setter (ENCAPSULATION) ──────────────────────────

    public String getName()  { return name; }
    public int    getHealth(){ return health; }

    public void setName(String name) {
        if (name != null && !name.isBlank()) this.name = name;
    }

    /**
     * Setter health dengan validasi batas bawah (0) dan atas (MAX_HEALTH).
     * Mencegah health bernilai negatif atau melebihi batas maksimum.
     */
    public void setHealth(int health) {
        this.health = Math.max(0, Math.min(health, MAX_HEALTH));
    }

    /**
     * Memeriksa apakah karakter sudah mati (health habis).
     * @return true jika health <= 0
     */
    public boolean isDead() { return health <= 0; }

    /**
     * ABSTRACTION — Abstract Method:
     * Setiap subclass WAJIB mengimplementasikan logika serangannya.
     * Return String adalah narasi serangan untuk ditampilkan di log.
     *
     * @param target Karakter yang menjadi target serangan
     * @return Narasi serangan sebagai String
     */
    public abstract String attack(Character target);
}
