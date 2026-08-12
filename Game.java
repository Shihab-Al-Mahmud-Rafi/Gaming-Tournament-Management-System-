import java.io.Serializable;

public abstract class Game implements Playable, Serializable {

    private static final long serialVersionUID = 1L;

    private String gameName;

    public Game(String gameName) {
        this.gameName = gameName;
    }

    public String getGameName() {
        return gameName;
    }

    // Forces child classes to implement their own scoring logic
    public abstract double calculateScore(int a, int b);
}
