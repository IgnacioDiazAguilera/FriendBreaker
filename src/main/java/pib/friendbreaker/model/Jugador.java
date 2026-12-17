package pib.friendbreaker.model;

public class Jugador {
    private int id;
    private String nickname;
    private int pts;
    private int prestigio;

    public Jugador(int id, String nickname, int pts, int prestigio) {
        setId(id);
        setNickname(nickname);
        setPts(pts);
        setPrestigio(prestigio);
    }

    public Jugador(String nickname, int pts, int prestigio) {
        setNickname(nickname);
        setPts(pts);
        setPrestigio(prestigio);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        if(nickname == null || nickname.isBlank()){
            throw new IllegalArgumentException("ERROR: Nickname no puede ir vacío");
        }
        if (nickname.length() > 30){
            throw new IllegalArgumentException("ERROR: Nickname no puede superar los 30 caracteres");
        }
        this.nickname = nickname;
    }

    public int getPts() {
        return pts;
    }

    public void setPts(int pts) {
        if (pts < 0){
            throw new IllegalArgumentException("ERROR: Los puntos no pueden ser negativos");
        }
        this.pts = pts;
    }

    public int getPrestigio() {
        return prestigio;
    }

    public void setPrestigio(int prestigio) {
        if(prestigio < 0){
            throw new IllegalArgumentException("ERROR: El prestigio no puede ser negativo");
        }
        this.prestigio = prestigio;
    }
}
