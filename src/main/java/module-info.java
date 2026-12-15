module pib.friendbreaker {
    requires javafx.controls;
    requires javafx.fxml;


    opens pib.friendbreaker to javafx.fxml;
    exports pib.friendbreaker;
}