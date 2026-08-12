import java.io.Serializable;

/**
 * Represents a registered competitive player.
 *
 * OOP Concepts:
 *   ENCAPSULATION — all fields are private; controlled via getters and a
 *                   single mutator (updateScore). The 'inTeam' flag is the
 *                   single source of truth for player availability.
 */
public class Player implements Serializable {

    private static final long serialVersionUID = 1L;

    private int      playerID;
    private String   name;
    private String   inGameName;
    private double   totalScore;
    private GameType gameType;  // Flaw 3 fix: every player has a declared game type
    private boolean  inTeam;    // Flaw 5 fix: tracks team-membership exclusivity

    public Player(int playerID, String name, String inGameName, GameType gameType) {
        this.playerID   = playerID;
        this.name       = name;
        this.inGameName = inGameName;
        this.gameType   = gameType;
        this.totalScore = 0;
        this.inTeam     = false;
    }

    // ── Getters ──────────────────────────────────────────────────────────────
    public int      getPlayerID()   { return playerID;   }
    public String   getName()       { return name;       }
    public String   getInGameName() { return inGameName; }
    public double   getTotalScore() { return totalScore; }
    public GameType getGameType()   { return gameType;   }
    public boolean  isInTeam()      { return inTeam;     }

    // ── Mutators ─────────────────────────────────────────────────────────────
    public void updateScore(double score) { this.totalScore += score; }
    public void setInTeam(boolean inTeam) { this.inTeam = inTeam;    }

    @Override
    public String toString() {
        String status = inTeam ? " [ASSIGNED]" : " [AVAILABLE]";
        return String.format("[#%d] %-15s IGN: %-15s | %s%s | Score: %.1f",
                playerID, name, inGameName, gameType, status, totalScore);
    }
}
