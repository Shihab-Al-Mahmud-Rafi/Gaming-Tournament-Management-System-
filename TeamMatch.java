import java.util.List;
import java.util.Random;

/**
 * Handles a 5v5 team-based match for FPS or MOBA game types.
 *
 * OOP Concepts:
 *   INHERITANCE    — extends MatchBase, reusing the game reference and contract.
 *   POLYMORPHISM   — game.startMatch() and game.calculateScore() dispatch to the
 *                    concrete FPSGame or MOBAGame implementation at runtime.
 *   ENCAPSULATION  — individual score distribution is a private implementation
 *                    detail hidden from callers.
 *   EXCEPTION HANDLING — play() throws InvalidTeamSizeException if either team
 *                    has fewer than 5 members before the match begins.
 */
public class TeamMatch extends MatchBase {

    private static final long serialVersionUID = 1L;

    private Team   teamA;
    private Team   teamB;
    private String summary = "Match not yet played.";

    /**
     * @throws GameTypeMismatchException if the two teams are not of the same game type.
     */
    public TeamMatch(Team teamA, Team teamB, Game game) throws GameTypeMismatchException {
        super(game);
        if (teamA.getGameType() != teamB.getGameType()) {
            throw new GameTypeMismatchException(
                "Cannot match " + teamA.getGameType() + " team against " + teamB.getGameType() + " team.");
        }
        this.teamA = teamA;
        this.teamB = teamB;
    }

    /**
     * Runs the match simulation.
     * Flaw 2 fix: each player receives a unique randomised share of team points,
     *             not an equal split.
     * Flaw 4 fix: throws InvalidTeamSizeException if either team lacks 5 players.
     */
    @Override
    public void play() throws InvalidTeamSizeException {
        if (teamA.getMembers().size() < Team.MAX_SIZE) {
            throw new InvalidTeamSizeException(
                "'" + teamA.getTeamName() + "' needs " + Team.MAX_SIZE +
                " players (currently has " + teamA.getMembers().size() + ").");
        }
        if (teamB.getMembers().size() < Team.MAX_SIZE) {
            throw new InvalidTeamSizeException(
                "'" + teamB.getTeamName() + "' needs " + Team.MAX_SIZE +
                " players (currently has " + teamB.getMembers().size() + ").");
        }

        // Polymorphism: the concrete startMatch() of FPSGame or MOBAGame is called
        game.startMatch();
        System.out.println("⚔️   " + teamA.getTeamName() + " vs " + teamB.getTeamName());
        System.out.println("─".repeat(50));

        Random rand = new Random();

        // Random match stats per team
        int aMain = rand.nextInt(15) + 1, aAssist = rand.nextInt(10) + 1;
        int bMain = rand.nextInt(15) + 1, bAssist = rand.nextInt(10) + 1;

        // Polymorphism: calculateScore dispatches to FPS or MOBA formula
        double totalA = game.calculateScore(aMain, aAssist);
        double totalB = game.calculateScore(bMain, bAssist);

        System.out.printf("  %s total match score: %.1f%n", teamA.getTeamName(), totalA);
        distributeIndividually(teamA.getMembers(), totalA, rand);

        System.out.printf("  %s total match score: %.1f%n", teamB.getTeamName(), totalB);
        distributeIndividually(teamB.getMembers(), totalB, rand);

        Team   winner = (totalA >= totalB) ? teamA : teamB;
        Team   loser  = (winner == teamA) ? teamB : teamA;
        System.out.println("\n🏆 Winner: " + winner.getTeamName());

        summary = winner.getTeamName() + " def. " + loser.getTeamName() +
                  " (" + String.format("%.1f", totalA) + " – " + String.format("%.1f", totalB) + ")";
    }

    /**
     * Flaw 2 fix: distributes the team's total score among members using
     * randomised weights — each player earns a different amount.
     */
    private void distributeIndividually(List<Player> members, double teamTotal, Random rand) {
        int n = members.size();
        double[] weights = new double[n];
        double   sum     = 0;

        for (int i = 0; i < n; i++) {
            weights[i] = 0.5 + rand.nextDouble();  // weight in [0.5, 1.5]
            sum += weights[i];
        }

        for (int i = 0; i < n; i++) {
            double share = (weights[i] / sum) * teamTotal;
            members.get(i).updateScore(share);
            System.out.printf("    └─ %-15s earned %6.1f pts%n",
                    members.get(i).getInGameName(), share);
        }
    }

    @Override
    public String getSummary() { return summary; }
}
