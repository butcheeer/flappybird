package kz.iitu.flappybird.flappybird;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.Objects;

public class AssetPainter {

    // --- Картинки ---
    private static Image birdImage;
    private static Image pipeTopImage;
    private static Image pipeBottomImage;
    private static Image cloudsImage;

    // --- Шрифт (VT323) ---
    public static Font pixelFontSmall;
    public static Font pixelFontMedium;
    public static Font pixelFontLarge;

    // --- Блок инициализации ---
    static {
        try {
            // 1. Загрузка картинок
            // Убедись, что файлы bird_sprite.png и clouds.png лежат в папке resources
            try {
                birdImage = new Image(Objects.requireNonNull(AssetPainter.class.getResourceAsStream("/bird_sprite.png")));
                cloudsImage = new Image(Objects.requireNonNull(AssetPainter.class.getResourceAsStream("/clouds.png")));
            } catch (NullPointerException e) {
                System.out.println("Внимание: Картинки птицы или облаков не найдены. Будут использованы квадраты.");
            }

            // Трубы (заглушка)
            try {
                pipeTopImage = new Image(Objects.requireNonNull(AssetPainter.class.getResourceAsStream("/pipe.png")));
                pipeBottomImage = pipeTopImage;
            } catch (Exception e) {
                // Игнорируем, будем рисовать кодом
            }

            // 2. Загрузка шрифта VT323
            // Файл должен называться VT323.ttf и лежать в resources
            try {
                String fontPath = Objects.requireNonNull(AssetPainter.class.getResource("/VT323.ttf")).toExternalForm();

                // Размер 10 при загрузке не важен, мы переопределим его ниже
                Font baseFont = Font.loadFont(fontPath, 10);

                if (baseFont != null) {
                    // VT323 немного узкий, поэтому делаем размеры побольше
                    pixelFontSmall = Font.font(baseFont.getFamily(), 28);  // Для кнопок и мелкого текста
                    pixelFontMedium = Font.font(baseFont.getFamily(), 45); // Для очков
                    pixelFontLarge = Font.font(baseFont.getFamily(), 75);  // Для заголовков (Flappy Almaty)
                    System.out.println("Шрифт VT323 успешно загружен!");
                } else {
                    throw new NullPointerException("Font loaded as null");
                }
            } catch (Exception e) {
                System.err.println("НЕ УДАЛОСЬ ЗАГРУЗИТЬ VT323.ttf! Использую стандартный шрифт.");
                System.err.println("Проверь, что файл VT323.ttf лежит в папке resources.");
                // Запасной вариант
                pixelFontSmall = Font.font("Courier New", FontWeight.BOLD, 22);
                pixelFontMedium = Font.font("Courier New", FontWeight.BOLD, 35);
                pixelFontLarge = Font.font("Courier New", FontWeight.BOLD, 60);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // --- ПТИЦА (ИСПРАВЛЕННЫЙ МЕТОД) ---
    public static void drawCoolBird(GraphicsContext gc, int frame) {
        if (birdImage != null) {
            // ВАЖНО: Жестко задаем маленький размер (34x24 пикселя)
            double targetWidth = 120;
            double targetHeight = 80;

            // Рисуем птицу сжатой до этих размеров
            // Смещение (-targetWidth / 2) нужно, чтобы птица крутилась вокруг своего центра
            gc.drawImage(birdImage, -targetWidth / 2, -targetHeight / 2, targetWidth, targetHeight);
        } else {
            // Запасной вариант (Желтый квадрат), если картинка не загрузилась
            gc.setFill(Color.ORANGE);
            gc.fillRect(-17, -12, 34, 24);
            gc.setStroke(Color.BLACK);
            gc.setLineWidth(2);
            gc.strokeRect(-17, -12, 34, 24);
        }
    }

    // --- ТРУБЫ ---
    public static void drawStylizedPipe(GraphicsContext gc, double x, double y, double w, double h, boolean isTop) {
        if (pipeTopImage != null) {
            Image pipeImg = isTop ? pipeTopImage : pipeBottomImage;
            gc.drawImage(pipeImg, x, y, w, h);
        } else {
            // Процедурная труба (если нет картинки)
            // Используем цвета из оригинального Flappy Bird
            Color colorLight = Color.web("#73bf2e");
            Color colorDark = Color.web("#558022"); // Тень
            Color border = Color.web("#2e2e2e"); // Почти черный для обводки

            // Основное тело
            gc.setFill(colorLight);
            gc.fillRect(x, y, w, h);
            gc.setStroke(border);
            gc.setLineWidth(3);
            gc.strokeRect(x, y, w, h);

            // Блики (пиксельный стиль)
            gc.setFill(Color.web("#9ce659")); // Светлый блик
            gc.fillRect(x + 5, y, 4, h);
            gc.fillRect(x + 12, y, 2, h);

            // Оголовок трубы
            double capH = 26;
            double capY = isTop ? y + h - capH : y;

            gc.setFill(colorLight);
            gc.fillRect(x - 4, capY, w + 8, capH);
            gc.setStroke(border);
            gc.strokeRect(x - 4, capY, w + 8, capH);

            // Блики на оголовке
            gc.setFill(Color.web("#9ce659"));
            gc.fillRect(x + 1, capY, 4, capH);
            gc.fillRect(x + 8, capY, 2, capH);
        }
    }

    // --- ЗЕМЛЯ ---
    public static void drawMovingGround(GraphicsContext gc, double offset) {
        double y = Constants.HEIGHT - Constants.GROUND_HEIGHT;

        // Верхняя кромка травы
        gc.setFill(Color.web("#73bf2e"));
        gc.fillRect(0, y, Constants.WIDTH, 14);
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(3);
        gc.strokeLine(0, y, Constants.WIDTH, y);
        gc.strokeLine(0, y + 14, Constants.WIDTH, y + 14);

        // Светлая трава (узор)
        gc.setFill(Color.web("#9ce659"));
        for (int i = 0; i < Constants.WIDTH; i += 20) {
            gc.fillRect(i + (offset % 20), y + 2, 10, 10); // Квадратики травы
        }

        // Грунт (песочный)
        gc.setFill(Color.web("#ded895"));
        gc.fillRect(0, y + 14, Constants.WIDTH, Constants.GROUND_HEIGHT - 14);

        // Узор на грунте
        gc.setFill(Color.web("#cbb968"));
        for (double i = offset - 20; i < Constants.WIDTH; i += 20) {
            // Пиксельные диагональные полоски
            gc.fillRect(i, y + 20, 4, 4);
            gc.fillRect(i + 4, y + 24, 4, 4);
            gc.fillRect(i + 8, y + 28, 4, 4);
        }
    }

    // Getter для облаков
    public static Image getCloudsImage() {
        return cloudsImage;
    }

    // Заглушки для старого кода
    public static void drawAlmatySkyline(GraphicsContext gc) {}
    public static void drawMountains(GraphicsContext gc) {}
}