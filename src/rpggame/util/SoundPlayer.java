package rpggame.util;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;

/**
 * ================================================================
 *  Class: SoundPlayer  (Util Layer)
 *  SOLID SRP: satu-satunya tanggung jawab = manajemen audio
 *
 *  Fix v3:
 *  - Auto-konversi format 24-bit / 96kHz → 16-bit 44100 Hz
 *    agar semua WAV yang diekspor dari DAW bisa diputar oleh
 *    javax.sound.sampled (Java hanya support PCM 8/16-bit natively)
 *  - BGM looping dengan stop/replace
 *  - SFX one-shot asinkron
 * ================================================================
 */
public class SoundPlayer {

    private static Clip currentBGM = null;

    private SoundPlayer() {}

    // ─────────────────────────────────────────────────────────────
    //  KONVERSI FORMAT
    //  Java Clip hanya support PCM 8-bit atau 16-bit.
    //  File 24-bit (seperti cknight_attack.wav) perlu di-resample
    //  ke 16-bit signed sebelum dibuka.
    // ─────────────────────────────────────────────────────────────

    /**
     * Mengubah AudioInputStream ke format yang didukung Java Clip:
     * PCM_SIGNED, 44100 Hz, 16-bit, stereo, little-endian.
     *
     * Jika format sudah 16-bit, stream dikembalikan apa adanya.
     */
    private static AudioInputStream toPlayable(AudioInputStream raw) {
        AudioFormat src = raw.getFormat();

        // Sudah 16-bit atau 8-bit → langsung pakai
        if (src.getSampleSizeInBits() <= 16) return raw;

        // Konversi: 24-bit / 32-bit → 16-bit stereo 44100 Hz
        AudioFormat target = new AudioFormat(
            AudioFormat.Encoding.PCM_SIGNED,
            44100f,           // sample rate
            16,               // bits (dari 24 → 16)
            src.getChannels() > 1 ? 2 : 1,  // pertahankan mono/stereo
            src.getChannels() > 1 ? 4 : 2,  // frame size = channels × (bits/8)
            44100f,
            false             // little-endian
        );

        if (AudioSystem.isConversionSupported(target, src)) {
            System.out.println("[Audio] Konversi " + src.getSampleSizeInBits()
                + "-bit → 16-bit: " + src);
            return AudioSystem.getAudioInputStream(target, raw);
        }

        // Fallback: coba mono 16-bit jika stereo gagal
        AudioFormat fallback = new AudioFormat(
            AudioFormat.Encoding.PCM_SIGNED, 44100f, 16, 1, 2, 44100f, false);
        if (AudioSystem.isConversionSupported(fallback, src)) {
            System.out.println("[Audio] Konversi fallback mono 16-bit");
            return AudioSystem.getAudioInputStream(fallback, raw);
        }

        System.out.println("[Audio] Format tidak bisa dikonversi: " + src);
        return raw; // kembalikan apa adanya, mungkin gagal saat open
    }

    // ─────────────────────────────────────────────────────────────
    //  SFX — putar sekali
    // ─────────────────────────────────────────────────────────────

    public static void playSFX(String filepath) {
        Thread t = new Thread(() -> {
            File f = new File(filepath);
            if (!f.exists()) {
                System.out.println("[SFX] Tidak ditemukan: " + filepath);
                return;
            }
            try {
                AudioInputStream raw = AudioSystem.getAudioInputStream(f);
                AudioInputStream ais = toPlayable(raw);
                Clip clip = AudioSystem.getClip();
                clip.open(ais);
                clip.addLineListener(ev -> {
                    if (ev.getType() == LineEvent.Type.STOP) clip.close();
                });
                clip.start();
            } catch (UnsupportedAudioFileException | LineUnavailableException | IOException e) {
                System.out.println("[SFX] Gagal: " + filepath + " — " + e.getMessage());
            }
        }, "sfx-thread");
        t.setDaemon(true);
        t.start();
    }

    // ─────────────────────────────────────────────────────────────
    //  BGM — looping
    // ─────────────────────────────────────────────────────────────

    public static synchronized void playBGM(String filepath) {
        stopBGM();
        Thread t = new Thread(() -> {
            File f = new File(filepath);
            if (!f.exists()) {
                System.out.println("[BGM] Tidak ditemukan: " + filepath);
                return;
            }
            try {
                AudioInputStream raw = AudioSystem.getAudioInputStream(f);
                AudioInputStream ais = toPlayable(raw);
                Clip clip = AudioSystem.getClip();
                clip.open(ais);
                clip.loop(Clip.LOOP_CONTINUOUSLY);
                clip.start();
                synchronized (SoundPlayer.class) { currentBGM = clip; }
            } catch (UnsupportedAudioFileException | LineUnavailableException | IOException e) {
                System.out.println("[BGM] Gagal: " + filepath + " — " + e.getMessage());
            }
        }, "bgm-thread");
        t.setDaemon(true);
        t.start();
    }

    public static synchronized void stopBGM() {
        if (currentBGM != null && currentBGM.isRunning()) {
            currentBGM.stop();
            currentBGM.close();
        }
        currentBGM = null;
    }

    public static synchronized boolean isBGMPlaying() {
        return currentBGM != null && currentBGM.isRunning();
    }
}
