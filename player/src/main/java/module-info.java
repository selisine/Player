module com.player {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.base;
    requires javafx.graphics;
    requires java.desktop;

    opens com.player to javafx.fxml;
    exports com.player;
}
