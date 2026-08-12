import java.io.Serializable;

/**
 * Abstract base class for all match types in the tournament system.
 *
 * OOP Concepts:
 *   ABSTRACTION    — defines the contract (play, getSummary) without dictating
 *                    HOW team-based or solo matches execute their logic.
 *   INHERITANCE    — TeamMatch and SoloMatch extend this to specialise behaviour.
 *   POLYMORPHISM   — a List<MatchBase> can hold both TeamMatch and SoloMatch
 *                    objects; calling play() dispatches to the correct override.
 *   SERIALIZABLE   — the entire match history can be persisted to disk.
 */
public abstract class MatchBase implements Serializable {

    private static final long serialVersionUID = 1L;

    protected Game game;

    public MatchBase(Game game) {
        this.game = game;
    }

    /**
     * Simulates the match. Implementations handle team-size validation and
     * individual score distribution internally.
     *
     * @throws InvalidTeamSizeException if a required team has fewer than 5 players.
     */
    public abstract void play() throws InvalidTeamSizeException;

    /** Returns a human-readable one-line result after play() completes. */
    public abstract String getSummary();
}
