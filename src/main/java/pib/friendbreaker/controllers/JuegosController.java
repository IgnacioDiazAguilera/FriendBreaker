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

public class JuegosController {

    // =========================================================================
    // 1. COMPONENTES DE LA INTERFAZ (@FXML)
    // =========================================================================

    // Botones de la barra de herramientas (ToolBar)
    @FXML private Button btnAgregar;
    @FXML private Button btnEliminar;
    @FXML private Button btnAplicarCambios;
    @FXML private Button btnCancelar;

    // Controles del formulario de registro/edición
    @FXML private TextField txtNombreJuego;
    @FXML private TextField txtJugadoresMin;
    @FXML private TextField txtJugadoresMax;
    @FXML private TextField txtPuntosVictoria;

    // Tabla de juegos y sus columnas
    @FXML private TableView<JuegoTemporal> tablaJuegos;
    @FXML private TableColumn<JuegoTemporal, String> colNombre;
    @FXML private TableColumn<JuegoTemporal, String> colMinJugadores;
    @FXML private TableColumn<JuegoTemporal, String> colMaxJugadores;
    @FXML private TableColumn<JuegoTemporal, String> colPuntosVictoria;

    // =========================================================================
    // 2. MODELO TEMPORAL Y ESTADO EN MEMORIA
    // =========================================================================

    /** Estructura inmutable que representa cada juego guardado en memoria. */
    public record JuegoTemporal(
            String nombre,
            int jugadoresMinimos,
            int jugadoresMaximos,
            int puntosVictoria
    ) {}

    private final ArrayList<JuegoTemporal> juegosGuardados = new ArrayList<>();

    private JuegoTemporal juegoSeleccionado = null;
    private boolean cargandoDatos = false; // Evita falsos positivos al cargar un juego en el formulario

    // =========================================================================
    // 3. INICIALIZACIÓN Y CONFIGURACIÓN DE LA VISTA
    // =========================================================================

    /**
     * Punto de entrada automático al cargar Juegos.fxml.
     */
    @FXML
    public void initialize() {
        configurarTabla();
        configurarCamposNumericos();
        configurarSeleccionTabla();
        configurarListenersDeCambios();
        actualizarTabla();
        volverAModoAgregar();
    }

    /**
     * Vincula las columnas con JuegoTemporal y limpia la selección si se hace clic en espacio vacío.
     * Llamada desde: initialize()
     */
    private void configurarTabla() {
        colNombre.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().nombre()));
        colMinJugadores.setCellValueFactory(data ->
                new SimpleStringProperty(String.valueOf(data.getValue().jugadoresMinimos()))
        );
        colMaxJugadores.setCellValueFactory(data ->
                new SimpleStringProperty(String.valueOf(data.getValue().jugadoresMaximos()))
        );
        colPuntosVictoria.setCellValueFactory(data ->
                new SimpleStringProperty(String.valueOf(data.getValue().puntosVictoria()))
        );

        tablaJuegos.setRowFactory(tv -> {
            TableRow<JuegoTemporal> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (row.isEmpty()) {
                    tablaJuegos.getSelectionModel().clearSelection();
                }
            });
            return row;
        });
    }

    /**
     * Restringe los campos de jugadores y puntos de victoria para aceptar únicamente números enteros.
     * Llamada desde: initialize()
     * Usa internamente: aplicarFiltroEntero()
     */
    private void configurarCamposNumericos() {
        aplicarFiltroEntero(txtJugadoresMin);
        aplicarFiltroEntero(txtJugadoresMax);
        aplicarFiltroEntero(txtPuntosVictoria);
    }

    /**
     * Escucha la selección de filas en la tabla para alternar entre modo Agregar y modo Edición.
     * Llamada desde: initialize()
     * Usa internamente: volverAModoAgregar(), cargarJuegoEnFormulario(), mostrarBoton()
     */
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

    /**
     * Escucha cambios en todos los campos del formulario para validar y detectar ediciones.
     * Llamada desde: initialize()
     * Usa internamente: actualizarEstadoRegistro(), verificarCambios()
     */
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

    // =========================================================================
    // 4. EVENTOS DE LOS BOTONES (@FXML)
    // =========================================================================

    /**
     * Agrega un nuevo juego a la lista temporal y limpia el formulario.
     * Usa internamente: formularioValido(), construirJuegoDesdeFormulario(),
     *                   actualizarTabla(), limpiarFormulario(), actualizarEstadoRegistro()
     */
    @FXML
    private void agregarJuego(ActionEvent event) {
        if (!formularioValido()) {
            return;
        }

        juegosGuardados.add(construirJuegoDesdeFormulario());
        actualizarTabla();
        limpiarFormulario();
        actualizarEstadoRegistro();
    }

    /**
     * Guarda las modificaciones realizadas sobre el juego seleccionado.
     * Usa internamente: formularioValido(), construirJuegoDesdeFormulario(),
     *                   actualizarTabla(), volverAModoAgregar()
     */
    @FXML
    private void aplicarCambios(ActionEvent event) {
        if (juegoSeleccionado == null || !formularioValido()) {
            return;
        }

        int indice = juegosGuardados.indexOf(juegoSeleccionado);
        if (indice != -1) {
            juegosGuardados.set(indice, construirJuegoDesdeFormulario());
            actualizarTabla();
            volverAModoAgregar();
        }
    }

    /**
     * Elimina el juego seleccionado de la lista temporal.
     * Usa internamente: actualizarTabla(), volverAModoAgregar()
     */
    @FXML
    private void borrarJuego(ActionEvent event) {
        if (juegoSeleccionado == null) {
            return;
        }

        juegosGuardados.remove(juegoSeleccionado);
        actualizarTabla();
        volverAModoAgregar();
    }

    /**
     * Deselecciona la fila activa en la tabla y vuelve al modo Agregar.
     */
    @FXML
    private void cancelarSeleccion(ActionEvent event) {
        tablaJuegos.getSelectionModel().clearSelection();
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
     * Llamada desde: initialize(), configurarSeleccionTabla(), aplicarCambios(), borrarJuego()
     * Usa internamente: mostrarBoton(), limpiarFormulario(), actualizarEstadoRegistro()
     */
    private void volverAModoAgregar() {
        juegoSeleccionado = null;
        mostrarBoton(btnAgregar, true);
        mostrarBoton(btnEliminar, false);
        mostrarBoton(btnAplicarCambios, false);
        mostrarBoton(btnCancelar, false);
        limpiarFormulario();
        actualizarEstadoRegistro();
    }

    /**
     * Rellena el formulario con los datos del juego seleccionado en la tabla.
     * Llamada desde: configurarSeleccionTabla()
     */
    private void cargarJuegoEnFormulario(JuegoTemporal juego) {
        cargandoDatos = true;
        txtNombreJuego.setText(juego.nombre());
        txtJugadoresMin.setText(String.valueOf(juego.jugadoresMinimos()));
        txtJugadoresMax.setText(String.valueOf(juego.jugadoresMaximos()));
        txtPuntosVictoria.setText(String.valueOf(juego.puntosVictoria()));
        cargandoDatos = false;
    }

    /**
     * Muestra el botón "Aplicar cambios" solo si el usuario modificó algún dato y el formulario es válido.
     * Llamada desde: configurarListenersDeCambios()
     * Usa internamente: formularioValido(), construirJuegoDesdeFormulario(), mostrarBoton()
     */
    private void verificarCambios() {
        if (cargandoDatos || juegoSeleccionado == null) {
            return;
        }

        if (!formularioValido()) {
            mostrarBoton(btnAplicarCambios, false);
            return;
        }

        boolean huboCambio = !Objects.equals(construirJuegoDesdeFormulario(), juegoSeleccionado);
        mostrarBoton(btnAplicarCambios, huboCambio);
    }

    /**
     * Habilita o deshabilita el botón Agregar según la validez del formulario.
     * Llamada desde: volverAModoAgregar(), agregarJuego(), configurarListenersDeCambios()
     * Usa internamente: formularioValido()
     */
    private void actualizarEstadoRegistro() {
        btnAgregar.setDisable(!formularioValido());
    }

    /**
     * Comprueba que todos los campos estén completos y que los rangos numéricos sean coherentes:
     * - Nombre no vacío
     * - Jugadores mínimos >= 1
     * - Jugadores máximos >= jugadores mínimos
     * - Puntos de victoria >= 0
     * Llamada desde: actualizarEstadoRegistro(), verificarCambios(), agregarJuego(), aplicarCambios()
     * Usa internamente: parsearEntero()
     */
    private boolean formularioValido() {
        String nombre = txtNombreJuego.getText();
        if (nombre == null || nombre.trim().isEmpty()) {
            return false;
        }

        Integer min = parsearEntero(txtJugadoresMin.getText());
        Integer max = parsearEntero(txtJugadoresMax.getText());
        Integer puntos = parsearEntero(txtPuntosVictoria.getText());

        if (min == null || max == null || puntos == null) {
            return false;
        }

        return min >= 1 && max >= min && puntos >= 0;
    }

    /**
     * Construye una instancia de JuegoTemporal a partir de los valores validados del formulario.
     * Llamada desde: agregarJuego(), aplicarCambios(), verificarCambios()
     */
    private JuegoTemporal construirJuegoDesdeFormulario() {
        return new JuegoTemporal(
                txtNombreJuego.getText().trim(),
                Integer.parseInt(txtJugadoresMin.getText().trim()),
                Integer.parseInt(txtJugadoresMax.getText().trim()),
                Integer.parseInt(txtPuntosVictoria.getText().trim())
        );
    }

    /**
     * Convierte un texto en Integer de forma segura, devolviendo null si está vacío o excede el rango int.
     * Llamada desde: formularioValido()
     */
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

    /**
     * Aplica un TextFormatter para impedir que se escriban letras o símbolos en un TextField.
     * Llamada desde: configurarCamposNumericos()
     */
    private void aplicarFiltroEntero(TextField campo) {
        campo.setTextFormatter(new TextFormatter<>(change ->
                change.getControlNewText().matches("\\d*") ? change : null
        ));
    }

    /**
     * Limpia todos los campos de texto del formulario.
     * Llamada desde: agregarJuego(), volverAModoAgregar()
     */
    private void limpiarFormulario() {
        cargandoDatos = true;
        txtNombreJuego.clear();
        txtJugadoresMin.clear();
        txtJugadoresMax.clear();
        txtPuntosVictoria.clear();
        cargandoDatos = false;
    }

    /**
     * Sincroniza la tabla visual con el ArrayList juegosGuardados.
     * Llamada desde: initialize(), agregarJuego(), aplicarCambios(), borrarJuego()
     */
    private void actualizarTabla() {
        tablaJuegos.getItems().setAll(juegosGuardados);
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