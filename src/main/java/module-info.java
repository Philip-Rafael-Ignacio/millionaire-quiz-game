module com.example.millionairequizgame {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;

    opens com.example.millionairequizgame to javafx.fxml;
    opens com.example.millionairequizgame.controller to javafx.fxml;

    exports com.example.millionairequizgame;
}