package pib.friendbreaker.model;

import java.util.ArrayList;

public class PartidaCooperativa extends Partida{
    private boolean victoria;
    private String dificultad;

    public PartidaCooperativa(int id, Juego juego, ArrayList<Jugador> jugadores, String estado, boolean victoria, String dificultad) {
        super(id, juego, jugadores, estado);
        setVictoria(victoria);
        setDificultad(dificultad);
    }

    public PartidaCooperativa(Juego juego, ArrayList<Jugador> jugadores, String estado, boolean victoria, String dificultad) {
        super(juego, jugadores, estado);
        this.victoria = victoria;
        this.dificultad = dificultad;
    }

    public boolean isVictoria() {
        return victoria;
    }

    public void setVictoria(boolean victoria) {
        this.victoria = victoria;
    }

    public String getDificultad() {
        return dificultad;
    }

    public void setDificultad(String dificultad) {
        this.dificultad = dificultad;
    }
}
