package kz.iitu.flappybird.flappybird;

import java.io.*;

public class ScoreManager {
    private static final String FILE_NAME = "highscore.txt";

    // Метод для чтения лучшего счета из файла
    public static int loadHighScore() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return 0; // Если файла нет, значит рекорд 0
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine();
            if (line != null) {
                return Integer.parseInt(line);
            }
        } catch (IOException | NumberFormatException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // Метод для сохранения нового рекорда
    public static void saveHighScore(int score) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME))) {
            writer.write(String.valueOf(score));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}