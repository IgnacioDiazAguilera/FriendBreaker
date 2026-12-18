package pib.friendbreaker.repository;

import pib.friendbreaker.dao.DaoInterface;
import pib.friendbreaker.dao.DaoJuego;
import pib.friendbreaker.dao.DaoJugador;
import pib.friendbreaker.dao.DaoPartida;
import pib.friendbreaker.model.Juego;
import pib.friendbreaker.model.Jugador;
import pib.friendbreaker.model.Partida;
import pib.friendbreaker.model.PartidaCompetitiva;
import pib.friendbreaker.model.PartidaCooperativa;

import java.util.List;

public class Repository {
    private DaoJuego daoJuego;
    private DaoJugador daoJugador;
    private DaoPartida daoPartida;

    public Repository() {
        daoJuego = new DaoJuego();
        daoJugador = new DaoJugador();
        daoPartida = new DaoPartida();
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
    public int contarPartidasJuego(int idJuego){
        return daoJuego.contarPartidas(idJuego);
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

    //R4 que nos pidió el profesor.
    public int aplicarDescuento(Juego juego, int puntos) {
        int cantidad = daoJuego.contarPartidas(juego.getId());
        if (cantidad >= 3) {
            return (int) (puntos * 0.9 + 0.5);
        }
        return puntos;
    }

    // Partida terminada
    public void repartirPuntos(Partida partida) {
        // R4: se calcula el descuento una sola vez para toda la partida
        int ptsGanador = aplicarDescuento(partida.getJuego(), partida.calcularPtsGanador());
        int ptsPerdedor = aplicarDescuento(partida.getJuego(), partida.cacularPtsPerdedor());

        for (Jugador j : partida.getJugadores()) {
            int puntos;
            if (partida instanceof PartidaCompetitiva pc) {
                if (pc.getGanador() == null) {
                    throw new IllegalArgumentException("Debe elegir un ganador para terminar la partida");
                }
                if (j.getId() == pc.getGanador().getId()) {
                    puntos = ptsGanador;
                } else {
                    puntos = ptsPerdedor;
                }
            } else {
                PartidaCooperativa pco = (PartidaCooperativa) partida;
                if (pco.isVictoria()) {
                    puntos = ptsGanador;
                } else {
                    puntos = ptsPerdedor;
                }
            }
            j.setPts(j.getPts() + puntos);
            daoJugador.actualizar(j);
        }
        verificarPrestigio(partida);
    }

    private void verificarPrestigio(Partida partida) {
        boolean alguienLlego = false;
        for (Jugador j : partida.getJugadores()) {
            if (j.getPts() >= 300) {
                j.setPrestigio(j.getPrestigio() + 1);
                daoJugador.actualizar(j);
                alguienLlego = true;
            }
        }
        if (alguienLlego) {
            for (Jugador j : daoJugador.listar()) {
                j.setPts(0);
                daoJugador.actualizar(j);
            }
        }
    }
    public int calcularVictorias( int id){
        return daoJugador.calcularVictorias( id);
    }
}
