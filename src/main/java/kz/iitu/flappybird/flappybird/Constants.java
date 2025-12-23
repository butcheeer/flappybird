package kz.iitu.flappybird.flappybird;
public class Constants {
    public static final int WIDTH = 480;
    public static final int HEIGHT = 720;

    // Физика (Средняя сложность gravity - 0.45, jump - -8.0, max_speed = 10, game_speed = -3.2, pipe_width=70, gap=170,pipe_delay = 100, ground = 112)
    public static final double GRAVITY = 0.5;
    public static final double JUMP_STRENGTH = -9.0;
    public static final double MAX_FALL_SPEED = 12.0;
    public static final double GAME_SPEED = -3.8;

    // Трубы
    public static final double PIPE_WIDTH = 70;
    public static final double PIPE_GAP = 170;
    public static final double PIPE_SPAWN_DELAY = 110;

    // Размеры
    public static final double GROUND_HEIGHT = 112;
}