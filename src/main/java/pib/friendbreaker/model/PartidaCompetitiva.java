package pib.friendbreaker.model;

import java.util.ArrayList;

public class PartidaCompetitiva extends  Partida{
    private Jugador ganador;
    private String comentario;

    public PartidaCompetitiva(int id, Juego juego, ArrayList<Jugador> jugadores, String estado, Jugador ganador, String comentario) {
        super(id, juego, jugadores, estado);
        setGanador(ganador);
        setComentario(comentario);
    }

    public PartidaCompetitiva(Juego juego, ArrayList<Jugador> jugadores, String estado, Jugador ganador, String comentario) {
        super(juego, jugadores, estado);
        setGanador(ganador);
        setComentario(comentario);
    }

    public Jugador getGanador() {
        return ganador;
    }

    public void setGanador(Jugador ganador) {
        this.ganador = ganador;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }
}
