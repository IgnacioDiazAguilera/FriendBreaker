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
        if (juego == null) {
            throw new IllegalArgumentException("Debe de seleccionar un juego");
        }
        this.juego = juego;
    }

    public ArrayList<Jugador> getJugadores() {
        return Jugadores;
    }

    public void setJugadores(ArrayList<Jugador> jugadores) {
        if (jugadores == null) {
            throw new IllegalArgumentException("ERROR: Debe de seleccionar jugadores");
        }
        if (jugadores.size() < juego.getJugadoresmin() || jugadores.size() > juego.getJugadoresmax()) {
            throw new IllegalArgumentException("La cantidad de jugadores debe de estar entre " + juego.getJugadoresmin() + " y " + juego.getJugadoresmax());
        }
        this.Jugadores = jugadores;
    }


    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || estado.isBlank()) {
            throw new IllegalArgumentException("ERROR: Debes de selecionar un estado");

        }
        this.estado = estado;
    }

    public abstract int calcularPtsRepartidos();

}


