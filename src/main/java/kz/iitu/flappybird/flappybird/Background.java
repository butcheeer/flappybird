package kz.iitu.flappybird.flappybird;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;

public class Background {
    private double groundOffset = 0;
    private Image backgroundImage;
    private boolean isImageLoaded = false;

    public Background() {
        // Попытка загрузить картинку
        try {
            // Важно: путь начинается со слэша "/"
            var imageUrl = getClass().getResource("/almaty_background.png");

            if (imageUrl != null) {
                backgroundImage = new Image(imageUrl.toExternalForm());
                isImageLoaded = true;
                System.out.println("Картинка успешно загружена!");
            } else {
                System.err.println("ОШИБКА: Файл almaty_bg.png не найден в папке resources.");
                isImageLoaded = false;
            }
        } catch (Exception e) {
            System.err.println("Произошла ошибка при загрузке картинки:");
            e.printStackTrace();
            isImageLoaded = false;
        }
    }

    public void updateGround() {
        groundOffset += Constants.GAME_SPEED;
        if (groundOffset <= -24) groundOffset = 0;
    }

    public void updateClouds() {
        // Если картинка есть - облака двигать не нужно (они статичны на фото)
        // Если картинки нет - можно было бы двигать, но оставим пустым для простоты
    }

    public void draw(GraphicsContext gc) {
        if (isImageLoaded) {
            // ВАРИАНТ 1: Если картинка найдена -> Рисуем её
            gc.drawImage(backgroundImage, 0, 0, Constants.WIDTH, Constants.HEIGHT);
        } else {
            // ВАРИАНТ 2: Если картинки нет -> Рисуем старый фон кодом (чтобы игра работала)

            // Небо
            LinearGradient sky = new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                    new Stop(0.0, Color.web("#4facfe")),
                    new Stop(1.0, Color.web("#f0f2f0")));
            gc.setFill(sky);
            gc.fillRect(0, 0, Constants.WIDTH, Constants.HEIGHT);

            // Горы и город
            AssetPainter.drawMountains(gc);
            AssetPainter.drawAlmatySkyline(gc);
        }
    }

    public void drawGround(GraphicsContext gc) {
        // Земля рисуется всегда поверх фона
        AssetPainter.drawMovingGround(gc, groundOffset);
    }

    public void update() {
        // Двигаем землю
        groundOffset += Constants.GAME_SPEED;

        // Зацикливаем текстуру земли (сброс каждые 24 пикселя)
        if (groundOffset <= -24) {
            groundOffset = 0;
        }
    }
}