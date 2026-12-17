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
        setVictoria(victoria);
        setDificultad(dificultad);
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
        if (dificultad == null || dificultad.isBlank()){
            throw new IllegalArgumentException("La dificultad es obligatoria");
        }
        this.dificultad = dificultad;
    }

    @Override
    public int calcularPtsRepartidos() {
        return victoria? calcularPtsGanador()*(getJugadores().size()):cacularPtsPerdedor()*(getJugadores().size());
    }

    @Override
    public int calcularPtsGanador() {
        return getJuego().getPuntosBase();
    }

    @Override
    public int cacularPtsPerdedor() {
        return  (int) (getJuego().getPuntosBase()*0.1+0.5);
        //el 0.5 es para que redonde, si es x.5 cortara el numero en x+1
    }
}
