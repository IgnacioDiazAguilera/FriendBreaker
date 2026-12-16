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
        if (nombre == null || nombre.isBlank()){
            throw new IllegalArgumentException("ERROR: El nombre del juego es obligatorio");
        }
        if (nombre.length() > 40){
            throw new IllegalArgumentException("ERROR. El nombre del juego no puede superar los 40 caracteres");
        }
        this.nombre = nombre;
    }

    public int getJugadoresmin() {
        return jugadoresmin;
    }

    public void setJugadoresmin(int jugadoresmin) {

        if(jugadoresmin <2 || jugadoresmin > 8){
            throw new IllegalArgumentException("ERROR: La cantidad mínima de jugadores debe de estar entre los rangos 2 y 8");
        }
        if (jugadoresmax != 0){
            if (jugadoresmin > jugadoresmax) {
                throw new IllegalArgumentException("ERROR: La cantidad mínima de jugadores no puede ser mayor que la máxima. ");
            }

        }

        this.jugadoresmin = jugadoresmin;
    }

    public int getJugadoresmax() {
        return jugadoresmax;
    }

    public void setJugadoresmax(int jugadoresmax) {
        if (jugadoresmax < 2 || jugadoresmax > 8){
            throw new IllegalArgumentException("ERROR: La cantidad máxima de jugadores debe de estar entre los rangos 2 y 8 ");
        }
        if (jugadoresmax < jugadoresmin){
            throw new IllegalArgumentException("ERROR: La cantidad máxima de jugadores no puede ser menor que la cantidad mínima de jugadores");
        }
        this.jugadoresmax = jugadoresmax;
    }

    public int getPuntosBase() {
        return puntosBase;
    }

    public void setPuntosBase(int puntosBase) {
        if (puntosBase < 5 || puntosBase>30) {
            throw new IllegalArgumentException("ERROR: Los puntos base que entrega el juego deben de estar entre los rangos 5 y 30");
        }
        this.puntosBase = puntosBase;
    }
}
