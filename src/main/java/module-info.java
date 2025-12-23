module kz.iitu.flappybird.flappybird {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics; // Иногда нужно явно указывать
    requires javafx.media;

    // Разрешаем пакету быть доступным для JavaFX
    opens kz.iitu.flappybird.flappybird to javafx.fxml;
    exports kz.iitu.flappybird.flappybird;
}