public class RegisteredPlayer extends User {

    private Player player;

    public RegisteredPlayer(String username, String password, Player player) {
        super(username, password);
        this.player = player;
    }

    public Player getPlayer() {
        return player;
    }

    @Override
    public String toString() {
        return "[RegisteredPlayer] " + getUsername() + " → " + player.getInGameName();
    }
}
