package pib.friendbreaker.repository;

import pib.friendbreaker.dao.DaoInterface;
import pib.friendbreaker.dao.DaoJuego;
import pib.friendbreaker.dao.DaoJugador;
import pib.friendbreaker.dao.DaoPartida;
import pib.friendbreaker.model.Juego;
import pib.friendbreaker.model.Jugador;
import pib.friendbreaker.model.Partida;

import java.util.List;

public class Repository {
    DaoInterface<Juego> daoJuego;
    DaoInterface<Jugador> daoJugador;
    DaoInterface<Partida> daoPartida;

    public Repository() {
        daoJuego= new DaoJuego();
        daoJugador=new DaoJugador();
        daoPartida= new DaoPartida();
    }

    public List<Juego> listarJuegos(){
        return daoJuego.listar();
    }
    public void insertarJuego(Juego juego){
        daoJuego.insertar(juego);
    }
    public void actualizarJuego(Juego juego){
        daoJuego.actualizar(juego);
    }
    public void eliminarJuego(int id){
        daoJuego.eliminar(id);
    }


    public List<Jugador> listarJugadores(){
        return daoJugador.listar();
    }
    public void insertarJugador(Jugador jugador){
        daoJugador.insertar(jugador);
    }
    public void actualizarJugador(Jugador jugador){
        daoJugador.actualizar(jugador);
    }
    public void eliminarJugador(int id){
        daoJugador.eliminar(id);
    }



    public List<Partida> listarPartidas(){
        return daoPartida.listar();
    }
    public void insertarPartida(Partida partida){
        daoPartida.insertar(partida);
    }
    public void actualizarPartida(Partida partida){
        daoPartida.actualizar(partida);
    }
    public void eliminarPartida(int id){
        daoPartida.eliminar(id);
    }




}
