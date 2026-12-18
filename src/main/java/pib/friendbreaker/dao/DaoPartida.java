package pib.friendbreaker.dao;

import pib.friendbreaker.model.Juego;
import pib.friendbreaker.model.Jugador;
import pib.friendbreaker.model.Partida;
import pib.friendbreaker.model.PartidaCompetitiva;
import pib.friendbreaker.model.PartidaCooperativa;
import pib.friendbreaker.util.Conexion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class DaoPartida implements DaoInterface<Partida> {

    private static final int TIPO_COMPETITIVA = 1;
    private static final int TIPO_COOPERATIVA = 2;

    private final DaoJuego daoJuego;
    private final DaoJugador daoJugador;

    public DaoPartida() {
        daoJuego =new DaoJuego();
        daoJugador = new DaoJugador();
    }

    private String create = "INSERT INTO `partida` (`estado`, `tipo`, `comentario`, `dificultad`, `juego_id_juego`) VALUES (?, ?, ?, ?, ?)";
    private String read = "SELECT * FROM `partida` ORDER BY `id_partida`";
    private String update = "UPDATE `partida` SET `estado` = ?, `tipo` = ?, `comentario` = ?, `dificultad` = ?, `juego_id_juego` = ? WHERE `id_partida` = ?";
    private String delete = "DELETE FROM `partida` WHERE `id_partida` = ?";

    private String createParti = "INSERT INTO `parti` (`partida_id_partida`, `jugador_id_jugador`, `ganador`) VALUES (?, ?, ?)";
    private String readParti = "SELECT `jugador_id_jugador`, `ganador` FROM `parti` WHERE `partida_id_partida` = ?";
    private String deleteParti = "DELETE FROM `parti` WHERE `partida_id_partida` = ?";


    @Override
    public List<Partida> listar() {
        // se reutilizan los DAO que ya existen
        List<Juego> juegos = daoJuego.listar();
        List<Jugador> todosLosJugadores = daoJugador.listar();

        try (Connection connection = Conexion.getConnection()){
            try (PreparedStatement ps = connection.prepareStatement(read)){
                try (ResultSet rs = ps.executeQuery()){
                    ArrayList<Partida> partidas = new ArrayList<>();
                    while (rs.next()){
                        int idPartida = rs.getInt("id_partida");

                        Juego juego = null;
                        for (Juego j : juegos) {
                            if (j.getId() == rs.getInt("juego_id_juego")) {
                                juego = j;
                            }
                        }

                        // participantes de esta partida
                        ArrayList<Jugador> jugadores = new ArrayList<>();
                        Jugador ganador = null;
                        boolean alguienGano = false;



                        try (PreparedStatement ps2 = connection.prepareStatement(readParti)){
                            ps2.setInt(1, idPartida);
                            try (ResultSet rs2 = ps2.executeQuery()){
                                while (rs2.next()){
                                    for (Jugador jug : todosLosJugadores) {
                                        if (jug.getId() == rs2.getInt("jugador_id_jugador")) {
                                            jugadores.add(jug);
                                            if (rs2.getBoolean("ganador")) {
                                                ganador = jug;
                                                alguienGano = true;
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        // según el tipo, se crea la clase hija que corresponde
                        if (rs.getInt("tipo") == TIPO_COMPETITIVA) {
                            partidas.add(new PartidaCompetitiva(idPartida, juego, jugadores,
                                    rs.getString("estado"), ganador, rs.getString("comentario")));
                        } else if (rs.getInt("tipo") == TIPO_COOPERATIVA) {
                            partidas.add(new PartidaCooperativa(idPartida, juego, jugadores,
                                    rs.getString("estado"), alguienGano, rs.getString("dificultad")));
                        }
                    }
                    return partidas;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void insertar(Partida partida) {
        try (Connection connection = Conexion.getConnection()){
            connection.setAutoCommit(false);   // partida + participantes: se guardan juntos o nada
            try (PreparedStatement ps = connection.prepareStatement(create, Statement.RETURN_GENERATED_KEYS)){
                llenarDatosPartida(ps, partida);
                ps.execute();


                try (ResultSet rs = ps.getGeneratedKeys()){
                    rs.next();
                    partida.setId(rs.getInt(1));
                }

                insertarParticipantes(connection, partida);
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void actualizar(Partida partida) {
        try (Connection connection = Conexion.getConnection()){
            connection.setAutoCommit(false);
            try (PreparedStatement ps = connection.prepareStatement(update);
                 PreparedStatement psBorrar = connection.prepareStatement(deleteParti)){

                llenarDatosPartida(ps, partida);
                ps.setInt(6, partida.getId());
                ps.execute();

                // los participantes se reemplazan: se borran y se vuelven a insertar
                psBorrar.setInt(1, partida.getId());
                psBorrar.executeUpdate();
                insertarParticipantes(connection, partida);

                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void eliminar(int id) {
        try (Connection connection = Conexion.getConnection()){
            connection.setAutoCommit(false);
            try (PreparedStatement psParti = connection.prepareStatement(deleteParti);
                 PreparedStatement ps = connection.prepareStatement(delete)){

                // primero los participantes  y después la partida
                psParti.setInt(1, id);
                psParti.execute();
                ps.setInt(1, id);
                ps.execute();

                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }



    private void llenarDatosPartida(PreparedStatement ps, Partida partida) throws SQLException {
        ps.setString(1, partida.getEstado());
        ps.setInt(5, partida.getJuego().getId());

        if (partida instanceof PartidaCompetitiva competitiva) {
            ps.setInt(2, TIPO_COMPETITIVA);
            ps.setString(3, competitiva.getComentario());
            ps.setNull(4, Types.VARCHAR);
        } else if (partida instanceof PartidaCooperativa cooperativa) {
            ps.setInt(2, TIPO_COOPERATIVA);
            ps.setNull(3, Types.VARCHAR);
            ps.setString(4, cooperativa.getDificultad());
        }
    }

    // Un INSERT en parti por cada jugador de la partida, marcando si ganó
    private void insertarParticipantes(Connection connection, Partida partida) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(createParti)) {
            for (Jugador jugador : partida.getJugadores()) {
                boolean gano = false;
                if (partida instanceof PartidaCompetitiva competitiva) {
                    if (competitiva.getGanador() != null) {
                        gano = competitiva.getGanador().getId() == jugador.getId();
                    }
                } else if (partida instanceof PartidaCooperativa cooperativa) {
                    gano = cooperativa.isVictoria();
                }
                ps.setInt(1, partida.getId());
                ps.setInt(2, jugador.getId());
                ps.setBoolean(3, gano);
                ps.execute();
            }
        }
    }
}
