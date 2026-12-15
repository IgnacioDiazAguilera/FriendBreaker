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
        setPrestigio(prestigio);;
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
        this.nickname = nickname;
    }

    public int getPts() {
        return pts;
    }

    public void setPts(int pts) {
        this.pts = pts;
    }

    public int getPrestigio() {
        return prestigio;
    }

    public void setPrestigio(int prestigio) {
        this.prestigio = prestigio;
    }
}
