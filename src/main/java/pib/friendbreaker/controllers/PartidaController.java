package pib.friendbreaker.controllers;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class PartidaController {

    // =========================================================================
    // 1. COMPONENTES DE LA INTERFAZ (@FXML)
    // =========================================================================

    // Botones de la barra de herramientas (ToolBar)
    @FXML private Button btnAgregar;
    @FXML private Button btnEliminar;
    @FXML private Button btnAplicarCambios;
    @FXML private Button btnCancelar;

    // Controles del formulario de registro/edición
    @FXML private ComboBox<String> idTipoJuego;
    @FXML private ComboBox<String> cbJuego;
    @FXML private MenuButton menuJugadores;
    @FXML private ComboBox<String> cbGanador;

    // Tabla de partidas y sus columnas
    @FXML private TableView<PartidaTemporal> tablaPartidas;
    @FXML private TableColumn<PartidaTemporal, String> colId;
    @FXML private TableColumn<PartidaTemporal, String> colTipo;
    @FXML private TableColumn<PartidaTemporal, String> colJuego;
    @FXML private TableColumn<PartidaTemporal, String> colNumJugadores;
    @FXML private TableColumn<PartidaTemporal, String> colGanador;

    // Etiqueta inferior izquierda de estado
    @FXML private Label lblEstadoEdicion;

    // =========================================================================
    // 2. MODELO TEMPORAL Y ESTADO EN MEMORIA
    // =========================================================================

    /** Estructura inmutable que representa cada fila de la tabla en memoria. */
    public record PartidaTemporal(
            int id,
            String tipoJuego,
            String juego,
            List<String> jugadores,
            String ganador
    ) {}

    private final ArrayList<String> jugadoresRegistrados = new ArrayList<>(
            List.of("Sin nombre 1", "Sin nombre 2", "Sin nombre 3")
    );
    private final ArrayList<PartidaTemporal> partidasGuardadas = new ArrayList<>();
    private final ArrayList<CheckBox> checkBoxesJugadores = new ArrayList<>();

    private PartidaTemporal partidaSeleccionada = null;
    private boolean cargandoDatos = false; // Evita disparar validaciones mientras se rellena el formulario

    // =========================================================================
    // 3. INICIALIZACIÓN Y CONFIGURACIÓN DE LA VISTA
    // =========================================================================

    /**
     * Punto de entrada automático al cargar Partida.fxml.
     * Ordena toda la configuración inicial de la pantalla.
     */
    @FXML
    public void initialize() {
        configurarTabla();
        configurarComboBoxes();
        cargarMenuJugadores();
        cargarTiposJuego();
        configurarSeleccionTabla();
        configurarListenersDeCambios();
        actualizarTabla();
        volverAModoAgregar();
    }

    /**
     * Enlaza las columnas de la tabla con PartidaTemporal, resalta visualmente
     * la fila seleccionada y deselecciona al hacer clic en una fila vacía.
     * Llamada desde: initialize()
     */
    private void configurarTabla() {
        colId.setCellValueFactory(data ->
                new SimpleStringProperty(String.valueOf(data.getValue().id()))
        );
        colTipo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().tipoJuego()));
        colJuego.setCellValueFactory(data -> {
            String juego = data.getValue().juego();
            return new SimpleStringProperty(juego != null ? juego : "-");
        });
        colNumJugadores.setCellValueFactory(data ->
                new SimpleStringProperty(String.valueOf(data.getValue().jugadores().size()))
        );
        colGanador.setCellValueFactory(data -> {
            String ganador = data.getValue().ganador();
            return new SimpleStringProperty(ganador != null ? ganador : "-");
        });

        tablaPartidas.setRowFactory(tv -> {
            TableRow<PartidaTemporal> row = new TableRow<>();

            // Resalta con fondo azul intenso y borde izquierdo brillante la fila seleccionada
            Runnable actualizarEstiloFila = () -> {
                if (row.isEmpty() || !row.isSelected()) {
                    row.setStyle("");
                } else {
                    row.setStyle("-fx-background-color: #2563eb; -fx-border-color: #93c5fd; -fx-border-width: 0 0 0 4;");
                }
            };

            row.selectedProperty().addListener((obs, oldVal, newVal) -> actualizarEstiloFila.run());
            row.emptyProperty().addListener((obs, oldVal, newVal) -> actualizarEstiloFila.run());

            row.setOnMouseClicked(event -> {
                if (row.isEmpty()) {
                    tablaPartidas.getSelectionModel().clearSelection();
                }
            });

            return row;
        });
    }

    /**
     * Crea los CheckBox dentro del MenuButton de jugadores sin que se cierre al marcarlos.
     * Llamada desde: initialize()
     * Usa internamente: actualizarComboGanador(), actualizarEstadoRegistro(), verificarCambios()
     */
    private void cargarMenuJugadores() {
        menuJugadores.getItems().clear();
        checkBoxesJugadores.clear();

        for (String jugador : jugadoresRegistrados) {
            CheckBox check = new CheckBox(jugador);
            check.selectedProperty().addListener((obs, estabaMarcado, estaMarcado) -> {
                if (!cargandoDatos) {
                    actualizarComboGanador();
                    actualizarEstadoRegistro();
                    verificarCambios();
                }
            });

            CustomMenuItem item = new CustomMenuItem(check);
            item.setHideOnClick(false);

            checkBoxesJugadores.add(check);
            menuJugadores.getItems().add(item);
        }

        actualizarComboGanador();
    }

    /**
     * Carga las modalidades disponibles en el ComboBox de tipo de juego.
     * Llamada desde: initialize()
     */
    private void cargarTiposJuego() {
        idTipoJuego.setItems(FXCollections.observableArrayList("Competitivo", "Cooperativo"));
    }

    /**
     * Escucha cuando el usuario selecciona o deselecciona una fila en la tabla
     * para alternar entre modo Registro y modo Edición, actualizando el texto inferior.
     * Llamada desde: initialize()
     * Usa internamente: volverAModoAgregar(), cargarPartidaEnFormulario(), mostrarBoton()
     */
    private void configurarSeleccionTabla() {
        tablaPartidas.getSelectionModel().selectedItemProperty().addListener((obs, anterior, nuevaSeleccion) -> {
            if (nuevaSeleccion == null) {
                volverAModoAgregar();
            } else {
                partidaSeleccionada = nuevaSeleccion;
                cargarPartidaEnFormulario(nuevaSeleccion);

                lblEstadoEdicion.setText("Editando partida " + nuevaSeleccion.id());
                lblEstadoEdicion.setVisible(true);

                mostrarBoton(btnAgregar, false);
                mostrarBoton(btnEliminar, true);
                mostrarBoton(btnAplicarCambios, false);
                mostrarBoton(btnCancelar, true);
            }
        });
    }

    /**
     * Detecta cambios en tiempo real sobre los ComboBox del formulario.
     * Llamada desde: initialize()
     * Usa internamente: actualizarEstadoGanador(), actualizarEstadoRegistro(), verificarCambios()
     */
    private void configurarListenersDeCambios() {
        idTipoJuego.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (!cargandoDatos) {
                actualizarEstadoGanador();
                actualizarEstadoRegistro();
                verificarCambios();
            }
        });

        cbJuego.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (!cargandoDatos) {
                actualizarEstadoRegistro();
                verificarCambios();
            }
        });

        cbGanador.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (!cargandoDatos) {
                actualizarEstadoRegistro();
                verificarCambios();
            }
        });
    }

    /**
     * Configura todos los ComboBox del formulario para que conserven su promptText
     * después de limpiar o reiniciar su selección.
     * Llamada desde: initialize()
     * Usa internamente: configurarPromptComboBox()
     */
    private void configurarComboBoxes() {
        configurarPromptComboBox(idTipoJuego);
        configurarPromptComboBox(cbJuego);
        configurarPromptComboBox(cbGanador);
    }

    /**
     * Asigna un buttonCell personalizado que vuelve a mostrar el promptText
     * cada vez que el valor del ComboBox pasa a null.
     * Llamada desde: configurarComboBoxes()
     */
    private void configurarPromptComboBox(ComboBox<String> combo) {
        combo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(combo.getPromptText());
                } else {
                    setText(item);
                }
            }
        });
    }

    // =========================================================================
    // 4. EVENTOS DE LOS BOTONES (@FXML)
    // =========================================================================

    /**
     * Registra una nueva partida con ID correlativo en el ArrayList y refresca la vista.
     * Usa internamente: formularioValido(), esCooperativo(), obtenerJugadoresSeleccionados(),
     *                   actualizarTabla(), limpiarFormulario(), actualizarEstadoRegistro()
     */
    @FXML
    private void agregarPartida(ActionEvent event) {
        if (!formularioValido()) {
            return;
        }

        int nuevoId = partidasGuardadas.size() + 1;
        String tipoJuego = idTipoJuego.getValue();
        String juego = cbJuego.getValue();
        String ganador = esCooperativo() ? null : cbGanador.getValue();
        ArrayList<String> seleccionados = obtenerJugadoresSeleccionados();

        partidasGuardadas.add(new PartidaTemporal(nuevoId, tipoJuego, juego, seleccionados, ganador));
        actualizarTabla();
        limpiarFormulario();
        actualizarEstadoRegistro();
    }

    /**
     * Sobrescribe la partida seleccionada conservando su ID actual.
     * Usa internamente: formularioValido(), esCooperativo(), obtenerJugadoresSeleccionados(),
     *                   actualizarTabla(), volverAModoAgregar()
     */
    @FXML
    private void aplicarCambios(ActionEvent event) {
        if (partidaSeleccionada == null || !formularioValido()) {
            return;
        }

        int idActual = partidaSeleccionada.id();
        String tipoJuego = idTipoJuego.getValue();
        String juego = cbJuego.getValue();
        String ganador = esCooperativo() ? null : cbGanador.getValue();
        ArrayList<String> seleccionados = obtenerJugadoresSeleccionados();

        int indice = partidasGuardadas.indexOf(partidaSeleccionada);
        if (indice != -1) {
            partidasGuardadas.set(indice, new PartidaTemporal(idActual, tipoJuego, juego, seleccionados, ganador));
            actualizarTabla();
            volverAModoAgregar();
        }
    }

    /**
     * Elimina la partida seleccionada, reordena los IDs de las filas restantes y actualiza la tabla.
     * Usa internamente: recalcularIds(), actualizarTabla(), volverAModoAgregar()
     */
    @FXML
    private void borrarPartida(ActionEvent event) {
        if (partidaSeleccionada == null) {
            return;
        }

        partidasGuardadas.remove(partidaSeleccionada);
        recalcularIds();
        actualizarTabla();
        volverAModoAgregar();
    }

    /**
     * Limpia la selección de la tabla, disparando automáticamente volverAModoAgregar().
     */
    @FXML
    private void cancelarSeleccion(ActionEvent event) {
        tablaPartidas.getSelectionModel().clearSelection();
    }

    /**
     * Regresa al menú principal conservando el tamaño actual de la ventana.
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
     * Restaura la interfaz al estado inicial (solo botón Agregar visible, formulario limpio
     * y texto inferior de edición oculto).
     * Llamada desde: initialize(), configurarSeleccionTabla(), aplicarCambios(), borrarPartida()
     * Usa internamente: mostrarBoton(), limpiarFormulario(), actualizarEstadoRegistro()
     */
    private void volverAModoAgregar() {
        partidaSeleccionada = null;
        lblEstadoEdicion.setText("");
        lblEstadoEdicion.setVisible(false);

        mostrarBoton(btnAgregar, true);
        mostrarBoton(btnEliminar, false);
        mostrarBoton(btnAplicarCambios, false);
        mostrarBoton(btnCancelar, false);
        limpiarFormulario();
        actualizarEstadoRegistro();
    }

    /**
     * Reasigna los IDs de forma consecutiva (1, 2, 3...) tras eliminar una partida.
     * Llamada desde: borrarPartida()
     */
    private void recalcularIds() {
        for (int i = 0; i < partidasGuardadas.size(); i++) {
            PartidaTemporal actual = partidasGuardadas.get(i);
            int idCorrelativo = i + 1;
            if (actual.id() != idCorrelativo) {
                partidasGuardadas.set(i, new PartidaTemporal(
                        idCorrelativo,
                        actual.tipoJuego(),
                        actual.juego(),
                        actual.jugadores(),
                        actual.ganador()
                ));
            }
        }
    }

    /**
     * Rellena el formulario con los datos de la fila seleccionada sin activar alertas de cambio.
     * Llamada desde: configurarSeleccionTabla()
     * Usa internamente: actualizarEstadoGanador(), actualizarComboGanador(), esCooperativo()
     */
    private void cargarPartidaEnFormulario(PartidaTemporal partida) {
        cargandoDatos = true;

        idTipoJuego.setValue(partida.tipoJuego());
        cbJuego.setValue(partida.juego());

        for (CheckBox check : checkBoxesJugadores) {
            check.setSelected(partida.jugadores().contains(check.getText()));
        }

        actualizarEstadoGanador();
        actualizarComboGanador();

        if (!esCooperativo()) {
            cbGanador.setValue(partida.ganador());
        }

        cargandoDatos = false;
    }

    /**
     * Compara el formulario actual contra la partida seleccionada y muestra "Aplicar cambios"
     * únicamente si hubo una modificación real y los datos son válidos.
     * Llamada desde: cargarMenuJugadores(), configurarListenersDeCambios()
     * Usa internamente: esCooperativo(), obtenerJugadoresSeleccionados(), formularioValido(), mostrarBoton()
     */
    private void verificarCambios() {
        if (cargandoDatos || partidaSeleccionada == null) {
            return;
        }

        String ganadorActual = esCooperativo() ? null : cbGanador.getValue();

        boolean huboCambio = !Objects.equals(idTipoJuego.getValue(), partidaSeleccionada.tipoJuego())
                || !Objects.equals(cbJuego.getValue(), partidaSeleccionada.juego())
                || !Objects.equals(obtenerJugadoresSeleccionados(), partidaSeleccionada.jugadores())
                || !Objects.equals(ganadorActual, partidaSeleccionada.ganador());

        mostrarBoton(btnAplicarCambios, huboCambio && formularioValido());
    }

    /**
     * Habilita o deshabilita el botón Agregar según si el formulario está completo.
     * Llamada desde: volverAModoAgregar(), agregarPartida(), listeners de formulario
     * Usa internamente: formularioValido()
     */
    private void actualizarEstadoRegistro() {
        btnAgregar.setDisable(!formularioValido());
    }

    /**
     * Verifica que todos los campos obligatorios estén completos según el tipo de juego.
     * Llamada desde: actualizarEstadoRegistro(), verificarCambios(), agregarPartida(), aplicarCambios()
     * Usa internamente: obtenerJugadoresSeleccionados(), esCooperativo()
     */
    private boolean formularioValido() {
        boolean tipoValido = idTipoJuego.getValue() != null;
        boolean juegoValido = cbJuego.getItems().isEmpty() || cbJuego.getValue() != null;
        boolean jugadoresValidos = !obtenerJugadoresSeleccionados().isEmpty();
        boolean ganadorValido = esCooperativo() || cbGanador.getValue() != null;

        return tipoValido && juegoValido && jugadoresValidos && ganadorValido;
    }

    /**
     * Deshabilita y limpia el selector de ganador si la partida es Cooperativa.
     * Llamada desde: configurarListenersDeCambios(), cargarPartidaEnFormulario(), limpiarFormulario()
     * Usa internamente: esCooperativo()
     */
    private void actualizarEstadoGanador() {
        boolean cooperativo = esCooperativo();
        cbGanador.setDisable(cooperativo);

        if (cooperativo) {
            cbGanador.setValue(null);
        }
    }

    /**
     * Comprueba si la modalidad seleccionada actualmente es "Cooperativo".
     * Llamada desde: actualizarEstadoGanador(), formularioValido(), verificarCambios(),
     *                actualizarComboGanador(), cargarPartidaEnFormulario(), agregarPartida(), aplicarCambios()
     */
    private boolean esCooperativo() {
        return "Cooperativo".equals(idTipoJuego.getValue());
    }

    /**
     * Sincroniza las opciones de cbGanador para mostrar solo los jugadores marcados
     * y actualiza el texto resumen del MenuButton.
     * Llamada desde: cargarMenuJugadores(), cargarPartidaEnFormulario(), limpiarFormulario()
     * Usa internamente: obtenerJugadoresSeleccionados(), esCooperativo()
     */
    private void actualizarComboGanador() {
        String ganadorPrevio = cbGanador.getValue();
        ArrayList<String> seleccionados = obtenerJugadoresSeleccionados();

        ObservableList<String> opcionesGanador = FXCollections.observableArrayList(seleccionados);
        cbGanador.setItems(opcionesGanador);

        if (!esCooperativo() && ganadorPrevio != null && seleccionados.contains(ganadorPrevio)) {
            cbGanador.setValue(ganadorPrevio);
        } else {
            cbGanador.setValue(null);
        }

        menuJugadores.setText(seleccionados.isEmpty() ? "Seleccionar Jugadores" : seleccionados.size() + " jugador(es)");
    }

    /**
     * Devuelve una lista con los nombres de los CheckBox marcados en menuJugadores.
     * Llamada desde: actualizarComboGanador(), formularioValido(), verificarCambios(),
     *                agregarPartida(), aplicarCambios()
     */
    private ArrayList<String> obtenerJugadoresSeleccionados() {
        ArrayList<String> seleccionados = new ArrayList<>();
        for (CheckBox check : checkBoxesJugadores) {
            if (check.isSelected()) {
                seleccionados.add(check.getText());
            }
        }
        return seleccionados;
    }

    /**
     * Reinicia todos los controles del formulario a su estado vacío.
     * Llamada desde: agregarPartida(), volverAModoAgregar()
     * Usa internamente: actualizarEstadoGanador(), actualizarComboGanador()
     */
    private void limpiarFormulario() {
        cargandoDatos = true;
        idTipoJuego.setValue(null);
        cbJuego.setValue(null);
        for (CheckBox check : checkBoxesJugadores) {
            check.setSelected(false);
        }
        actualizarEstadoGanador();
        actualizarComboGanador();
        cargandoDatos = false;
    }

    /**
     * Refresca los elementos visibles del TableView desde la lista en memoria.
     * Llamada desde: initialize(), agregarPartida(), aplicarCambios(), borrarPartida()
     */
    private void actualizarTabla() {
        tablaPartidas.getItems().setAll(partidasGuardadas);
    }

    /**
     * Controla la visibilidad y el espacio ocupado de un botón dentro de la ToolBar.
     * Llamada desde: configurarSeleccionTabla(), verificarCambios(), volverAModoAgregar()
     */
    private void mostrarBoton(Button boton, boolean visible) {
        boton.setVisible(visible);
        boton.setManaged(visible);
    }
}