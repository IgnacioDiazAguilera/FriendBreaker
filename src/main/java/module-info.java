module pib.friendbreaker {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens pib.friendbreaker to javafx.fxml;
    exports pib.friendbreaker;
}