module pib.friendbreaker {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires javafx.base;

    opens pib.friendbreaker to javafx.fxml;
    exports pib.friendbreaker;

    opens pib.friendbreaker.controllers to javafx.fxml;
    exports pib.friendbreaker.controllers;
    opens pib.friendbreaker.model to javafx.base;
}