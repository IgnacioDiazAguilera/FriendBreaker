package pib.friendbreaker.controllers;

import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Objects;

public class JugadoresController {

    // =========================================================================
    // 1. COMPONENTES DE LA INTERFAZ (@FXML)
    // =========================================================================

    // Botones de la barra de herramientas (ToolBar)
    @FXML private Button btnAgregar;
    @FXML private Button btnEliminar;
    @FXML private Button btnAplicarCambios;
    @FXML private Button btnCancelar;

    // Controles del formulario de registro/edición
    @FXML private TextField txtNickname;

    // Tabla de jugadores y sus columnas
    @FXML private TableView<JugadorTemporal> tablaJugadores;
    @FXML private TableColumn<JugadorTemporal, String> colNickname;

    // =========================================================================
    // 2. MODELO TEMPORAL Y ESTADO EN MEMORIA
    // =========================================================================

    /** Estructura inmutable que representa cada jugador guardado en memoria. */
    public record JugadorTemporal(String nickname) {}

    private final ArrayList<JugadorTemporal> jugadoresGuardados = new ArrayList<>();

    private JugadorTemporal jugadorSeleccionado = null;
    private boolean cargandoDatos = false; // Evita disparar validaciones mientras se rellena el formulario

    // =========================================================================
    // 3. INICIALIZACIÓN Y CONFIGURACIÓN DE LA VISTA
    // =========================================================================

    /**
     * Punto de entrada automático al cargar Jugadores.fxml.
     */
    @FXML
    public void initialize() {
        configurarTabla();
        configurarSeleccionTabla();
        configurarListenersDeCambios();
        actualizarTabla();
        volverAModoAgregar();
    }

    /**
     * Vincula la columna con JugadorTemporal y limpia la selección al hacer clic en una fila vacía.
     * Llamada desde: initialize()
     */
    private void configurarTabla() {
        colNickname.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().nickname()));

        tablaJugadores.setRowFactory(tv -> {
            TableRow<JugadorTemporal> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (row.isEmpty()) {
                    tablaJugadores.getSelectionModel().clearSelection();
                }
            });
            return row;
        });
    }

    /**
     * Escucha la selección de filas en la tabla para alternar entre modo Agregar y modo Edición.
     * Llamada desde: initialize()
     * Usa internamente: volverAModoAgregar(), cargarJugadorEnFormulario(), mostrarBoton()
     */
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

    /**
     * Escucha cambios en el campo de texto para validar y detectar ediciones en tiempo real.
     * Llamada desde: initialize()
     * Usa internamente: actualizarEstadoRegistro(), verificarCambios()
     */
    private void configurarListenersDeCambios() {
        txtNickname.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!cargandoDatos) {
                actualizarEstadoRegistro();
                verificarCambios();
            }
        });
    }

    // =========================================================================
    // 4. EVENTOS DE LOS BOTONES (@FXML)
    // =========================================================================

    /**
     * Registra un nuevo jugador en la lista temporal y limpia el formulario.
     * Usa internamente: formularioValido(), actualizarTabla(), limpiarFormulario(), actualizarEstadoRegistro()
     */
    @FXML
    private void agregarJugador(ActionEvent event) {
        if (!formularioValido()) {
            return;
        }

        String nickname = txtNickname.getText().trim();
        jugadoresGuardados.add(new JugadorTemporal(nickname));

        actualizarTabla();
        limpiarFormulario();
        actualizarEstadoRegistro();
    }

    /**
     * Guarda la modificación del nickname sobre el jugador seleccionado.
     * Usa internamente: formularioValido(), actualizarTabla(), volverAModoAgregar()
     */
    @FXML
    private void aplicarCambios(ActionEvent event) {
        if (jugadorSeleccionado == null || !formularioValido()) {
            return;
        }

        String nickname = txtNickname.getText().trim();
        int indice = jugadoresGuardados.indexOf(jugadorSeleccionado);

        if (indice != -1) {
            jugadoresGuardados.set(indice, new JugadorTemporal(nickname));
            actualizarTabla();
            volverAModoAgregar();
        }
    }

    /**
     * Elimina el jugador seleccionado de la lista temporal.
     * Usa internamente: actualizarTabla(), volverAModoAgregar()
     */
    @FXML
    private void borrarJugador(ActionEvent event) {
        if (jugadorSeleccionado == null) {
            return;
        }

        jugadoresGuardados.remove(jugadorSeleccionado);
        actualizarTabla();
        volverAModoAgregar();
    }

    /**
     * Deselecciona la fila activa en la tabla y vuelve al modo Agregar.
     */
    @FXML
    private void cancelarSeleccion(ActionEvent event) {
        tablaJugadores.getSelectionModel().clearSelection();
    }

    /**
     * Regresa a la pantalla del menú principal conservando el tamaño actual de la ventana.
     */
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

    // =========================================================================
    // 5. LÓGICA DE NEGOCIO, VALIDACIONES Y CONTROL DE ESTADO
    // =========================================================================

    /**
     * Restaura la barra de herramientas y el formulario al estado inicial de registro.
     * Llamada desde: initialize(), configurarSeleccionTabla(), aplicarCambios(), borrarJugador()
     * Usa internamente: mostrarBoton(), limpiarFormulario(), actualizarEstadoRegistro()
     */
    private void volverAModoAgregar() {
        jugadorSeleccionado = null;
        mostrarBoton(btnAgregar, true);
        mostrarBoton(btnEliminar, false);
        mostrarBoton(btnAplicarCambios, false);
        mostrarBoton(btnCancelar, false);
        limpiarFormulario();
        actualizarEstadoRegistro();
    }

    /**
     * Rellena el campo de texto con el nickname del jugador seleccionado en la tabla.
     * Llamada desde: configurarSeleccionTabla()
     */
    private void cargarJugadorEnFormulario(JugadorTemporal jugador) {
        cargandoDatos = true;
        txtNickname.setText(jugador.nickname());
        cargandoDatos = false;
    }

    /**
     * Muestra el botón "Aplicar cambios" solo si el nickname cambió y es válido.
     * Llamada desde: configurarListenersDeCambios()
     * Usa internamente: formularioValido(), mostrarBoton()
     */
    private void verificarCambios() {
        if (cargandoDatos || jugadorSeleccionado == null) {
            return;
        }

        String nicknameActual = txtNickname.getText() != null ? txtNickname.getText().trim() : "";
        boolean huboCambio = !Objects.equals(nicknameActual, jugadorSeleccionado.nickname());

        mostrarBoton(btnAplicarCambios, huboCambio && formularioValido());
    }

    /**
     * Habilita o deshabilita el botón Agregar según la validez del formulario.
     * Llamada desde: volverAModoAgregar(), agregarJugador(), configurarListenersDeCambios()
     * Usa internamente: formularioValido()
     */
    private void actualizarEstadoRegistro() {
        btnAgregar.setDisable(!formularioValido());
    }

    /**
     * Comprueba que el nickname no esté vacío ni repetido en la lista de jugadores.
     * Llamada desde: actualizarEstadoRegistro(), verificarCambios(), agregarJugador(), aplicarCambios()
     * Usa internamente: existeNickname()
     */
    private boolean formularioValido() {
        String nickname = txtNickname.getText();
        if (nickname == null || nickname.trim().isEmpty()) {
            return false;
        }

        return !existeNickname(nickname.trim());
    }

    /**
     * Verifica si ya existe otro jugador registrado con el mismo nickname (ignorando mayúsculas/minúsculas).
     * Llamada desde: formularioValido()
     */
    private boolean existeNickname(String nickname) {
        for (JugadorTemporal jugador : jugadoresGuardados) {
            if (jugador != jugadorSeleccionado && jugador.nickname().equalsIgnoreCase(nickname)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Limpia el campo de texto del formulario.
     * Llamada desde: agregarJugador(), volverAModoAgregar()
     */
    private void limpiarFormulario() {
        cargandoDatos = true;
        txtNickname.clear();
        cargandoDatos = false;
    }

    /**
     * Sincroniza la tabla visual con el ArrayList jugadoresGuardados.
     * Llamada desde: initialize(), agregarJugador(), aplicarCambios(), borrarJugador()
     */
    private void actualizarTabla() {
        tablaJugadores.getItems().setAll(jugadoresGuardados);
    }

    /**
     * Muestra u oculta un botón y ajusta su espacio ocupado dentro de la ToolBar.
     * Llamada desde: configurarSeleccionTabla(), verificarCambios(), volverAModoAgregar()
     */
    private void mostrarBoton(Button boton, boolean visible) {
        boton.setVisible(visible);
        boton.setManaged(visible);
    }
}