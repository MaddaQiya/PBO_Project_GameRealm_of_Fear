package rpggame.util;

import java.util.ArrayList;
import java.util.List;

/**
 * ================================================================
 *  Class: CutsceneManager  (Util Layer)
 *  SOLID SRP: menyimpan dan menyediakan urutan frame cutscene ending.
 *
 *  Cara pakai:
 *    List<CutsceneManager.Frame> seq = CutsceneManager.getEnding(ENDING_KHORN);
 *    view.startCutscene(seq, () -> view.showLoginPanel());
 *
 *  Untuk menambah ending baru:
 *    1. Tambah konstanta ENDING_XXX
 *    2. Tambah case di getEnding()
 *    3. Buat method buildEndingXxx()
 * ================================================================
 */
public class CutsceneManager {

    private static final String A = "assets/";

    public static final int ENDING_KHORN     = 1;
    public static final int ENDING_BEELZEBUB = 2;
    public static final int ENDING_LUCIFER   = 3;
    public static final int ENDING_SLOTH     = 4;

    // ─────────────────────────────────────────────────────────────
    //  Frame — satu layar cutscene
    // ─────────────────────────────────────────────────────────────

    /**
     * Satu layar dalam sequence cutscene.
     * imagePath = null  → layar hitam
     * sfxPath   = null  → tidak ada suara
     */
    public static class Frame {
        public final String imagePath;
        public final String text;
        public final String sfxPath;

        public Frame(String imagePath, String text, String sfxPath) {
            this.imagePath = imagePath;
            this.text      = text;
            this.sfxPath   = sfxPath;
        }

        public Frame(String imagePath, String text) { this(imagePath, text, null); }
    }

    // ─────────────────────────────────────────────────────────────
    //  ENTRY POINT
    // ─────────────────────────────────────────────────────────────

    public static List<Frame> getEnding(int endingId) {
        return switch (endingId) {
            case ENDING_KHORN     -> buildEndingKhorn();
            case ENDING_BEELZEBUB -> buildEndingBeelzebub();
            case ENDING_LUCIFER   -> buildEndingLucifer();
            default               -> buildEndingSloth();
        };
    }

    // ─────────────────────────────────────────────────────────────
    //  ENDING 1 — KHORN (Wrath)  [IMPLEMENTASI LENGKAP]
    //
    //  Seq 0 : Gambar Relic_of_Khorn.png (notifikasi relic)
    //  Seq 1 : Hitam — relic menembus tubuh
    //  Seq 2 : ED_Khorn_F1 — transformasi fisik
    //  Seq 3 : ED_Khorn_F2 — keputusasaan
    //  Seq 4 : Hitam — kesadaran memudar
    //  Seq 5 : ED_Khorn_F3 — wujud sempurna
    //  Seq 6 : ED_Khorn_F4 — singgasana (TERAKHIR)
    // ─────────────────────────────────────────────────────────────

    private static List<Frame> buildEndingKhorn() {
        List<Frame> seq = new ArrayList<>();

        // Seq 0 — Relic muncul + teks reaksi
        seq.add(new Frame(
            A + "Relic_of_Khorn.png",
            "Pecahan yang kamu kumpulkan bereaksi terhadap The Primordial Blood...\n" +
            "Kamu mendapatkan Relic of Khorn, The Wrath!",
            A + "ED_Khorn_sfx.wav"
        ));

        // Seq 1 — Layar hitam
        seq.add(new Frame(
            null,
            "Tiba-tiba relic itu menembus zirahmu dan menyatu dengan dagingmu.\n" +
            "Kamu merasakan rasa sakit yang tak tertahankan membakar setiap urat nadimu..."
        ));

        // Seq 2 — ED_Khorn_F1
        seq.add(new Frame(
            A + "ED_Khorn_F1.png",
            "Darah mendidih dan duri kuningan kuno menembus tubuhmu secara paksa.\n" +
            "Tubuh manusiamu hancur, tak mampu menahan kekuatan kuno yang memaksa masuk.",
            A + "ED_Khorn_sfx.wav"
        ));

        // Seq 3 — ED_Khorn_F2
        seq.add(new Frame(
            A + "ED_Khorn_F2.png",
            "Kamu menjerit dalam keputusasaan yang absolut.\n" +
            "Pikiranmu terkoyak, kemanusiaanmu meleleh dan hangus,\n" +
            "digantikan oleh amarah murni yang membutakan.",
            A + "ED_F2_sfx.wav"
        ));

        // Seq 4 — Layar hitam
        seq.add(new Frame(
            null,
            "Kamu layak.\n" +
            "Khorn, Dewa Kemarahan, telah memilihmu sebagai wadah fisiknya di dunia ini.\n" +
            "Kesadaran manusiamu perlahan memudar... dan mati."
        ));

        // Seq 5 — ED_Khorn_F3
        seq.add(new Frame(
            A + "ED_Khorn_F3.png",
            "Wujud sempurna telah lahir.\n" +
            "Sang Dewa Baru kini mengambil alih, berjalan di atas tanah\n" +
            "dengan amarah yang siap membakar dunia.",
            A + "ED_Khorn_sfx.wav"
        ));

        // Seq 6 — ED_Khorn_F4 (TERAKHIR → tombol "Back to Title Screen")
        seq.add(new Frame(
            A + "ED_Khorn_F4.png",
            "Setelah kematian The Old God, singgasana alam itu pun kosong.\n" +
            "Kini, entitas itu mendudukinya sebagai Penguasa Baru.\n" +
            "Alam yang tak diketahui, Alam yang Ditakuti...\n\n" +
            "Welcome to the Realm of Fear.",
            A + "ED_F4_sfx.wav"
        ));

        return seq;
    }

    // ─────────────────────────────────────────────────────────────
    //  ENDING 2 — BEELZEBUB (Gluttony)
    //
    //  Seq 0 : Gambar Relic_of_Beelzebub.png (notifikasi relic)
    //  Seq 1–5 : TODO — isi narasi dan gambar
    //  Seq 6 : ED_Beelzebub_F4 (TERAKHIR)
    // ─────────────────────────────────────────────────────────────

    private static List<Frame> buildEndingBeelzebub() {
        List<Frame> seq = new ArrayList<>();

        // Seq 0 — Relic muncul
        seq.add(new Frame(
            A + "Relic_of_Beelzebub.png",
            "Pecahan yang kamu kumpulkan bereaksi terhadap The Primordial Blood...\n" +
            "Kamu mendapatkan Relic of Beelzebub, The Gluttony!",
            A + "ED_Beelzebub_sfx.wav"
        ));

        // TODO: Seq 1 — Layar hitam
        seq.add(new Frame(
            null,
            "Tiba-tiba relic itu menembus zirahmu dan menyatu dengan dagingmu.\n" +
            "Kamu merasakan rasa sakit yang tak tertahankan, tubuhmu di gerogoti dari dalam."
        ));

        // TODO: Seq 2 — ED_Beelzebub_F1
        seq.add(new Frame(
            A + "ED_Beelzebub_F1.png",
            "Darah meleleh dan kaki kaki serangga keluar dari tubuhmu secara paksa.\n" +
            "Tubuh manusiamu hancur, tak mampu menahan kekuatan kuno yang memaksa masuk.",            
            A + "ED_Beelzebub_sfx.wav"
        ));

        // TODO: Seq 3 — ED_Beelzebub_F2
        seq.add(new Frame(
            A + "ED_Beelzebub_F2.png",
            "Kamu menjerit dalam keputusasaan yang absolut.\n" +
            "Pikiranmu terkoyak, kemanusiaanmu dimakan habis,\n" +
            "digantikan oleh rasa lapar yang kekal.",
            A + "ED_F2_sfx.wav"
        ));

        // TODO: Seq 4 — Layar hitam
        seq.add(new Frame(
            null,
            "Kamu layak.\n" +
            "Beelzebub, Dewa Kerakusan, telah memilihmu sebagai wadah fisiknya di dunia ini.\n" +
            "Kesadaran manusiamu perlahan memudar... dan mati."
        ));

        // TODO: Seq 5 — ED_Beelzebub_F3
        seq.add(new Frame(
            A + "ED_Beelzebub_F3.png",
            "Wujud sempurna telah lahir.\n" +
            "Sang Dewa Baru kini mengambil alih, berjalan di atas tanah\n" +
            "dengan rasa laparnya yang siap menelan dunia.",
            A + "ED_Beelzebub_sfx.wav"
        ));

        // Seq 6 — ED_Beelzebub_F4 (TERAKHIR)
        seq.add(new Frame(
            A + "ED_Beelzebub_F4.png",
            "Setelah kematian The Old God, singgasana alam itu pun kosong.\n" +
            "Kini, entitas itu mendudukinya sebagai Penguasa Baru.\n" +
            "Alam yang tak diketahui, Alam yang Ditakuti...\n\n" +
            "Welcome to the Realm of Fear.",
            A + "ED_F4_sfx.wav"
        ));

        return seq;
    }

    // ─────────────────────────────────────────────────────────────
    //  ENDING 3 — LUCIFER (Pride)
    //
    //  Seq 0 : Gambar Relic_of_Lucifer.png (notifikasi relic)
    //  Seq 1–5 : TODO — isi narasi dan gambar
    //  Seq 6 : ED_Lucifer_F4 (TERAKHIR)
    // ─────────────────────────────────────────────────────────────

    private static List<Frame> buildEndingLucifer() {
        List<Frame> seq = new ArrayList<>();

        // Seq 0 — Relic muncul
        seq.add(new Frame(
            A + "Relic_of_Lucifer.png",
            "Pecahan yang kamu kumpulkan bereaksi terhadap The Primordial Blood...\n" +
            "Kamu mendapatkan Relic of Lucifer, The Pride!",
            A + "ED_Lucifer_sfx.wav"
        ));

        // TODO: Seq 1 — Layar hitam
        seq.add(new Frame(
            null,
            "Tiba-tiba relic itu menembus zirahmu dan menyatu dengan dagingmu.\n" +
            "Kamu merasakan rasa sakit yang tak tertahankan, tubuhmu di akan dilahirkan."
        ));

        // TODO: Seq 2 — ED_Lucifer_F1
        seq.add(new Frame(
            A + "ED_Lucifer_F1.png",
            "Darahmu menghitam dan 3 pasang sayap mengoyak punggungmu memaksa keluar.\n" +
            "Pikiranmu hancur, tak mampu menahan kekuatan kuno yang memaksa masuk.",
            A + "ED_Lucifer_sfx.wav"
        ));

        // TODO: Seq 3 — ED_Lucifer_F2
        seq.add(new Frame(
            A + "ED_Lucifer_F2.png",
            "Kamu menjerit dalam keputusasaan yang absolut.\n" +
            "Pikiranmu terkoyak, masa kini dan masa depan sudah tiada arti,kamu bukan lagi manusia, \n" +
            "melainkan sebuah wadah untuk menerima keagungan-Nya.",
            A + "ED_F2_sfx.wav"
        ));

        // TODO: Seq 4 — Layar hitam
        seq.add(new Frame(
            null,
            "Kamu layak.\n" +
            "Lucifer, Dewa Kesombongan, telah memilihmu sebagai wadah fisiknya di dunia ini.\n" +
            "Kesadaran manusiamu perlahan memudar... dan mati."
        ));

        // TODO: Seq 5 — ED_Lucifer_F3
        seq.add(new Frame(
            A + "ED_Lucifer_F3.png",
            "Wujud sempurna telah lahir.\n" +
            "Sang Dewa Baru kini mengambil alih, berjalan di atas tanah\n" +
            "merasa tiada yang berada di atasnya di dunia ini.",
            A + "ED_Lucifer_sfx.wav"
        ));

        // Seq 6 — ED_Lucifer_F4 (TERAKHIR)
        seq.add(new Frame(
            A + "ED_Lucifer_F4.png",
            "Setelah kematian The Old God, singgasana alam itu pun kosong.\n" +
            "Kini, entitas itu mendudukinya sebagai Penguasa Baru.\n" +
            "Alam yang tak diketahui, Alam yang Ditakuti...\n\n" +
            "Welcome to the Realm of Fear.",
            A + "ED_F4_sfx.wav"
        ));

        return seq;
    }

    // ─────────────────────────────────────────────────────────────
    //  ENDING 4 — SLOTH (Default)
    //
    //  Seq 0–5 : TODO — isi narasi dan gambar
    //  Seq terakhir: abyssalgalmation_background (TERAKHIR)
    // ─────────────────────────────────────────────────────────────

    private static List<Frame> buildEndingSloth() {
        List<Frame> seq = new ArrayList<>();

        // Seq 0 — Layar hitam
        seq.add(new Frame(
            null,
            "The Primordial Blood mengalir ke dalam dirimu...\n" +
            "Namun tidak ada relic yang cukup kuat untuk menampungnya."
        ));

        // Seq 1
        seq.add(new Frame(
            A + "ED_AG_F1.png",
            "Darah Primordial memicu mutasi.\n" +
            "Pikiranmu terpengaruh jutaan nyawa." +
            A + "ED_F2_sfx.wav"
        ));


        // Seq terakhir
        seq.add(new Frame(
            A + "ED_AG_F2.png",
            "Tubuhmu hancur dan melahirkan kembali Abyssal Galmation:\n" +
            "God of Sloth, yang kembali tertidur di tahtanya.\n\n" +
            "Welcome to the Realm of Fear.",
            A + "ED_F4_sfx.wav"
        ));

        return seq;
    }
}
