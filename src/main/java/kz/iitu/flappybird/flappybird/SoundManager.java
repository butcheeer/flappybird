package kz.iitu.flappybird.flappybird;

import javafx.scene.media.AudioClip;
import java.net.URL;

public class SoundManager {

    private static AudioClip flapSound;
    private static AudioClip scoreSound;
    private static AudioClip hitSound;
    private static AudioClip dieSound;

    static {
        System.out.println("--- ЗАГРУЗКА ЗВУКОВ ---");
        // Пытаемся загрузить каждый звук (ищет и wav, и mp3)
        flapSound = tryLoad("flap");
        scoreSound = tryLoad("point");
        hitSound = tryLoad("hit");
        dieSound = tryLoad("die");
        System.out.println("-----------------------");
    }

    // Умный загрузчик: проверяет .wav, потом .mp3
    private static AudioClip tryLoad(String baseName) {
        // 1. Пробуем WAV
        String pathWav = "/" + baseName + ".wav";
        URL url = SoundManager.class.getResource(pathWav);

        // 2. Если не нашли, пробуем MP3
        if (url == null) {
            String pathMp3 = "/" + baseName + ".mp3";
            url = SoundManager.class.getResource(pathMp3);
            if (url != null) {
                System.out.println("[OK] Звук найден (MP3): " + pathMp3);
            }
        } else {
            System.out.println("[OK] Звук найден (WAV): " + pathWav);
        }

        // 3. Загружаем или ругаемся
        if (url != null) {
            try {
                return new AudioClip(url.toExternalForm());
            } catch (Exception e) {
                System.err.println("[ОШИБКА] Не удалось открыть файл: " + url);
                e.printStackTrace();
            }
        } else {
            System.err.println("[ОШИБКА] Файл не найден ни как .wav, ни как .mp3: " + baseName);
        }
        return null;
    }

    public static void playFlap() {
        if (flapSound != null) flapSound.play();
    }

    public static void playScore() {
        if (scoreSound != null) scoreSound.play();
    }

    public static void playHit() {
        if (hitSound != null) hitSound.play();
    }

    public static void playDie() {
        if (dieSound != null) dieSound.play();
    }
}