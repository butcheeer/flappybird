package kz.iitu.flappybird.flappybird;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;

public class PipePair {
    public double x;
    public double gapY;
    public boolean passed = false;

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

        AssetPainter.drawStylizedPipe(gc, x, 0, Constants.PIPE_WIDTH, gapY, true);
        AssetPainter.drawStylizedPipe(gc, x, bottomPipeY, Constants.PIPE_WIDTH, bottomPipeH, false);
    }
}