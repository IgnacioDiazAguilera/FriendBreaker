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

    public DaoJuego() {
    }

    private String create = "INSERT INTO `juego` (`nombre`, `juga_min`, `juga_max`, `puntos_base`) VALUES (?, ?, ?, ?)";
    private String read ="SELECT * FROM `juego`";
    private String update ="UPDATE `juego` SET `nombre` = ?, `juga_min` = ?, `juga_max` = ?, `puntos_base` = ? WHERE `juego`.`id_juego` = ?";
    private String delete ="DELETE FROM juego WHERE `juego`.`id_juego` = ?";
    private String contarPartidas ="SELECT COUNT(*) FROM `partida` WHERE `juego_id_juego` = ?";


    @Override
    public List<Juego> listar() {
        try (Connection connection = Conexion.getConnection()){
            try (PreparedStatement ps = connection.prepareStatement(read)){
                try (ResultSet rs =ps.executeQuery()){
                    ArrayList<Juego> juegos=new ArrayList<>();
                    while (rs.next()){
                        Juego juego =new Juego(
                                rs.getInt("id_juego"),
                                rs.getString("nombre"),
                                rs.getInt("juga_min"),
                                rs.getInt("juga_max"),
                                rs.getInt("puntos_base")
                        );
                        juegos.add(juego);
                    }
                    return juegos;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void insertar(Juego juego) {

        try (Connection connection = Conexion.getConnection()){
            try (PreparedStatement ps = connection.prepareStatement(create)){
                ps.setString(1,juego.getNombre());
                ps.setInt(2,juego.getJugadoresmin());
                ps.setInt(3,juego.getJugadoresmax());
                ps.setInt(4,juego.getPuntosBase());
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void actualizar(Juego juego) {
        try (Connection connection = Conexion.getConnection()){
            try (PreparedStatement ps = connection.prepareStatement(update)){
                ps.setString(1,juego.getNombre());
                ps.setInt(2,juego.getJugadoresmin());
                ps.setInt(3,juego.getJugadoresmax());
                ps.setInt(4,juego.getPuntosBase());
                ps.setInt(5,juego.getId());
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void eliminar(int id) {
        try (Connection connection = Conexion.getConnection()){
            try (PreparedStatement ps = connection.prepareStatement(delete)){
                ps.setInt(1,id);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    // cuantas partidas tiene un juego: para no eliminar un juego con partidas y para el descuento (R4)
    public int contarPartidas(int idJuego) {
        try (Connection connection = Conexion.getConnection()){
            try (PreparedStatement ps = connection.prepareStatement(contarPartidas)){
                ps.setInt(1,idJuego);
                try (ResultSet rs =ps.executeQuery()){
                    rs.next();
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }
}
