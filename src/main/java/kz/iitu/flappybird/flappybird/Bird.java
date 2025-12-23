package kz.iitu.flappybird.flappybird;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;

public class Bird {
    public double x, y;
    public double velocity = 0;
    private double rotation = 0;
    public final double radius = 17;
    private final double hitboxRadius = 13;

    private int wingFrame = 0;
    private int animCounter = 0;

    public Bird(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public void jump() {
        velocity = Constants.JUMP_STRENGTH;
        wingFrame = 0;
    }

    public void update() {
        updatePhysicsOnly();

        // Поворот птицы
        if (velocity < 0) {
            rotation -= 8;
            if (rotation < -25) rotation = -25;
        } else {
            rotation += 2.5;
            if (rotation > 90) rotation = 90;
        }

        // Анимация крыльев
        animCounter++;
        int speedDivisor = (velocity < 0) ? 3 : 7;
        if (animCounter % speedDivisor == 0) {
            wingFrame = (wingFrame + 1) % 4;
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