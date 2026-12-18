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
import pib.friendbreaker.model.Juego;
import pib.friendbreaker.model.Jugador;
import pib.friendbreaker.model.Partida;
import pib.friendbreaker.model.PartidaCompetitiva;
import pib.friendbreaker.model.PartidaCooperativa;
import pib.friendbreaker.repository.Repository;

import java.io.IOException;
import java.util.*;
import java.util.function.Function;

public class PartidaController {

    // 1. Componentes @FXML
    @FXML private Button btnAgregar;
    @FXML private Button btnEliminar;
    @FXML private Button btnAplicarCambios;
    @FXML private Button btnCancelar;
    @FXML private ComboBox<String> cbFiltroTipo;
    @FXML private TextField txtBuscar;

    @FXML private ComboBox<String> idTipoJuego;
    @FXML private ComboBox<String> cbEstado;
    @FXML private ComboBox<Juego> cbJuego;
    @FXML private MenuButton menuJugadores;
    @FXML private ComboBox<Object> cbGanador;
    @FXML private ComboBox<String> cbDificultad;
    @FXML private TextArea txtComentario;

    @FXML private TableView<Partida> tablaPartidas;
    @FXML private TableColumn<Partida, String> colId;
    @FXML private TableColumn<Partida, String> colTipo;
    @FXML private TableColumn<Partida, String> colEstado;
    @FXML private TableColumn<Partida, String> colJuego;
    @FXML private TableColumn<Partida, String> colNumJugadores;
    @FXML private TableColumn<Partida, String> colGanador;
    @FXML private TableColumn<Partida, String> colDificultad;
    @FXML private TableColumn<Partida, String> colComentario;

    @FXML private Label lblEstadoEdicion;

    // 2. Opciones y estado
    private static final String FILTRO_AMBOS = "Ambos";
    private static final String TIPO_COMPETITIVO = "Competitivo";
    private static final String TIPO_COOPERATIVO = "Cooperativo";

    private static final String ESTADO_TERMINADA = "Terminada";
    private static final String ESTADO_POR_JUGAR = "Por jugar";
    private static final String ESTADO_PENDIENTE = "Pendiente";

    private static final String RESULTADO_VICTORIA = "Victoria";
    private static final String RESULTADO_DERROTA = "Derrota";
    private static final List<String> OPCIONES_RESULTADO = List.of(RESULTADO_VICTORIA, RESULTADO_DERROTA);

    private static final String DIFICULTAD_FACIL = "Fácil";
    private static final String DIFICULTAD_NORMAL = "Normal";
    private static final String DIFICULTAD_DIFICIL = "Difícil";

    private final Repository repository = new Repository();
    private final ArrayList<Partida> partidasGuardadas = new ArrayList<>();
    private final LinkedHashMap<CheckBox, Jugador> checkBoxesJugadores = new LinkedHashMap<>();

    private Partida partidaSeleccionada = null;
    private boolean cargandoDatos = false;

    // 3. Inicialización
    @FXML
    public void initialize() {
        configurarTabla();
        configurarComboBoxes();
        configurarFiltroTipo();
        cargarCatalogos();
        configurarSeleccionTabla();
        configurarListenersDeCambios();
        actualizarTabla();
        volverAModoAgregar();
    }

    private void configurarTabla() {
        colId.setCellValueFactory(data ->
                new SimpleStringProperty(obtenerCodigoPartida(data.getValue()))
        );
        colTipo.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue() instanceof PartidaCompetitiva ? TIPO_COMPETITIVO : TIPO_COOPERATIVO)
        );
        colEstado.setCellValueFactory(data -> {
            String estado = data.getValue().getEstado();
            return new SimpleStringProperty(estado != null && !estado.isBlank() ? estado : "-");
        });
        colJuego.setCellValueFactory(data -> {
            Juego juego = data.getValue().getJuego();
            return new SimpleStringProperty(juego != null ? juego.getNombre() : "-");
        });
        colNumJugadores.setCellValueFactory(data ->
                new SimpleStringProperty(String.valueOf(data.getValue().getJugadores().size()))
        );
        colGanador.setCellValueFactory(data -> {
            Partida partida = data.getValue();
            if (!estaTerminada(partida)) {
                return new SimpleStringProperty("...");
            }
            if (partida instanceof PartidaCompetitiva competitiva) {
                Jugador ganador = competitiva.getGanador();
                return new SimpleStringProperty(ganador != null ? ganador.getNickname() : "...");
            } else if (partida instanceof PartidaCooperativa cooperativa) {
                return new SimpleStringProperty(cooperativa.isVictoria() ? RESULTADO_VICTORIA : RESULTADO_DERROTA);
            }
            return new SimpleStringProperty("...");
        });
        colDificultad.setCellValueFactory(data -> {
            if (data.getValue() instanceof PartidaCooperativa cooperativa) {
                String dificultad = cooperativa.getDificultad();
                return new SimpleStringProperty(dificultad != null && !dificultad.isBlank() ? dificultad : "-");
            }
            return new SimpleStringProperty("-");
        });
        colComentario.setCellValueFactory(data -> {
            if (data.getValue() instanceof PartidaCompetitiva competitiva) {
                String comentario = competitiva.getComentario();
                return new SimpleStringProperty(comentario != null && !comentario.isBlank() ? comentario : "");
            }
            return new SimpleStringProperty("-");
        });

        tablaPartidas.setRowFactory(tv -> {
            TableRow<Partida> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (row.isEmpty()) {
                    tablaPartidas.getSelectionModel().clearSelection();
                }
            });
            return row;
        });
    }

    private void configurarComboBoxes() {
        configurarComboBox(idTipoJuego, s -> s);
        configurarComboBox(cbEstado, s -> s);
        configurarComboBox(cbJuego, Juego::getNombre);
        configurarComboBox(cbGanador, item ->
                item instanceof Jugador jugador ? jugador.getNickname() : String.valueOf(item)
        );
        configurarComboBox(cbDificultad, s -> s);
        configurarComboBox(cbFiltroTipo, s -> s);
    }

    private <T> void configurarComboBox(ComboBox<T> combo, Function<T, String> textoItem) {
        combo.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : textoItem.apply(item));
            }
        });

        combo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? combo.getPromptText() : textoItem.apply(item));
            }
        });
    }

    private void configurarFiltroTipo() {
        cbFiltroTipo.setItems(FXCollections.observableArrayList(FILTRO_AMBOS, TIPO_COMPETITIVO, TIPO_COOPERATIVO));
        cbFiltroTipo.setValue(FILTRO_AMBOS);
        cbFiltroTipo.valueProperty().addListener((obs, anterior, nuevoValor) -> {
            tablaPartidas.getSelectionModel().clearSelection();
            aplicarFiltroTabla();
        });
        txtBuscar.textProperty().addListener((obs, anterior, nuevoValor) -> {
            tablaPartidas.getSelectionModel().clearSelection();
            aplicarFiltroTabla();
        });
    }

    private void cargarCatalogos() {
        idTipoJuego.setItems(FXCollections.observableArrayList(TIPO_COMPETITIVO, TIPO_COOPERATIVO));
        cbEstado.setItems(FXCollections.observableArrayList(ESTADO_TERMINADA, ESTADO_POR_JUGAR, ESTADO_PENDIENTE));
        cbDificultad.setItems(FXCollections.observableArrayList(DIFICULTAD_FACIL, DIFICULTAD_NORMAL, DIFICULTAD_DIFICIL));

        try {
            cbJuego.setItems(FXCollections.observableArrayList(repository.listarJuegos()));
            cargarMenuJugadores(repository.listarJugadores());
        } catch (RuntimeException e) {
            System.err.println("No se pudieron cargar juegos o jugadores: " + e.getMessage());
            cbJuego.setItems(FXCollections.observableArrayList());
            cargarMenuJugadores(List.of());
        }
    }

    private void cargarMenuJugadores(List<Jugador> jugadores) {
        menuJugadores.getItems().clear();
        checkBoxesJugadores.clear();

        for (Jugador jugador : jugadores) {
            CheckBox check = new CheckBox(jugador.getNickname());
            check.selectedProperty().addListener((obs, estabaMarcado, estaMarcado) -> {
                if (!cargandoDatos) {
                    cargandoDatos = true;
                    actualizarComboGanador();
                    cargandoDatos = false;
                    actualizarEstadoRegistro();
                    verificarCambios();
                }
            });

            CustomMenuItem item = new CustomMenuItem(check);
            item.setHideOnClick(false);

            checkBoxesJugadores.put(check, jugador);
            menuJugadores.getItems().add(item);
        }

        actualizarComboGanador();
    }

    private void configurarSeleccionTabla() {
        tablaPartidas.getSelectionModel().selectedItemProperty().addListener((obs, anterior, nuevaSeleccion) -> {
            if (nuevaSeleccion == null) {
                volverAModoAgregar();
            } else {
                partidaSeleccionada = nuevaSeleccion;
                cargarPartidaEnFormulario(nuevaSeleccion);

                String numero = obtenerCodigoPartida(nuevaSeleccion);
                if (estaTerminada(nuevaSeleccion)) {
                    lblEstadoEdicion.setText(nuevaSeleccion instanceof PartidaCompetitiva
                            ? "Partida " + numero + " terminada (solo comentario editable)"
                            : "Partida " + numero + " terminada (solo lectura)");
                } else {
                    lblEstadoEdicion.setText("Editando partida " + numero);
                }
                lblEstadoEdicion.setVisible(true);

                mostrarBoton(btnAgregar, false);
                mostrarBoton(btnEliminar, true);
                mostrarBoton(btnAplicarCambios, false);
                mostrarBoton(btnCancelar, true);
            }
        });
    }

    private void cargarPartidaEnFormulario(Partida partida) {
        cargandoDatos = true;

        boolean esComp = partida instanceof PartidaCompetitiva;
        idTipoJuego.setValue(esComp ? TIPO_COMPETITIVO : TIPO_COOPERATIVO);
        cbEstado.setValue(partida.getEstado());
        actualizarControlesPorTipo();

        cbJuego.setValue(partida.getJuego() != null ? buscarJuegoPorId(partida.getJuego().getId()) : null);

        Set<Integer> idsParticipantes = obtenerIdsJugadores(partida.getJugadores());
        for (Map.Entry<CheckBox, Jugador> entry : checkBoxesJugadores.entrySet()) {
            entry.getKey().setSelected(idsParticipantes.contains(entry.getValue().getId()));
        }

        actualizarComboGanador();

        if (partida instanceof PartidaCompetitiva competitiva) {
            if (estaTerminada(competitiva)) {
                Jugador ganador = competitiva.getGanador();
                cbGanador.setValue(ganador != null
                        ? buscarJugadorPorId(obtenerJugadoresSeleccionados(), ganador.getId())
                        : null);
            } else {
                cbGanador.setValue(null);
            }
            cbDificultad.setValue(null);
            txtComentario.setText(competitiva.getComentario() != null ? competitiva.getComentario() : "");
        } else if (partida instanceof PartidaCooperativa cooperativa) {
            cbGanador.setValue(estaTerminada(cooperativa)
                    ? (cooperativa.isVictoria() ? RESULTADO_VICTORIA : RESULTADO_DERROTA)
                    : null);
            cbDificultad.setValue(cooperativa.getDificultad());
            txtComentario.clear();
        } else {
            cbGanador.setValue(null);
            cbDificultad.setValue(null);
            txtComentario.clear();
        }

        cargandoDatos = false;
    }

    private Juego buscarJuegoPorId(int idJuego) {
        for (Juego juego : cbJuego.getItems()) {
            if (juego.getId() == idJuego) {
                return juego;
            }
        }
        return null;
    }

    private void configurarListenersDeCambios() {
        idTipoJuego.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (!cargandoDatos) {
                cargandoDatos = true;
                actualizarControlesPorTipo();
                actualizarComboGanador();
                if (esCooperativo()) {
                    txtComentario.clear();
                } else if (esCompetitivo()) {
                    cbDificultad.setValue(null);
                }
                cargandoDatos = false;
                actualizarEstadoRegistro();
                verificarCambios();
            }
        });

        cbEstado.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (!cargandoDatos) {
                cargandoDatos = true;
                if (!estadoEsTerminada()) {
                    cbGanador.setValue(null);
                }
                actualizarControlesPorTipo();
                cargandoDatos = false;
                actualizarEstadoRegistro();
                verificarCambios();
            }
        });

        cbJuego.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (!cargandoDatos) {
                actualizarTextoJugadores();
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

        cbDificultad.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (!cargandoDatos) {
                actualizarEstadoRegistro();
                verificarCambios();
            }
        });

        txtComentario.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!cargandoDatos) {
                verificarCambios();
            }
        });
    }

    // 4. Acciones de botones
    @FXML
    private void agregarPartida(ActionEvent event) {
        if (!formularioValido()) {
            return;
        }

        try {
            Partida nueva = construirPartida(0, false);
            repository.insertarPartida(nueva);

            if (estaTerminada(nueva)) {
                repository.repartirPuntos(nueva);
                recargarJugadores();
            }

            actualizarTabla();
            limpiarFormulario();
            actualizarEstadoRegistro();
        } catch (RuntimeException e) {
            mostrarError("No se pudo agregar la partida", e.getMessage());
        }
    }

    @FXML
    private void aplicarCambios(ActionEvent event) {
        if (partidaSeleccionada == null) {
            return;
        }

        if (estaTerminada(partidaSeleccionada)) {
            actualizarSoloComentario();
            return;
        }

        if (!formularioValido()) {
            return;
        }

        try {
            Partida actualizada = construirPartida(partidaSeleccionada.getId(), true);
            repository.actualizarPartida(actualizada);

            if (estaTerminada(actualizada)) {
                repository.repartirPuntos(actualizada);
                recargarJugadores();
            }

            actualizarTabla();
            tablaPartidas.getSelectionModel().clearSelection();
            volverAModoAgregar();
        } catch (RuntimeException e) {
            mostrarError("No se pudo actualizar la partida", e.getMessage());
        }
    }

    // Después de repartir, se vuelven a traer los jugadores con sus puntos actualizados
    private void recargarJugadores() {
        cargandoDatos = true;
        cargarMenuJugadores(repository.listarJugadores());
        cargandoDatos = false;
    }

    private void actualizarSoloComentario() {
        if (!(partidaSeleccionada instanceof PartidaCompetitiva competitiva)) {
            return;
        }

        String texto = normalizarTexto(txtComentario.getText());
        String comentario = texto.isEmpty() ? null : texto;
        PartidaCompetitiva actualizada = new PartidaCompetitiva(
                competitiva.getId(),
                competitiva.getJuego(),
                new ArrayList<>(competitiva.getJugadores()),
                competitiva.getEstado(),
                competitiva.getGanador(),
                comentario
        );

        try {
            repository.actualizarPartida(actualizada);
            actualizarTabla();
            tablaPartidas.getSelectionModel().clearSelection();
            volverAModoAgregar();
        } catch (RuntimeException e) {
            mostrarError("No se pudo actualizar el comentario", e.getMessage());
        }
    }

    @FXML
    private void borrarPartida(ActionEvent event) {
        if (partidaSeleccionada == null) {
            return;
        }

        try {
            repository.eliminarPartida(partidaSeleccionada.getId());
            actualizarTabla();
            tablaPartidas.getSelectionModel().clearSelection();
            volverAModoAgregar();
        } catch (RuntimeException e) {
            mostrarError("No se pudo eliminar la partida", e.getMessage());
        }
    }

    @FXML
    private void cancelarSeleccion(ActionEvent event) {
        tablaPartidas.getSelectionModel().clearSelection();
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
    private void verificarCambios() {
        if (cargandoDatos || partidaSeleccionada == null) {
            return;
        }

        if (estaTerminada(partidaSeleccionada)) {
            if (partidaSeleccionada instanceof PartidaCompetitiva competitiva) {
                boolean cambioComentario = !Objects.equals(
                        normalizarTexto(txtComentario.getText()),
                        normalizarTexto(competitiva.getComentario())
                );
                mostrarBoton(btnAplicarCambios, cambioComentario);
            } else {
                mostrarBoton(btnAplicarCambios, false);
            }
            return;
        }

        boolean mismaClase = (esCompetitivo() && partidaSeleccionada instanceof PartidaCompetitiva)
                || (esCooperativo() && partidaSeleccionada instanceof PartidaCooperativa);

        if (!mismaClase) {
            mostrarBoton(btnAplicarCambios, formularioValido());
            return;
        }

        Integer idJuegoActual = cbJuego.getValue() != null ? cbJuego.getValue().getId() : null;
        Integer idJuegoPrevio = partidaSeleccionada.getJuego() != null ? partidaSeleccionada.getJuego().getId() : null;

        boolean huboCambio = !Objects.equals(cbEstado.getValue(), partidaSeleccionada.getEstado())
                || !Objects.equals(idJuegoActual, idJuegoPrevio)
                || !Objects.equals(obtenerIdsJugadores(obtenerJugadoresSeleccionados()),
                obtenerIdsJugadores(partidaSeleccionada.getJugadores()));

        if (partidaSeleccionada instanceof PartidaCompetitiva competitiva) {
            Jugador ganadorActual = estadoEsTerminada() ? obtenerGanadorSeleccionado() : null;
            Integer idGanadorActual = ganadorActual != null ? ganadorActual.getId() : null;
            Jugador ganadorPrevio = estaTerminada(competitiva) ? competitiva.getGanador() : null;
            Integer idGanadorPrevio = ganadorPrevio != null ? ganadorPrevio.getId() : null;
            huboCambio = huboCambio
                    || !Objects.equals(idGanadorActual, idGanadorPrevio)
                    || !Objects.equals(normalizarTexto(txtComentario.getText()), normalizarTexto(competitiva.getComentario()));
        } else if (partidaSeleccionada instanceof PartidaCooperativa cooperativa) {
            boolean victoriaActual = estadoEsTerminada() && RESULTADO_VICTORIA.equals(cbGanador.getValue());
            huboCambio = huboCambio
                    || (estadoEsTerminada() && victoriaActual != cooperativa.isVictoria())
                    || !Objects.equals(cbDificultad.getValue(), cooperativa.getDificultad());
        }

        mostrarBoton(btnAplicarCambios, huboCambio && formularioValido());
    }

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

    private void limpiarFormulario() {
        cargandoDatos = true;
        idTipoJuego.setValue(null);
        cbEstado.setValue(null);
        cbJuego.setValue(null);
        for (CheckBox check : checkBoxesJugadores.keySet()) {
            check.setSelected(false);
        }
        cbGanador.setValue(null);
        cbDificultad.setValue(null);
        txtComentario.clear();
        actualizarControlesPorTipo();
        actualizarComboGanador();
        cargandoDatos = false;
    }

    private Partida construirPartida(int id, boolean conId) {
        Juego juego = cbJuego.getValue();
        ArrayList<Jugador> jugadores = obtenerJugadoresSeleccionados();
        String estado = cbEstado.getValue();
        boolean terminada = estadoEsTerminada();

        if (esCompetitivo()) {
            Jugador ganador = terminada ? obtenerGanadorSeleccionado() : null;
            String comentario = null;
            if (conId && partidaSeleccionada instanceof PartidaCompetitiva) {
                String texto = normalizarTexto(txtComentario.getText());
                comentario = texto.isEmpty() ? null : texto;
            }
            return conId
                    ? new PartidaCompetitiva(id, juego, jugadores, estado, ganador, comentario)
                    : new PartidaCompetitiva(juego, jugadores, estado, ganador, comentario);
        }

        boolean victoria = terminada && RESULTADO_VICTORIA.equals(cbGanador.getValue());
        String dificultad = cbDificultad.getValue();
        return conId
                ? new PartidaCooperativa(id, juego, jugadores, estado, victoria, dificultad)
                : new PartidaCooperativa(juego, jugadores, estado, victoria, dificultad);
    }

    private void mostrarBoton(Button boton, boolean visible) {
        boton.setVisible(visible);
        boton.setManaged(visible);
    }

    private void actualizarEstadoRegistro() {
        btnAgregar.setDisable(!formularioValido());
    }

    private boolean formularioValido() {
        Juego juego = cbJuego.getValue();
        if (idTipoJuego.getValue() == null || cbEstado.getValue() == null || juego == null) {
            return false;
        }

        int cantidadJugadores = obtenerJugadoresSeleccionados().size();
        if (cantidadJugadores < juego.getJugadoresmin() || cantidadJugadores > juego.getJugadoresmax()) {
            return false;
        }

        if (esCompetitivo()) {
            return !estadoEsTerminada() || obtenerGanadorSeleccionado() != null;
        }
        if (esCooperativo()) {
            if (cbDificultad.getValue() == null) {
                return false;
            }
            if (!estadoEsTerminada()) {
                return true;
            }
            return RESULTADO_VICTORIA.equals(cbGanador.getValue())
                    || RESULTADO_DERROTA.equals(cbGanador.getValue());
        }
        return false;
    }

    private void actualizarControlesPorTipo() {
        boolean mostrarDificultad = esCooperativo();
        cbDificultad.setVisible(mostrarDificultad);
        cbDificultad.setManaged(mostrarDificultad);

        boolean mostrarComentario = partidaSeleccionada instanceof PartidaCompetitiva && esCompetitivo();
        txtComentario.setVisible(mostrarComentario);
        txtComentario.setManaged(mostrarComentario);

        boolean bloquearCampos = estaTerminada(partidaSeleccionada);
        idTipoJuego.setDisable(bloquearCampos);
        cbEstado.setDisable(bloquearCampos);
        cbJuego.setDisable(bloquearCampos);
        menuJugadores.setDisable(bloquearCampos);
        cbDificultad.setDisable(bloquearCampos);

        boolean ganadorBloqueadoPorEstado = !estadoEsTerminada();
        cbGanador.setDisable(bloquearCampos || ganadorBloqueadoPorEstado);
    }

    private void actualizarComboGanador() {
        Object ganadorPrevio = cbGanador.getValue();

        if (esCooperativo()) {
            if (!cbGanador.getItems().equals(OPCIONES_RESULTADO)) {
                cbGanador.setItems(FXCollections.observableArrayList(OPCIONES_RESULTADO));
            }
            if (!estadoEsTerminada()
                    || (!RESULTADO_VICTORIA.equals(ganadorPrevio) && !RESULTADO_DERROTA.equals(ganadorPrevio))) {
                cbGanador.setValue(null);
            }
        } else {
            ArrayList<Jugador> seleccionados = obtenerJugadoresSeleccionados();
            ObservableList<Object> opcionesGanador = FXCollections.observableArrayList(seleccionados);
            cbGanador.setItems(opcionesGanador);

            if (estadoEsTerminada() && esCompetitivo() && ganadorPrevio instanceof Jugador jugadorPrevio) {
                cbGanador.setValue(buscarJugadorPorId(seleccionados, jugadorPrevio.getId()));
            } else {
                cbGanador.setValue(null);
            }
        }

        actualizarTextoJugadores();
    }

    private void actualizarTextoJugadores() {
        int seleccionados = obtenerJugadoresSeleccionados().size();
        Juego juego = cbJuego.getValue();
        String rango = juego != null ? " (" + juego.getJugadoresmin() + "-" + juego.getJugadoresmax() + ")" : "";

        menuJugadores.setText(seleccionados == 0
                ? "Seleccionar Jugadores" + rango
                : seleccionados + " jugador(es)" + rango);
    }

    private boolean estaTerminada(Partida partida) {
        return partida != null && ESTADO_TERMINADA.equalsIgnoreCase(partida.getEstado());
    }

    private boolean estadoEsTerminada() {
        return ESTADO_TERMINADA.equalsIgnoreCase(cbEstado.getValue());
    }

    private boolean esCompetitivo() {
        return TIPO_COMPETITIVO.equals(idTipoJuego.getValue());
    }

    private boolean esCooperativo() {
        return TIPO_COOPERATIVO.equals(idTipoJuego.getValue());
    }

    private Jugador obtenerGanadorSeleccionado() {
        return cbGanador.getValue() instanceof Jugador jugador ? jugador : null;
    }

    private ArrayList<Jugador> obtenerJugadoresSeleccionados() {
        ArrayList<Jugador> seleccionados = new ArrayList<>();
        for (Map.Entry<CheckBox, Jugador> entry : checkBoxesJugadores.entrySet()) {
            if (entry.getKey().isSelected()) {
                seleccionados.add(entry.getValue());
            }
        }
        return seleccionados;
    }

    private Set<Integer> obtenerIdsJugadores(List<Jugador> jugadores) {
        Set<Integer> ids = new HashSet<>();
        for (Jugador jugador : jugadores) {
            ids.add(jugador.getId());
        }
        return ids;
    }

    private Jugador buscarJugadorPorId(List<Jugador> jugadores, int idJugador) {
        for (Jugador jugador : jugadores) {
            if (jugador.getId() == idJugador) {
                return jugador;
            }
        }
        return null;
    }

    // C5: código de la partida = prefijo según el tipo + id de la base con 4 dígitos (ej: COM0005, COP0012)
    private String obtenerCodigoPartida(Partida partida) {
        String prefijo;
        if (partida instanceof PartidaCompetitiva) {
            prefijo = "COM";
        } else {
            prefijo = "COP";
        }
        return prefijo + String.format("%04d", partida.getId());
    }

    private String normalizarTexto(String texto) {
        return texto == null ? "" : texto.trim();
    }

    private void actualizarTabla() {
        try {
            partidasGuardadas.clear();
            partidasGuardadas.addAll(repository.listarPartidas());
            aplicarFiltroTabla();
        } catch (RuntimeException e) {
            System.err.println("No se pudieron cargar las partidas: " + e.getMessage());
            tablaPartidas.getItems().clear();
        }
    }

    // I3: muestra solo las partidas que cumplen el tipo elegido Y la búsqueda (RF3)
    private void aplicarFiltroTabla() {
        String filtro = cbFiltroTipo.getValue();
        String texto = txtBuscar.getText();
        ArrayList<Partida> filtradas = new ArrayList<>();

        for (Partida partida : partidasGuardadas) {
            // 1) ¿Cumple el tipo?
            boolean cumpleTipo = false;
            if (filtro == null || FILTRO_AMBOS.equals(filtro)) {
                cumpleTipo = true;
            }
            if (TIPO_COMPETITIVO.equals(filtro)) {
                if (partida instanceof PartidaCompetitiva) {
                    cumpleTipo = true;
                }
            }
            if (TIPO_COOPERATIVO.equals(filtro)) {
                if (partida instanceof PartidaCooperativa) {
                    cumpleTipo = true;
                }
            }

            // 2) ¿Cumple la búsqueda? (por nombre del juego, RF3)
            boolean cumpleBusqueda = false;
            if (texto == null || texto.isBlank()) {
                cumpleBusqueda = true;
            } else if (partida.getJuego().getNombre().toLowerCase().contains(texto.toLowerCase())) {
                cumpleBusqueda = true;
            }

            // 3) Se muestra solo si cumple las dos
            if (cumpleTipo) {
                if (cumpleBusqueda) {
                    filtradas.add(partida);
                }
            }
        }

        tablaPartidas.getItems().setAll(filtradas);
        tablaPartidas.refresh();
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Error");
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}