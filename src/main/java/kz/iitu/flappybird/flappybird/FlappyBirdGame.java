package kz.iitu.flappybird.flappybird;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.geometry.VPos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.*;
import javafx.scene.shape.ArcType;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * AlmatyFlappyBird - JavaFX Game
 * Тематика: Город Алматы (Горы, Есентай, Кок-Тобе).
 * Графика: Полностью векторная (JavaFX Canvas API), без PNG.
 */
public class FlappyBirdGame extends Application {

    // --- 1. Constants (Настройки физики и мира) ---
    public static class Constants {
        public static final int WIDTH = 480;   // Чуть шире оригинала для панорамы
        public static final int HEIGHT = 720;  // Выше для ощущения неба

        // Физика (настроена под "мягкий" геймплей)
        public static final double GRAVITY = 0.32;
        public static final double JUMP_STRENGTH = -7;
        public static final double MAX_FALL_SPEED = 9.0;
        public static final double GAME_SPEED = -3.2; // Скорость труб и земли

        // Трубы
        public static final double PIPE_WIDTH = 70;
        public static final double PIPE_GAP = 170; // Комфортное расстояние
        public static final double PIPE_SPAWN_DELAY = 110; // Частота появления

        // Размеры
        public static final double GROUND_HEIGHT = 112;
    }

    // --- 2. GameState ---
    public enum GameState {
        MENU, RUNNING, GAME_OVER
    }

    // --- Глобальные переменные ---
    private GraphicsContext gc;
    private GameLoop gameLoop;
    private GameState state = GameState.MENU;

    // Игровые объекты
    private Bird bird;
    private List<PipePair> pipes;
    private Background background;

    // Счет
    private int score = 0;
    private int highScore = 0;
    private long frames = 0;
    private double opacityAnim = 0; // Для анимации UI

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        Canvas canvas = new Canvas(Constants.WIDTH, Constants.HEIGHT);
        gc = canvas.getGraphicsContext2D();

        StackPane root = new StackPane(canvas);
        Scene scene = new Scene(root, Constants.WIDTH, Constants.HEIGHT);

        initGame();

        // Управление (Мышь + Пробел)
        scene.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY) handleInput();
        });
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.SPACE) handleInput();
        });

        stage.setTitle("Flappy Bird: Almaty Edition");
        stage.setResizable(false);
        stage.setScene(scene);
        stage.show();

        gameLoop = new GameLoop();
        gameLoop.start();
    }

    private void initGame() {
        bird = new Bird(Constants.WIDTH / 2.0 - 50, Constants.HEIGHT / 2.0);
        pipes = new ArrayList<>();
        background = new Background();
        score = 0;
        frames = 0;
        opacityAnim = 0;
    }

    private void handleInput() {
        switch (state) {
            case MENU:
                state = GameState.RUNNING;
                bird.jump();
                break;
            case RUNNING:
                bird.jump();
                break;
            case GAME_OVER:
                // Небольшая задержка перед рестартом, чтобы случайно не нажать
                if (opacityAnim >= 1.0) {
                    state = GameState.MENU;
                    initGame();
                }
                break;
        }
    }

    // --- 3. Game Loop ---
    private class GameLoop extends AnimationTimer {
        @Override
        public void handle(long now) {
            update();
            render();
        }
    }

    private void update() {
        // Анимация фона работает всегда (параллакс облаков)
        background.updateClouds();

        if (state == GameState.RUNNING) {
            frames++;
            background.updateGround();
            bird.update();

            // Генерация труб
            if (frames % Constants.PIPE_SPAWN_DELAY == 0) {
                pipes.add(new PipePair(Constants.WIDTH));
            }

            // Логика труб
            Iterator<PipePair> it = pipes.iterator();
            while (it.hasNext()) {
                PipePair pipe = it.next();
                pipe.update();

                if (pipe.isOffScreen()) it.remove();

                if (pipe.collides(bird)) gameOver();

                if (!pipe.passed && bird.x > pipe.x + Constants.PIPE_WIDTH) {
                    score++;
                    pipe.passed = true;
                }
            }

            // Удар об пол или потолок
            if (bird.y + bird.radius >= Constants.HEIGHT - Constants.GROUND_HEIGHT) {
                bird.y = Constants.HEIGHT - Constants.GROUND_HEIGHT - bird.radius;
                gameOver();
            }
            if (bird.y < 0) {
                // Не убиваем об потолок, просто не даем вылететь
                bird.y = 0;
                bird.velocity = 0;
            }
        } else if (state == GameState.GAME_OVER) {
            // Птица падает даже после смерти, пока не коснется земли
            if (bird.y + bird.radius < Constants.HEIGHT - Constants.GROUND_HEIGHT) {
                bird.updatePhysicsOnly();
            }
            // Плавное появление экрана смерти
            if (opacityAnim < 1.0) opacityAnim += 0.02;
        }
    }

    private void gameOver() {
        state = GameState.GAME_OVER;
        if (score > highScore) highScore = score;
        // Эффект "тряски" или вспышки можно добавить здесь
    }

    private void render() {
        // 1. Фон (Небо, Горы, Город)
        background.draw(gc);

        // 2. Трубы
        for (PipePair pipe : pipes) pipe.draw(gc);

        // 3. Земля (рисуется поверх труб)
        background.drawGround(gc);

        // 4. Птица
        bird.draw(gc);

        // 5. UI
        drawUI();
    }

    // --- 4. Bird (Птица с улучшенной физикой и графикой) ---
    private static class Bird {
        double x, y;
        double velocity = 0;
        double rotation = 0;
        double radius = 17; // Визуальный радиус
        double hitboxRadius = 13; // Уменьшенный хитбокс для честности

        // Анимация
        private int wingFrame = 0;
        private int animCounter = 0;

        public Bird(double x, double y) {
            this.x = x;
            this.y = y;
        }

        public void jump() {
            velocity = Constants.JUMP_STRENGTH;
            wingFrame = 0; // Сброс крыла вверх
        }

        public void update() {
            updatePhysicsOnly();

            // Вращение
            if (velocity < 0) {
                // Быстрый поворот вверх при прыжке
                rotation -= 8;
                if (rotation < -25) rotation = -25;
            } else {
                // Плавное опускание носа при падении
                rotation += 2.5;
                if (rotation > 90) rotation = 90;
            }

            // Анимация крыльев (быстрая при наборе высоты, медленная при падении)
            animCounter++;
            int speedDivisor = (velocity < 0) ? 3 : 7;
            if (animCounter % speedDivisor == 0) {
                wingFrame = (wingFrame + 1) % 4; // 4 кадра
            }
        }

        public void updatePhysicsOnly() {
            velocity += Constants.GRAVITY;
            if (velocity > Constants.MAX_FALL_SPEED) velocity = Constants.MAX_FALL_SPEED;
            y += velocity;
        }

        public Rectangle2D getHitbox() {
            return new Rectangle2D(x - hitboxRadius, y - hitboxRadius, hitboxRadius * 2, hitboxRadius * 2);
        }

        public void draw(GraphicsContext gc) {
            gc.save();
            gc.translate(x, y);
            gc.rotate(rotation);

            AssetPainter.drawCoolBird(gc, wingFrame);

            gc.restore();
        }
    }

    // --- 5. Pipe (Трубы) ---
    private static class PipePair {
        double x;
        double gapY;
        boolean passed = false;

        public PipePair(double startX) {
            this.x = startX;
            double padding = 120;
            double minH = padding;
            double maxH = Constants.HEIGHT - Constants.GROUND_HEIGHT - padding - Constants.PIPE_GAP;
            this.gapY = minH + Math.random() * (maxH - minH);
        }

        public void update() {
            x += Constants.GAME_SPEED;
        }

        public boolean isOffScreen() {
            return x + Constants.PIPE_WIDTH < -50;
        }

        public boolean collides(Bird bird) {
            Rectangle2D bBox = bird.getHitbox();
            Rectangle2D topPipe = new Rectangle2D(x, 0, Constants.PIPE_WIDTH, gapY);
            Rectangle2D botPipe = new Rectangle2D(x, gapY + Constants.PIPE_GAP, Constants.PIPE_WIDTH, Constants.HEIGHT - Constants.GROUND_HEIGHT - (gapY + Constants.PIPE_GAP));

            return bBox.intersects(topPipe) || bBox.intersects(botPipe);
        }

        public void draw(GraphicsContext gc) {
            double bottomPipeY = gapY + Constants.PIPE_GAP;
            double bottomPipeH = Constants.HEIGHT - Constants.GROUND_HEIGHT - bottomPipeY;

            AssetPainter.drawStylizedPipe(gc, x, 0, Constants.PIPE_WIDTH, gapY, true); // Верх
            AssetPainter.drawStylizedPipe(gc, x, bottomPipeY, Constants.PIPE_WIDTH, bottomPipeH, false); // Низ
        }
    }

    // --- 6. Background (Алматы: Горы + Город) ---
    private static class Background {
        private double groundOffset = 0;
        private List<Cloud> clouds = new ArrayList<>();

        public Background() {
            for (int i = 0; i < 5; i++) {
                clouds.add(new Cloud());
            }
        }

        public void updateGround() {
            groundOffset += Constants.GAME_SPEED;
            if (groundOffset <= -24) groundOffset = 0; // Паттерн земли
        }

        public void updateClouds() {
            for (Cloud c : clouds) c.update();
        }

        public void draw(GraphicsContext gc) {
            // 1. Небо (Градиент)
            LinearGradient sky = new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                    new Stop(0.0, Color.web("#4facfe")),
                    new Stop(1.0, Color.web("#f0f2f0")));
            gc.setFill(sky);
            gc.fillRect(0, 0, Constants.WIDTH, Constants.HEIGHT);

            // 2. Горы Заилийского Алатау (Задний план)
            AssetPainter.drawMountains(gc);

            // 3. Облака (За горами и перед ними)
            for (Cloud c : clouds) c.draw(gc);

            // 4. Город Алматы (Силуэты)
            AssetPainter.drawAlmatySkyline(gc);
        }

        public void drawGround(GraphicsContext gc) {
            AssetPainter.drawMovingGround(gc, groundOffset);
        }

        private class Cloud {
            double x, y, speed, scale;
            public Cloud() { reset(true); }

            void reset(boolean randomX) {
                x = randomX ? Math.random() * Constants.WIDTH : Constants.WIDTH + 50;
                y = Math.random() * 300 + 50;
                speed = 0.5 + Math.random() * 0.8;
                scale = 0.6 + Math.random() * 0.6;
            }

            void update() {
                x -= speed;
                if (x < -100) reset(false);
            }

            void draw(GraphicsContext gc) {
                gc.save();
                gc.translate(x, y);
                gc.scale(scale, scale);
                gc.setFill(Color.WHITE.deriveColor(0,0,1,0.7));
                gc.fillOval(0, 0, 60, 40);
                gc.fillOval(25, -15, 60, 50);
                gc.fillOval(50, 5, 50, 35);
                gc.restore();
            }
        }
    }

    // --- 7. AssetPainter (Вся графика кодом) ---
    private static class AssetPainter {

        // --- ПТИЦА (Современный стиль) ---
        public static void drawCoolBird(GraphicsContext gc, int frame) {
            // Тело (Градиент для объема)
            RadialGradient bodyGrad = new RadialGradient(0, 0, -5, -5, 20, false, CycleMethod.NO_CYCLE,
                    new Stop(0, Color.web("#FFD700")), // Золотой
                    new Stop(1, Color.web("#FF8C00"))); // Темно-оранжевый

            gc.setFill(bodyGrad);
            gc.fillOval(-17, -17, 34, 34);
            gc.setStroke(Color.web("#8B4500"));
            gc.setLineWidth(1.5);
            gc.strokeOval(-17, -17, 34, 34);

            // Большой глаз
            gc.setFill(Color.WHITE);
            gc.fillOval(4, -14, 14, 14);
            gc.setStroke(Color.BLACK);
            gc.setLineWidth(1);
            gc.strokeOval(4, -14, 14, 14);

            // Зрачок (смотрит вперед)
            gc.setFill(Color.BLACK);
            gc.fillOval(12, -10, 4, 4);

            // Губы/Клюв (Массивный, мультяшный)
            gc.setFill(Color.web("#FF4500"));
            // Верхняя губа
            gc.fillOval(8, 2, 16, 10);
            gc.strokeOval(8, 2, 16, 10);
            // Нижняя губа
            gc.fillOval(8, 8, 14, 8);
            gc.strokeOval(8, 8, 14, 8);

            // Крыло (Анимация кадров)
            gc.setFill(Color.WHITE);
            gc.setStroke(Color.BLACK);
            double wingY = 0;
            double scaleY = 1.0;

            switch(frame) {
                case 0: wingY = 2; scaleY = 1.0; break; // Середина
                case 1: wingY = -6; scaleY = 1.2; break; // Верх (взмах)
                case 2: wingY = 2; scaleY = 1.0; break; // Середина
                case 3: wingY = 8; scaleY = 0.8; break; // Низ
            }

            gc.fillOval(-14, wingY, 18, 12 * scaleY);
            gc.strokeOval(-14, wingY, 18, 12 * scaleY);
        }

        // --- ГОРЫ (Алатау) ---
        public static void drawMountains(GraphicsContext gc) {
            double h = Constants.HEIGHT;
            double w = Constants.WIDTH;

            // База гор (Синеватая дымка)
            gc.setFill(Color.web("#a1c4fd"));
            gc.fillPolygon(
                    new double[]{0, w * 0.2, w * 0.4, w * 0.6, w * 0.8, w, w, 0},
                    new double[]{h-150, h-350, h-200, h-400, h-250, h-300, h, h},
                    8
            );

            // Передний план гор (Более четкие, фиолетовые тени)
            gc.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                    new Stop(0, Color.web("#e0c3fc")), new Stop(1, Color.web("#8ec5fc"))));

            double[] xPoints = {0, 100, 250, 380, 480, 480, 0};
            double[] yPoints = {h-100, h-300, h-150, h-350, h-200, h, h};
            gc.fillPolygon(xPoints, yPoints, 7);

            // Снежные шапки (Треугольники на вершинах)
            gc.setFill(Color.WHITE);
            gc.beginPath();
            gc.moveTo(100, h-300); gc.lineTo(85, h-260); gc.lineTo(115, h-260); gc.fill(); // Пик 1
            gc.moveTo(380, h-350); gc.lineTo(360, h-300); gc.lineTo(400, h-300); gc.fill(); // Пик 2
        }

        // --- ГОРОД (Силуэты Esentai, Towers, Kok-Tobe) ---
        public static void drawAlmatySkyline(GraphicsContext gc) {
            double yBase = Constants.HEIGHT - Constants.GROUND_HEIGHT;

            gc.setFill(Color.web("#89f7fe").deriveColor(0, 0.6, 0.9, 0.5)); // Полупрозрачный голубой силуэт

            // Almaty Towers (Близнецы) - Слева
            drawBuilding(gc, 50, yBase, 30, 180); // Левая
            drawBuilding(gc, 85, yBase, 30, 180); // Правая
            // Перемычки/ромбы на вершинах
            gc.save();
            gc.setStroke(Color.WHITE);
            gc.setLineWidth(1);
            gc.strokeRect(50, yBase-180, 30, 30); // Узор
            gc.strokeRect(85, yBase-180, 30, 30);
            gc.restore();

            // Esentai Tower (Высокая, скошенная) - Центр
            gc.fillPolygon(
                    new double[]{200, 200, 260, 260},
                    new double[]{yBase, yBase - 280, yBase - 260, yBase},
                    4
            );
            // Блик на Есентае
            gc.setStroke(Color.WHITE.deriveColor(0,1,1,0.3));
            gc.strokeLine(200, yBase-280, 260, yBase-260);

            // Kok-Tobe (Телебашня) - Справа
            double ktX = 380;
            double ktY = yBase - 50; // Основание на холме
            gc.setStroke(Color.web("#89f7fe").deriveColor(0, 0.6, 0.8, 0.6));
            gc.setLineWidth(4);
            gc.strokeLine(ktX, ktY, ktX, ktY - 250); // Шпиль
            gc.setFill(Color.web("#89f7fe").deriveColor(0, 0.6, 0.8, 0.6));
            gc.fillOval(ktX - 10, ktY - 180, 20, 20); // Нижний "шар"
            gc.fillOval(ktX - 8, ktY - 220, 16, 16); // Верхний "шар"
        }

        private static void drawBuilding(GraphicsContext gc, double x, double yBase, double w, double h) {
            gc.fillRect(x, yBase - h, w, h);
        }

        // --- ТРУБЫ (Стилизованные) ---
        public static void drawStylizedPipe(GraphicsContext gc, double x, double y, double w, double h, boolean isTop) {
            // Градиент (Зеленый, но более мягкий, "мятный")
            LinearGradient grad = new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                    new Stop(0, Color.web("#43a047")),
                    new Stop(0.4, Color.web("#a5d6a7")), // Блик
                    new Stop(1, Color.web("#2e7d32")));

            gc.setFill(grad);
            gc.setStroke(Color.web("#1b5e20"));
            gc.setLineWidth(2);

            // Труба
            gc.fillRect(x, y, w, h);
            gc.strokeRect(x, y, w, h);

            // Оголовок
            double capH = 28;
            double capY = isTop ? y + h - capH : y;
            gc.fillRect(x - 3, capY, w + 6, capH);
            gc.strokeRect(x - 3, capY, w + 6, capH);
        }

        // --- ЗЕМЛЯ (Холмы Алматы) ---
        public static void drawMovingGround(GraphicsContext gc, double offset) {
            double y = Constants.HEIGHT - Constants.GROUND_HEIGHT;

            // Трава
            gc.setFill(Color.web("#7cb342"));
            gc.fillRect(0, y, Constants.WIDTH, Constants.GROUND_HEIGHT);

            // Верхняя каемка
            gc.setStroke(Color.web("#558b2f"));
            gc.setLineWidth(4);
            gc.strokeLine(0, y, Constants.WIDTH, y);

            // Декор (диагональные полосы для ощущения скорости)
            gc.setStroke(Color.web("#689f38"));
            gc.setLineWidth(3);
            for (double i = offset; i < Constants.WIDTH; i += 24) {
                // Рисуем стилизованные "травинки" или узор
                gc.strokeLine(i, y + 10, i - 10, y + 30);
            }

            // Желтоватый грунт внизу
            gc.setFill(Color.web("#dcedc8"));
            gc.fillRect(0, y + 35, Constants.WIDTH, Constants.GROUND_HEIGHT - 35);
        }
    }

    // --- 8. UI (Меню и Гейм Овер) ---
    private void drawUI() {
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setTextBaseline(VPos.CENTER);

        // Счет во время игры
        if (state == GameState.RUNNING) {
            gc.setFont(Font.font("Verdana", FontWeight.EXTRA_BOLD, 50));
            gc.setStroke(Color.BLACK);
            gc.setLineWidth(2);
            gc.setFill(Color.WHITE);
            gc.strokeText(String.valueOf(score), Constants.WIDTH / 2.0, 80);
            gc.fillText(String.valueOf(score), Constants.WIDTH / 2.0, 80);
        }

        // Главное меню
        if (state == GameState.MENU) {
            // Затемнение фона
            gc.setFill(Color.rgb(0, 0, 0, 0.2));
            gc.fillRect(0,0, Constants.WIDTH, Constants.HEIGHT);

            drawFancyText("FLAPPY", Constants.WIDTH / 2.0, 180, 50, Color.ORANGE);
            drawFancyText("ALMATY", Constants.WIDTH / 2.0, 235, 50, Color.ORANGE);

            drawButton("TAP TO START", 400);
        }

        // Экран смерти
        if (state == GameState.GAME_OVER) {
            // Плавное появление (Fade In)
            gc.setGlobalAlpha(opacityAnim);

            // Белая подложка
            double cw = 300, ch = 200;
            double cx = (Constants.WIDTH - cw)/2;
            double cy = 250;

            gc.setFill(Color.web("#fdfbf7"));
            gc.setStroke(Color.ORANGE);
            gc.setLineWidth(4);
            gc.fillRoundRect(cx, cy, cw, ch, 20, 20);
            gc.strokeRoundRect(cx, cy, cw, ch, 20, 20);

            // Тексты
            gc.setFill(Color.rgb(240, 100, 50));
            gc.setFont(Font.font("Arial", FontWeight.BOLD, 30));
            gc.fillText("GAME OVER", Constants.WIDTH/2.0, cy + 40);

            gc.setFill(Color.BLACK);
            gc.setFont(Font.font("Arial", 20));
            gc.fillText("Score: " + score, Constants.WIDTH/2.0, cy + 90);
            gc.fillText("Best: " + highScore, Constants.WIDTH/2.0, cy + 120);

            // Кнопка
            gc.setGlobalAlpha(opacityAnim);
            drawButton("RESTART", 500);

            // Сброс альфы для следующего кадра
            gc.setGlobalAlpha(1.0);
        }
    }

    private void drawFancyText(String text, double x, double y, double size, Color color) {
        gc.setFont(Font.font("Segoe UI", FontWeight.BLACK, size));
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(4);
        gc.strokeText(text, x, y);
        gc.setFill(color);
        gc.fillText(text, x, y);
    }

    private void drawButton(String text, double y) {
        double w = 200, h = 50;
        double x = (Constants.WIDTH - w) / 2;

        gc.setFill(Color.LIMEGREEN);
        gc.fillRoundRect(x, y, w, h, 15, 15);
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(3);
        gc.strokeRoundRect(x, y, w, h, 15, 15);

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        gc.fillText(text, Constants.WIDTH/2.0, y + h/2);
    }
}