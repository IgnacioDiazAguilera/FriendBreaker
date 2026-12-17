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
        if(ganador != null){
            boolean participa = false;
            for (Jugador j : getJugadores()){
                if(j.getId() == ganador.getId()){
                    participa = true;
                    break;
                }
            }
            if (!participa){
                throw new IllegalArgumentException("El ganador debe de ser uno de los participantes");
            }
        }
        this.ganador = ganador;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        if (comentario != null){
            if(comentario.length() > 200){
                throw new IllegalArgumentException("La descripcion debe de tener máximo 200 caracteres");
            }
        }
        this.comentario = comentario;
    }

    @Override
    public int calcularPtsRepartidos() {
        int pts=0;
        pts=pts+cacularPtsPerdedor()*(getJugadores().size()-1);
        pts=pts+calcularPtsGanador();
        return pts;
    }

    @Override
    public int calcularPtsGanador() {
        return getJuego().getPuntosBase();
    }

    @Override
    public int cacularPtsPerdedor() {
        return  (int) (getJuego().getPuntosBase()*0.3+0.5);
        //el 0.5 es para que redonde, si es x.5 cortara el numero en x+1
    }
}
