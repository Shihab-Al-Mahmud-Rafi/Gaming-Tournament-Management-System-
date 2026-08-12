import java.util.Random;

/**
 * Handles a 1v1 solo match for the SPORTS game type.
 * No teams are involved — two individual players compete directly.
 *
 * OOP Concepts:
 *   INHERITANCE  — extends MatchBase; shares the game reference and the
 *                  abstract play() / getSummary() contract.
 *   POLYMORPHISM — game.startMatch() and game.calculateScore() dispatch to
 *                  SportsGame's overridden implementations.
 *   ABSTRACTION  — callers work with MatchBase references; the 1v1 mechanics
 *                  are hidden inside this class.
 */
public class SoloMatch extends MatchBase {

    private static final long serialVersionUID = 1L;

    private Player playerA;
    private Player playerB;
    private String summary = "Match not yet played.";

    /**
     * @throws GameTypeMismatchException if either player is not a SPORTS-type player.
     */
    public SoloMatch(Player playerA, Player playerB, Game game) throws GameTypeMismatchException {
        super(game);
        if (playerA.getGameType() != GameType.SPORTS || playerB.getGameType() != GameType.SPORTS) {
            throw new GameTypeMismatchException(
                "Solo Sports matches require both players to be SPORTS-type. " +
                playerA.getInGameName() + " is " + playerA.getGameType() + ", " +
                playerB.getInGameName() + " is " + playerB.getGameType() + ".");
        }
        this.playerA = playerA;
        this.playerB = playerB;
    }

    /**
     * Simulates a 1v1 Sports match.
     * play() is declared to throw InvalidTeamSizeException (inherited contract)
     * but never actually throws it here — solo matches have no team-size constraint.
     */
    @Override
    public void play() throws InvalidTeamSizeException {
        // Flaw 6 fix: SportsGame.startMatch() is called here via polymorphism
        game.startMatch();
        System.out.println("🎯  " + playerA.getInGameName() + " vs " + playerB.getInGameName());
        System.out.println("─".repeat(50));

        Random rand  = new Random();
        int aSpeed   = rand.nextInt(10) + 1, aAccuracy = rand.nextInt(10) + 1;
        int bSpeed   = rand.nextInt(10) + 1, bAccuracy = rand.nextInt(10) + 1;

        // Polymorphism: dispatches to SportsGame.calculateScore()
        double scoreA = game.calculateScore(aSpeed, aAccuracy);
        double scoreB = game.calculateScore(bSpeed, bAccuracy);

        playerA.updateScore(scoreA);
        playerB.updateScore(scoreB);

        System.out.printf("  %-15s earned %.1f pts%n", playerA.getInGameName(), scoreA);
        System.out.printf("  %-15s earned %.1f pts%n", playerB.getInGameName(), scoreB);

        Player winner = (scoreA >= scoreB) ? playerA : playerB;
        Player loser  = (winner == playerA) ? playerB : playerA;
        System.out.println("\n🏆 Winner: " + winner.getInGameName());

        summary = winner.getInGameName() + " def. " + loser.getInGameName() +
                  " (" + String.format("%.1f", scoreA) + " – " + String.format("%.1f", scoreB) + ")";
    }

    @Override
    public String getSummary() { return summary; }
}
