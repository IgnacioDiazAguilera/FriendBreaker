package pib.friendbreaker.controllers;

import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import pib.friendbreaker.model.Jugador;
import pib.friendbreaker.repository.Repository;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Objects;

public class JugadoresController {

    // 1. Componentes @FXML
    @FXML private Button btnAgregar;
    @FXML private Button btnEliminar;
    @FXML private Button btnAplicarCambios;
    @FXML private Button btnCancelar;

    @FXML private TextField txtNickname;

    @FXML private TableView<Jugador> tablaJugadores;
    @FXML private TableColumn<Jugador, String> colNickname;

    // 2. Estado
    private final Repository repository = new Repository();
    private final ArrayList<Jugador> jugadoresGuardados = new ArrayList<>();

    private Jugador jugadorSeleccionado = null;
    private boolean cargandoDatos = false;

    // 3. Inicialización
    @FXML
    public void initialize() {
        configurarTabla();
        configurarSeleccionTabla();
        configurarListenersDeCambios();
        actualizarTabla();
        volverAModoAgregar();
    }

    private void configurarTabla() {
        colNickname.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getNickname())
        );

        tablaJugadores.setRowFactory(tv -> {
            TableRow<Jugador> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (row.isEmpty()) {
                    tablaJugadores.getSelectionModel().clearSelection();
                }
            });
            return row;
        });
    }

    private void configurarSeleccionTabla() {
        tablaJugadores.getSelectionModel().selectedItemProperty().addListener((obs, anterior, nuevaSeleccion) -> {
            if (nuevaSeleccion == null) {
                volverAModoAgregar();
            } else {
                jugadorSeleccionado = nuevaSeleccion;
                cargarJugadorEnFormulario(nuevaSeleccion);

                mostrarBoton(btnAgregar, false);
                mostrarBoton(btnEliminar, true);
                mostrarBoton(btnAplicarCambios, false);
                mostrarBoton(btnCancelar, true);
            }
        });
    }

    private void cargarJugadorEnFormulario(Jugador jugador) {
        cargandoDatos = true;
        txtNickname.setText(jugador.getNickname());
        cargandoDatos = false;
    }

    private void configurarListenersDeCambios() {
        txtNickname.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!cargandoDatos) {
                actualizarEstadoRegistro();
                verificarCambios();
            }
        });
    }

    private void verificarCambios() {
        if (cargandoDatos || jugadorSeleccionado == null) {
            return;
        }

        String nicknameActual = txtNickname.getText() != null ? txtNickname.getText().trim() : "";
        boolean huboCambio = !Objects.equals(nicknameActual, jugadorSeleccionado.getNickname());

        mostrarBoton(btnAplicarCambios, huboCambio && formularioValido());
    }

    // 4. Acciones de botones
    @FXML
    private void agregarJugador(ActionEvent event) {
        if (!formularioValido()) {
            return;
        }

        try {
            String nickname = txtNickname.getText().trim();
            repository.insertarJugador(new Jugador(nickname, 0, 0));
            actualizarTabla();
            limpiarFormulario();
            actualizarEstadoRegistro();
        } catch (RuntimeException e) {
            mostrarError("No se pudo agregar el jugador", e.getMessage());
        }
    }

    @FXML
    private void aplicarCambios(ActionEvent event) {
        if (jugadorSeleccionado == null || !formularioValido()) {
            return;
        }

        try {
            String nickname = txtNickname.getText().trim();
            Jugador actualizado = new Jugador(
                    jugadorSeleccionado.getId(),
                    nickname,
                    jugadorSeleccionado.getPts(),
                    jugadorSeleccionado.getPrestigio()
            );
            repository.actualizarJugador(actualizado);
            actualizarTabla();
            tablaJugadores.getSelectionModel().clearSelection();
            volverAModoAgregar();
        } catch (RuntimeException e) {
            mostrarError("No se pudo actualizar el jugador", e.getMessage());
        }
    }

    @FXML
    private void borrarJugador(ActionEvent event) {
        if (jugadorSeleccionado == null) {
            return;
        }

        try {
            repository.eliminarJugador(jugadorSeleccionado.getId());
            actualizarTabla();
            tablaJugadores.getSelectionModel().clearSelection();
            volverAModoAgregar();
        } catch (RuntimeException e) {
            mostrarError("No se pudo eliminar el jugador", e.getMessage());
        }
    }


    @FXML
    private void cancelarSeleccion(ActionEvent event) {
        tablaJugadores.getSelectionModel().clearSelection();
    }

    @FXML
    private void volverMenuPrincipal(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/pib/friendbreaker/MenuPrincipal.fxml"));
            Parent root = loader.load();

            Scene scene = ((Node) event.getSource()).getScene();
            scene.setRoot(root);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // 5. Utilidades compartidas
    private void volverAModoAgregar() {
        jugadorSeleccionado = null;
        mostrarBoton(btnAgregar, true);
        mostrarBoton(btnEliminar, false);
        mostrarBoton(btnAplicarCambios, false);
        mostrarBoton(btnCancelar, false);
        limpiarFormulario();
        actualizarEstadoRegistro();
    }

    private void mostrarBoton(Button boton, boolean visible) {
        boton.setVisible(visible);
        boton.setManaged(visible);
    }

    private void limpiarFormulario() {
        cargandoDatos = true;
        txtNickname.clear();
        cargandoDatos = false;
    }

    private void actualizarEstadoRegistro() {
        btnAgregar.setDisable(!formularioValido());
    }

    private boolean formularioValido() {
        String nickname = txtNickname.getText();
        if (nickname == null || nickname.trim().isEmpty()) {
            return false;
        }

        return !existeNickname(nickname.trim());
    }

    private boolean existeNickname(String nickname) {
        for (Jugador jugador : jugadoresGuardados) {
            boolean esElMismo = jugadorSeleccionado != null && jugador.getId() == jugadorSeleccionado.getId();
            if (!esElMismo && jugador.getNickname().equalsIgnoreCase(nickname)) {
                return true;
            }
        }
        return false;
    }

    private void actualizarTabla() {
        try {
            jugadoresGuardados.clear();
            jugadoresGuardados.addAll(repository.listarJugadores());
            tablaJugadores.getItems().setAll(jugadoresGuardados);
        } catch (RuntimeException e) {
            System.err.println("No se pudieron cargar los jugadores: " + e.getMessage());
            tablaJugadores.getItems().clear();
        }
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Error");
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}