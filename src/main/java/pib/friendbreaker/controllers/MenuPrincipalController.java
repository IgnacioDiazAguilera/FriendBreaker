package pib.friendbreaker.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;

import java.io.IOException;

public class MenuPrincipalController {

    // =========================================================================
    // 1. NAVEGACIÓN HACIA LAS VISTAS SECUNDARIAS (@FXML)
    // =========================================================================

    /**
     * Carga la vista de gestión de partidas (Partida.fxml) con su hoja de estilos
     * y reemplaza la escena actual de la ventana.
     */
    @FXML
    private void abrirMenuPartida(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/pib/friendbreaker/Partida.fxml"));
            Parent root = loader.load();

            Scene scene = ((Node) event.getSource()).getScene();
            scene.setRoot(root);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Carga la vista de gestión de juegos (Juegos.fxml)
     * y reemplaza la escena actual de la ventana.
     */
    @FXML
    private void abrirMenuJuego(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/pib/friendbreaker/Juegos.fxml"));
            Parent root = loader.load();

            Scene scene = ((Node) event.getSource()).getScene();
            scene.setRoot(root);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Carga la vista de gestión de juegos (Jugadores.fxml)
     * y reemplaza la escena actual de la ventana.
     */
    @FXML
    public void abrirMenuJugadores(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/pib/friendbreaker/Jugadores.fxml"));
            Parent root = loader.load();

            Scene scene = ((Node) event.getSource()).getScene();
            scene.setRoot(root);
        } catch (IOException e) {
            e.printStackTrace();
        }

    }
}