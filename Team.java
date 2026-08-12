import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Groups exactly 5 players of the same GameType into a competitive team.
 *
 * OOP Concepts:
 *   ENCAPSULATION  — teamID, teamName, gameType, and members are all private.
 *                    addPlayer() enforces the 5-player cap internally rather
 *                    than relying on callers to check.
 *   ASSOCIATION    — a Team HAS-A list of Players (composition-style association).
 *   EXCEPTION HANDLING — addPlayer() throws InvalidTeamSizeException when full.
 */
public class Team implements Serializable {

    private static final long serialVersionUID = 1L;
    public  static final int  MAX_SIZE = 5;  // Flaw 4 fix: named constant, enforced below

    private int          teamID;
    private String       teamName;
    private GameType     gameType;   // Flaw 3 fix: team belongs to one game category
    private List<Player> members;

    public Team(int teamID, String teamName, GameType gameType) {
        this.teamID    = teamID;
        this.teamName  = teamName;
        this.gameType  = gameType;
        this.members   = new ArrayList<>();
    }

    // ── Getters ──────────────────────────────────────────────────────────────
    public int          getTeamID()   { return teamID;   }
    public String       getTeamName() { return teamName; }
    public GameType     getGameType() { return gameType; }
    public List<Player> getMembers()  { return members;  }

    /**
     * Adds a player to this team.
     * Flaw 4 fix: throws InvalidTeamSizeException if the team is already full.
     */
    public void addPlayer(Player p) throws InvalidTeamSizeException {
        if (members.size() >= MAX_SIZE) {
            throw new InvalidTeamSizeException(
                "Team '" + teamName + "' is already full (" + MAX_SIZE + " players max).");
        }
        members.add(p);
    }

    /** Sums each member's individual score — the team's aggregate score. */
    public double getTeamScore() {
        double total = 0;
        for (Player p : members) total += p.getTotalScore();
        return total;
    }

    public boolean isFull() {
        return members.size() == MAX_SIZE;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("[Team #%d] %-20s | %s | Score: %.1f | Members: %d/%d%n",
                teamID, teamName, gameType, getTeamScore(), members.size(), MAX_SIZE));
        for (Player p : members) {
            sb.append("   └─ ").append(p).append("\n");
        }
        return sb.toString();
    }
}
