package rpggame.model;

/**
 * ================================================================
 *  Class: ScoreRecord  (Model Layer)
 *  ENCAPSULATION: semua atribut private + getter/setter
 *
 *  Perubahan v2:
 *  - playTime diganti duration (long, dalam detik)
 *    → menyimpan DURASI sesi bermain, bukan timestamp absolut
 *  - Format tampil: "X menit Y detik" atau "< 1 menit"
 * ================================================================
 */
public class ScoreRecord {

    // ENCAPSULATION: atribut private
    private int    id;
    private String username;
    private int    score;
    private long   durationSeconds; // durasi sesi dalam detik

    /**
     * Constructor lengkap — dipakai saat membaca dari database.
     */
    public ScoreRecord(int id, String username, int score, long durationSeconds) {
        this.id              = id;
        this.username        = username;
        this.score           = score;
        this.durationSeconds = Math.max(0, durationSeconds);
    }

    /**
     * Constructor ringkas — dipakai saat menyimpan sesi baru.
     */
    public ScoreRecord(String username, int score, long durationSeconds) {
        this(0, username, score, durationSeconds);
    }

    // ── Getter & Setter ───────────────────────────────────────────

    public int    getId()              { return id; }
    public String getUsername()        { return username; }
    public int    getScore()           { return score; }
    public long   getDurationSeconds() { return durationSeconds; }

    public void setId(int id)                     { this.id = id; }
    public void setScore(int score)               { if (score >= 0) this.score = score; }
    public void setUsername(String u)             { if (u != null && !u.isBlank()) username = u; }
    public void setDurationSeconds(long d)        { if (d >= 0) durationSeconds = d; }

    /**
     * Format durasi untuk ditampilkan di JTable.
     * Contoh: "3 mnt 45 dtk", "45 dtk", "< 1 dtk"
     */
    public String getDurationFormatted() {
        if (durationSeconds <= 0) return "< 1 dtk";
        long menit = durationSeconds / 60;
        long detik = durationSeconds % 60;
        if (menit > 0 && detik > 0) return menit + " mnt " + detik + " dtk";
        if (menit > 0)              return menit + " mnt";
        return detik + " dtk";
    }

    @Override
    public String toString() {
        return "ScoreRecord{id=" + id + ", user='" + username
             + "', score=" + score + ", durasi=" + getDurationFormatted() + "}";
    }
}
