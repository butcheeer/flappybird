package kz.iitu.flappybird.flappybird;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        // Создаем Canvas (холст)
        Canvas canvas = new Canvas(Constants.WIDTH, Constants.HEIGHT);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        // Инициализируем игру
        Game game = new Game(gc);

        StackPane root = new StackPane(canvas);
        Scene scene = new Scene(root, Constants.WIDTH, Constants.HEIGHT);

        // Обработка ввода
        scene.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY) game.handleInput();
        });
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.SPACE) game.handleInput();
        });

        // Настройки окна
        stage.setTitle("Flappy Bird");
        stage.setResizable(false);
        stage.setScene(scene);
        stage.show();

        // Запуск игрового цикла
        game.start();
    }

    public static void main(String[] args) {
        launch(args);
    }
}