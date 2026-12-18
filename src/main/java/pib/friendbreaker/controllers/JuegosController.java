package pib.friendbreaker.controllers;

import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import pib.friendbreaker.model.Juego;
import pib.friendbreaker.repository.Repository;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Objects;
import java.util.Optional;

public class JuegosController {

    // 1. Componentes @FXML
    @FXML private Button btnAgregar;
    @FXML private Button btnEliminar;
    @FXML private Button btnAplicarCambios;
    @FXML private Button btnCancelar;

    @FXML private TextField txtNombreJuego;
    @FXML private TextField txtJugadoresMin;
    @FXML private TextField txtJugadoresMax;
    @FXML private TextField txtPuntosVictoria;

    @FXML private TableView<Juego> tablaJuegos;
    @FXML private TableColumn<Juego, String> colNombre;
    @FXML private TableColumn<Juego, String> colMinJugadores;
    @FXML private TableColumn<Juego, String> colMaxJugadores;
    @FXML private TableColumn<Juego, String> colPuntosVictoria;

    // 2. Límites y estado
    private static final int MAX_LARGO_NOMBRE = 40;
    private static final int MIN_JUGADORES_PERMITIDO = 2;
    private static final int MAX_JUGADORES_PERMITIDO = 8;
    private static final int MIN_PUNTOS_BASE = 5;
    private static final int MAX_PUNTOS_BASE = 30;

    private final Repository repository = new Repository();
    private final ArrayList<Juego> juegosGuardados = new ArrayList<>();

    private Juego juegoSeleccionado = null;
    private boolean cargandoDatos = false;

    // 3. Inicialización
    @FXML
    public void initialize() {
        configurarTabla();
        configurarCamposNumericos();
        configurarSeleccionTabla();
        configurarListenersDeCambios();
        actualizarTabla();
        volverAModoAgregar();
    }

    private void configurarTabla() {
        colNombre.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNombre()));
        colMinJugadores.setCellValueFactory(data ->
                new SimpleStringProperty(String.valueOf(data.getValue().getJugadoresmin()))
        );
        colMaxJugadores.setCellValueFactory(data ->
                new SimpleStringProperty(String.valueOf(data.getValue().getJugadoresmax()))
        );
        colPuntosVictoria.setCellValueFactory(data ->
                new SimpleStringProperty(String.valueOf(data.getValue().getPuntosBase()))
        );

        tablaJuegos.setRowFactory(tv -> {
            TableRow<Juego> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (row.isEmpty()) {
                    tablaJuegos.getSelectionModel().clearSelection();
                }
            });
            return row;
        });
    }

    private void configurarCamposNumericos() {
        aplicarFiltroEntero(txtJugadoresMin);
        aplicarFiltroEntero(txtJugadoresMax);
        aplicarFiltroEntero(txtPuntosVictoria);
    }

    private void aplicarFiltroEntero(TextField campo) {
        campo.setTextFormatter(new TextFormatter<>(change ->
                change.getControlNewText().matches("\\d*") ? change : null
        ));
    }

    private void configurarSeleccionTabla() {
        tablaJuegos.getSelectionModel().selectedItemProperty().addListener((obs, anterior, nuevaSeleccion) -> {
            if (nuevaSeleccion == null) {
                volverAModoAgregar();
            } else {
                juegoSeleccionado = nuevaSeleccion;
                cargarJuegoEnFormulario(nuevaSeleccion);

                mostrarBoton(btnAgregar, false);
                mostrarBoton(btnEliminar, true);
                mostrarBoton(btnAplicarCambios, false);
                mostrarBoton(btnCancelar, true);
            }
        });
    }

    private void cargarJuegoEnFormulario(Juego juego) {
        cargandoDatos = true;
        txtNombreJuego.setText(juego.getNombre());
        txtJugadoresMin.setText(String.valueOf(juego.getJugadoresmin()));
        txtJugadoresMax.setText(String.valueOf(juego.getJugadoresmax()));
        txtPuntosVictoria.setText(String.valueOf(juego.getPuntosBase()));
        cargandoDatos = false;
    }

    private void configurarListenersDeCambios() {
        TextField[] campos = {txtNombreJuego, txtJugadoresMin, txtJugadoresMax, txtPuntosVictoria};
        for (TextField campo : campos) {
            campo.textProperty().addListener((obs, oldVal, newVal) -> {
                if (!cargandoDatos) {
                    actualizarEstadoRegistro();
                    verificarCambios();
                }
            });
        }
    }

    private void verificarCambios() {
        if (cargandoDatos || juegoSeleccionado == null) {
            return;
        }

        if (!formularioValido()) {
            mostrarBoton(btnAplicarCambios, false);
            return;
        }

        String nombre = txtNombreJuego.getText().trim();
        int min = Integer.parseInt(txtJugadoresMin.getText().trim());
        int max = Integer.parseInt(txtJugadoresMax.getText().trim());
        int puntos = Integer.parseInt(txtPuntosVictoria.getText().trim());

        boolean huboCambio = !Objects.equals(nombre, juegoSeleccionado.getNombre())
                || min != juegoSeleccionado.getJugadoresmin()
                || max != juegoSeleccionado.getJugadoresmax()
                || puntos != juegoSeleccionado.getPuntosBase();

        mostrarBoton(btnAplicarCambios, huboCambio);
    }

    // 4. Acciones de botones
    @FXML
    private void agregarJuego(ActionEvent event) {
        if (!formularioValido()) {
            return;
        }

        try {
            String nombre = txtNombreJuego.getText().trim();
            int min = Integer.parseInt(txtJugadoresMin.getText().trim());
            int max = Integer.parseInt(txtJugadoresMax.getText().trim());
            int puntos = Integer.parseInt(txtPuntosVictoria.getText().trim());

            // El constructor de 4 parámetros recibe (nombre, max, min, puntosBase)
            repository.insertarJuego(new Juego(nombre, max, min, puntos));
            actualizarTabla();
            limpiarFormulario();
            actualizarEstadoRegistro();
        } catch (RuntimeException e) {
            mostrarError("No se pudo agregar el juego", mensajeError(e));
        }
    }

    @FXML
    private void aplicarCambios(ActionEvent event) {
        if (juegoSeleccionado == null || !formularioValido()) {
            return;
        }

        try {
            String nombre = txtNombreJuego.getText().trim();
            int min = Integer.parseInt(txtJugadoresMin.getText().trim());
            int max = Integer.parseInt(txtJugadoresMax.getText().trim());
            int puntos = Integer.parseInt(txtPuntosVictoria.getText().trim());

            Juego actualizado = new Juego(juegoSeleccionado.getId(), nombre, min, max, puntos);
            repository.actualizarJuego(actualizado);
            actualizarTabla();
            tablaJuegos.getSelectionModel().clearSelection();
            volverAModoAgregar();
        } catch (RuntimeException e) {
            mostrarError("No se pudo actualizar el juego", mensajeError(e));
        }
    }

    @FXML
    private void borrarJuego(ActionEvent event) {
        if (juegoSeleccionado == null) {
            return;
        }

        try {
            int partidasAsociadas = repository.contarPartidasJuego(juegoSeleccionado.getId());
            if (partidasAsociadas > 0) {
                mostrarAdvertencia(
                        "No se puede eliminar",
                        "El juego \"" + juegoSeleccionado.getNombre() + "\" tiene "
                                + partidasAsociadas + " partida(s) registrada(s)."
                );
                return;
            }

            if (!confirmarEliminacion(juegoSeleccionado.getNombre())) {
                return;
            }

            repository.eliminarJuego(juegoSeleccionado.getId());
            actualizarTabla();
            tablaJuegos.getSelectionModel().clearSelection();
            volverAModoAgregar();
        } catch (RuntimeException e) {
            mostrarError("No se pudo eliminar el juego", mensajeError(e));
        }
    }

    private void mostrarAdvertencia(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.WARNING);
        alerta.setTitle("Advertencia");
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private boolean confirmarEliminacion(String nombreJuego) {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar \"" + nombreJuego + "\"?");
        confirmacion.setContentText("Esta acción quitará el juego de la base de datos.");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        return respuesta.isPresent() && respuesta.get() == ButtonType.OK;
    }

    @FXML
    private void cancelarSeleccion(ActionEvent event) {
        tablaJuegos.getSelectionModel().clearSelection();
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
        juegoSeleccionado = null;
        mostrarBoton(btnAgregar, true);
        mostrarBoton(btnEliminar, false);
        mostrarBoton(btnAplicarCambios, false);
        mostrarBoton(btnCancelar, false);
        limpiarFormulario();
        actualizarEstadoRegistro();
    }

    private void limpiarFormulario() {
        cargandoDatos = true;
        txtNombreJuego.clear();
        txtJugadoresMin.clear();
        txtJugadoresMax.clear();
        txtPuntosVictoria.clear();
        cargandoDatos = false;
    }

    private void mostrarBoton(Button boton, boolean visible) {
        boton.setVisible(visible);
        boton.setManaged(visible);
    }

    private void actualizarEstadoRegistro() {
        btnAgregar.setDisable(!formularioValido());
    }

    private boolean formularioValido() {
        String nombre = txtNombreJuego.getText();
        if (nombre == null) {
            return false;
        }

        String limpio = nombre.trim();
        if (limpio.isEmpty() || existeNombreJuego(limpio)) {
            return false;
        }

        return parsearEntero(txtJugadoresMin.getText()) != null && parsearEntero(txtJugadoresMax.getText()) != null && parsearEntero(txtPuntosVictoria.getText()) != null;
    }

    private boolean existeNombreJuego(String nombre) {
        for (Juego juego : juegosGuardados) {
            boolean esElMismo = juegoSeleccionado != null && juego.getId() == juegoSeleccionado.getId();
            if (!esElMismo && juego.getNombre().equalsIgnoreCase(nombre)) {
                return true;
            }
        }
        return false;
    }

    private Integer parsearEntero(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void actualizarTabla() {
        try {
            juegosGuardados.clear();
            juegosGuardados.addAll(repository.listarJuegos());
            tablaJuegos.getItems().setAll(juegosGuardados);
        } catch (RuntimeException e) {
            System.err.println("No se pudieron cargar los juegos: " + e.getMessage());
            tablaJuegos.getItems().clear();
        }
    }

    private String mensajeError(RuntimeException e) {
        String detalle = e.getMessage() != null ? e.getMessage() : "Error desconocido.";
        if (detalle.contains("Duplicate entry")) {
            return "Ya existe un juego registrado con ese nombre.";
        }
        return detalle;
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Error");
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}