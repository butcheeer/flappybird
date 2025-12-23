
package kz.iitu.flappybird.flappybird;

import javafx.animation.AnimationTimer;
import javafx.geometry.VPos;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Game extends AnimationTimer {
    private final GraphicsContext gc;
    private GameState state = GameState.MENU;

    private Bird bird;
    private List<PipePair> pipes;
    private Background background;

    private int score = 0;
    private int highScore = 0;
    private long frames = 0;
    private double opacityAnim = 0;

    // Флаг, чтобы звук удара (Hit) проигрался только один раз за смерть
    private boolean hitSoundPlayed = false;

    public Game(GraphicsContext gc) {
        this.gc = gc;
        initGame();
    }

    public void initGame() {
        bird = new Bird(Constants.WIDTH / 2.0 - 50, Constants.HEIGHT / 2.0);
        pipes = new ArrayList<>();
        background = new Background();
        score = 0;
        // Загружаем рекорд
        highScore = ScoreManager.loadHighScore();
        frames = 0;
        opacityAnim = 0;
        hitSoundPlayed = false; // Сбрасываем флаг удара
    }

    public void handleInput() {
        switch (state) {
            case MENU:
                state = GameState.RUNNING;
                SoundManager.playFlap(); // ЗВУК: Старт игры
                bird.jump();
                break;
            case RUNNING:
                SoundManager.playFlap(); // Звук: Взмах крыла
                bird.jump();
                break;
            case GAME_OVER:
                // Рестарт только после завершения анимации
                if (opacityAnim >= 1.0) {
                    state = GameState.MENU;
                    initGame();
                }
                break;
        }
    }

    @Override
    public void handle(long now) {
        update();
        render();
    }

    private void update() {
        background.update();

        if (state == GameState.RUNNING) {
            frames++;
            bird.update();

            if (frames % Constants.PIPE_SPAWN_DELAY == 0) {
                pipes.add(new PipePair(Constants.WIDTH));
            }

            Iterator<PipePair> it = pipes.iterator();
            while (it.hasNext()) {
                PipePair pipe = it.next();
                pipe.update();

                if (pipe.isOffScreen()) it.remove();

                // 1. СТОЛКНОВЕНИЕ С ТРУБОЙ
                if (pipe.collides(bird)) {
                    triggerCollision(); // Вызываем удар
                }

                // 2. ПРОХОЖДЕНИЕ ТРУБЫ (СЧЕТ)
                if (!pipe.passed && bird.x > pipe.x + Constants.PIPE_WIDTH) {
                    score++;
                    SoundManager.playScore(); // ЗВУК: Очко (+1)
                    pipe.passed = true;
                }
            }

            // 3. СТОЛКНОВЕНИЕ С ЗЕМЛЕЙ
            if (bird.y + bird.radius >= Constants.HEIGHT - Constants.GROUND_HEIGHT) {
                bird.y = Constants.HEIGHT - Constants.GROUND_HEIGHT - bird.radius;
                triggerCollision(); // Вызываем удар
            }
            // Потолок
            if (bird.y < 0) {
                bird.y = 0;
                bird.velocity = 0;
            }
        } else if (state == GameState.GAME_OVER) {
            // Физика падения мертвой птицы
            if (bird.y + bird.radius < Constants.HEIGHT - Constants.GROUND_HEIGHT) {
                bird.updatePhysicsOnly();
            }

            if (opacityAnim < 1.0) {
                opacityAnim += 0.02;
            }
        }
    }

    // Метод для обработки удара (чтобы звук был 1 раз)
    private void triggerCollision() {
        if (!hitSoundPlayed) {
            SoundManager.playHit(); // ЗВУК: Удар (Hit)
            hitSoundPlayed = true;
            gameOver();
        }
    }

    private void gameOver() {
        state = GameState.GAME_OVER;

        SoundManager.playDie(); // ЗВУК: Проигрыш (Die)

        if (score > highScore) {
            highScore = score;
            ScoreManager.saveHighScore(highScore);
        }
    }

    private void render() {
        background.draw(gc);
        for (PipePair pipe : pipes) pipe.draw(gc);
        background.drawGround(gc);
        bird.draw(gc);
        drawUI();
    }

    private void drawUI() {
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setTextBaseline(VPos.CENTER);

        if (state == GameState.RUNNING) {
            gc.setFont(AssetPainter.pixelFontMedium);
            drawOutlinedText(String.valueOf(score), Constants.WIDTH / 2.0, 80, Color.WHITE, Color.BLACK);
        } else if (state == GameState.MENU) {
            drawMenu();
        } else if (state == GameState.GAME_OVER) {
            drawGameOver();
        }
    }

    private void drawMenu() {
        gc.setFill(Color.rgb(0, 0, 0, 0.3));
        gc.fillRect(0, 0, Constants.WIDTH, Constants.HEIGHT);

        gc.setFont(AssetPainter.pixelFontLarge);
        drawOutlinedText("FLAPPY", Constants.WIDTH / 2.0, 180, Color.ORANGE, Color.BLACK);
        drawOutlinedText("BIRD", Constants.WIDTH / 2.0, 240, Color.ORANGE, Color.BLACK);

        drawButton("TAP TO START", 400);
    }

    private void drawGameOver() {
        gc.setGlobalAlpha(opacityAnim);
        double cw = 380, ch = 240;
        double cx = (Constants.WIDTH - cw) / 2;
        double cy = 240;

        // Рамка Game Over
        gc.setFill(Color.web("#fdfbf7"));
        gc.fillRect(cx, cy, cw, ch);
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(4);
        gc.strokeRect(cx, cy, cw, ch);

        gc.setFont(AssetPainter.pixelFontMedium);
        drawOutlinedText("GAME OVER", Constants.WIDTH / 2.0, cy + 50, Color.RED, Color.BLACK);

        gc.setFont(AssetPainter.pixelFontSmall);
        gc.setFill(Color.BLACK);
        gc.fillText("SCORE: " + score, Constants.WIDTH / 2.0, cy + 100);
        gc.fillText("BEST:  " + highScore, Constants.WIDTH / 2.0, cy + 140);

        drawButton("RESTART", 530);
        gc.setGlobalAlpha(1.0);
    }

    private void drawOutlinedText(String text, double x, double y, Color fill, Color stroke) {
        gc.setStroke(stroke);
        gc.setLineWidth(4);
        gc.strokeText(text, x, y);
        gc.setFill(fill);
        gc.fillText(text, x, y);
    }

    private void drawButton(String text, double y) {
        double w = 260, h = 60;
        double x = (Constants.WIDTH - w) / 2;

        gc.setFill(Color.LIMEGREEN);
        gc.fillRect(x, y, w, h);
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(4);
        gc.strokeRect(x, y, w, h);

        gc.setFill(Color.rgb(255, 255, 255, 0.3));
        gc.fillRect(x, y, w, h/2);

        gc.setFill(Color.WHITE);
        gc.setFont(AssetPainter.pixelFontSmall);
        drawOutlinedText(text, Constants.WIDTH / 2.0, y + h / 2, Color.WHITE, Color.BLACK);
    }
}