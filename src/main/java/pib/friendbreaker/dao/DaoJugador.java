package pib.friendbreaker.dao;

import pib.friendbreaker.model.Juego;
import pib.friendbreaker.model.Jugador;
import pib.friendbreaker.util.Conexion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DaoJugador implements DaoInterface<Jugador>{

    public DaoJugador() {
    }

    private String create = "INSERT INTO `jugador`(`nickname`, `pts`, `prestigio`) VALUES (?,?,?)";
    private String read ="SELECT * FROM `jugador` ORDER BY `pts` DESC";
    private String update ="UPDATE `jugador` SET `nickname`= ?,`pts`= ?,`prestigio`= ? WHERE `id_jugador` = ?";
    private String delete ="DELETE FROM `jugador` WHERE `id_jugador` = ?";

    private String calcularVictorias ="SELECT COUNT(*) FROM parti WHERE jugador_id_jugador = ? AND ganador = 1;";


    @Override
    public List<Jugador> listar() {
        try (Connection connection = Conexion.getConnection()){
            try (PreparedStatement ps = connection.prepareStatement(read)){
                try (ResultSet rs =ps.executeQuery()){
                    ArrayList<Jugador> jugadores =new ArrayList<>();
                    while (rs.next()){
                        Jugador jugador =new Jugador(
                                rs.getInt("id_jugador"),
                                rs.getString("nickname"),
                                rs.getInt("pts"),
                                rs.getInt("prestigio")
                        );
                        jugadores.add(jugador);
                    }
                    return jugadores;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void insertar(Jugador jugador) {
        try (Connection connection = Conexion.getConnection()){
            try (PreparedStatement ps = connection.prepareStatement(create)){
                ps.setString(1,jugador.getNickname());
                ps.setInt(2,jugador.getPts());
                ps.setInt(3,jugador.getPrestigio());
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    @Override
    public void actualizar(Jugador jugador) {
        try (Connection connection = Conexion.getConnection()){
            try (PreparedStatement ps = connection.prepareStatement(update)){
                ps.setString(1,jugador.getNickname());
                ps.setInt(2,jugador.getPts());
                ps.setInt(3,jugador.getPrestigio());
                ps.setInt(4,jugador.getId());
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
    public int calcularVictorias(int id){
        try (Connection connection = Conexion.getConnection()){
            try (PreparedStatement ps = connection.prepareStatement(calcularVictorias)){
                ps.setInt(1,id);
                try (ResultSet rs =ps.executeQuery()){
                    if (rs.next()) {
                        return rs.getInt(1);
                    }else{
                        return 0;
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }
}
