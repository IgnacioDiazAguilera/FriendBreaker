package pib.friendbreaker.model;

import java.util.ArrayList;
public abstract class Partida implements InterfaceMultiplicador {
    private int id;
    private Juego juego;
    private ArrayList<Jugador> Jugadores;
    private String estado;

    public Partida(int id, Juego juego, ArrayList<Jugador> jugadores, String estado) {
        setId(id);
        setJuego(juego);
        setJugadores(jugadores);
        setEstado(estado);
    }

    public Partida(Juego juego, ArrayList<Jugador> jugadores, String estado) {
        setJuego(juego);
        setJugadores(jugadores);
        setEstado(estado);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Juego getJuego() {
        return juego;
    }

    public void setJuego(Juego juego) {
        this.juego = juego;
    }

    public ArrayList<Jugador> getJugadores() {
        return Jugadores;
    }

    public void setJugadores(ArrayList<Jugador> jugadores) {
        Jugadores = jugadores;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public abstract int calcularPtsRepartidos();
}
