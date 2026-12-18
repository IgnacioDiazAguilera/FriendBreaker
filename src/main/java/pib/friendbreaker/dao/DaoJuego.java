package pib.friendbreaker.dao;

import pib.friendbreaker.model.Juego;
import pib.friendbreaker.util.Conexion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DaoJuego implements DaoInterface<Juego> {

    // 1. Consultas SQL
    private final String create = "INSERT INTO `juego` (`nombre`, `juga_min`, `juga_max`, `puntos_vic`) VALUES (?, ?, ?, ?)";
    private final String read = "SELECT * FROM `juego`";
    private final String update = "UPDATE `juego` SET `nombre` = ?, `juga_min` = ?, `juga_max` = ?, `puntos_vic` = ? WHERE `juego`.`id_juego` = ?";
    private final String delete = "DELETE FROM `juego` WHERE `juego`.`id_juego` = ?";
    private final String contarPartidas = "SELECT COUNT(*) FROM `partida` WHERE `juego_id_juego` = ?";

    public DaoJuego() {
    }

    // 2. CRUD
    @Override
    public List<Juego> listar() {
        try (Connection connection = Conexion.getConnection();
             PreparedStatement ps = connection.prepareStatement(read);
             ResultSet rs = ps.executeQuery()) {

            ArrayList<Juego> juegos = new ArrayList<>();
            while (rs.next()) {
                Juego juego = new Juego(
                        rs.getInt("id_juego"),
                        rs.getString("nombre"),
                        rs.getInt("juga_min"),
                        rs.getInt("juga_max"),
                        rs.getInt("puntos_vic")
                );
                juegos.add(juego);
            }
            return juegos;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void insertar(Juego juego) {
        try (Connection connection = Conexion.getConnection();
             PreparedStatement ps = connection.prepareStatement(create)) {

            ps.setString(1, juego.getNombre());
            ps.setInt(2, juego.getJugadoresmin());
            ps.setInt(3, juego.getJugadoresmax());
            ps.setInt(4, juego.getPuntosBase());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void actualizar(Juego juego) {
        try (Connection connection = Conexion.getConnection();
             PreparedStatement ps = connection.prepareStatement(update)) {

            ps.setString(1, juego.getNombre());
            ps.setInt(2, juego.getJugadoresmin());
            ps.setInt(3, juego.getJugadoresmax());
            ps.setInt(4, juego.getPuntosBase());
            ps.setInt(5, juego.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void eliminar(int id) {
        if (contarPartidas(id) > 0) {
            throw new IllegalStateException("No se puede eliminar un juego con partidas registradas.");
        }

        try (Connection connection = Conexion.getConnection()){
            try (PreparedStatement ps = connection.prepareStatement(delete)){
                ps.setInt(1, id);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    // 3. Consultas auxiliares
    public int contarPartidas(int idJuego) {
        try (Connection connection = Conexion.getConnection();
             PreparedStatement ps = connection.prepareStatement(contarPartidas)) {

            ps.setInt(1, idJuego);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}