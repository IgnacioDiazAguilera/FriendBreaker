package pib.friendbreaker.controllers;

import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import pib.friendbreaker.model.Jugador;
import pib.friendbreaker.repository.Repository;

import java.io.IOException;
import java.util.Comparator;

public class MenuPrincipalController {
    private Repository repo = new Repository();

    private ObservableList<Jugador> jugadores= FXCollections.observableArrayList();
    @FXML
    private TableView<Jugador> tablaClasificacion;
    @FXML
    private TableColumn<Jugador,String> colJugador;
    @FXML
    private TableColumn<Jugador,Integer> colPuntaje;
    @FXML
    private TableColumn<Jugador,Integer> colOrden;
    @FXML
    private TableColumn<Jugador,Integer> colVictorias;
    @FXML
    private TableColumn<Jugador,Integer> colPrestigio;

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
    public void initialize (){
        cargarRanking();
    }
    private void cargarRanking(){
        jugadores.addAll(repo.listarJugadores());
        jugadores.sort(
                Comparator.comparingInt(Jugador::getPrestigio).reversed()
                        .thenComparing(Comparator.comparingInt(Jugador::getPts).reversed())
        );
        tablaClasificacion.setItems(jugadores);

        colJugador.setCellValueFactory(new PropertyValueFactory<>("nickname"));

        colPuntaje.setCellValueFactory(new PropertyValueFactory<>("pts"));

        colVictorias.setCellValueFactory(victorias -> {
            int id=  victorias.getValue().getId();
            int victoriasJugador=repo.calcularVictorias(id);
            return new SimpleObjectProperty(victoriasJugador);
        });

        colPrestigio.setCellValueFactory(new PropertyValueFactory<>("prestigio"));


        colOrden.setCellValueFactory(orden->{
            int posicion = tablaClasificacion.getItems().indexOf((orden.getValue()))+1;
            return new SimpleObjectProperty(posicion+"°");
        });




    }
}