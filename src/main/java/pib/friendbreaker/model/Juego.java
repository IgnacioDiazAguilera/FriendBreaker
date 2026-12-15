package pib.friendbreaker.model;

public class Juego {
    private int id;
    private String nombre;
    private int jugadoresmin;
    private int jugadoresmax;
    private int puntosBase;

    public Juego(int id, String nombre, int jugadoresmin, int jugadoresmax, int puntosBase) {
        setId(id);
        setNombre(nombre);
        setJugadoresmin(jugadoresmin);
        setJugadoresmax(jugadoresmax);
        setPuntosBase(puntosBase);
    }

    public Juego(String nombre, int jugadoresmax, int jugadoresmin, int puntosBase) {
        setNombre(nombre);
        setJugadoresmin(jugadoresmin);
        setJugadoresmax(jugadoresmax);
        setPuntosBase(puntosBase);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getJugadoresmin() {
        return jugadoresmin;
    }

    public void setJugadoresmin(int jugadoresmin) {
        this.jugadoresmin = jugadoresmin;
    }

    public int getJugadoresmax() {
        return jugadoresmax;
    }

    public void setJugadoresmax(int jugadoresmax) {
        this.jugadoresmax = jugadoresmax;
    }

    public int getPuntosBase() {
        return puntosBase;
    }

    public void setPuntosBase(int puntosBase) {
        this.puntosBase = puntosBase;
    }
}
