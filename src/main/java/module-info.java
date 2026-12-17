module pib.friendbreaker {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    // Conserva aquí cualquier otro "requires" que ya tengas (ej. requires java.sql;)

    opens pib.friendbreaker to javafx.fxml;
    exports pib.friendbreaker;

    opens pib.friendbreaker.controllers to javafx.fxml;
    exports pib.friendbreaker.controllers;
}