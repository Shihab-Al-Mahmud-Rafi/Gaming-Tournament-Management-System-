/**
 * A 1v1 competitive sports simulation game.
 *
 * OOP Concepts:
 *   INHERITANCE  — extends the abstract Game class, inheriting gameName storage.
 *   POLYMORPHISM — overrides startMatch() and calculateScore() with sport-specific
 *                  behaviour; callers (SoloMatch) never need to know this is a
 *                  SportsGame specifically.
 *   ABSTRACTION  — fulfils the abstract calculateScore() contract declared in Game.
 */
public class SportsGame extends Game {

    public SportsGame() {
        super("Sports Game");
    }

    /**
     * Polymorphism: unique startMatch() behaviour distinct from FPS/MOBA.
     */
    @Override
    public void startMatch() {
        System.out.println("🏅 Sports 1v1 Match Started!");
    }

    /**
     * Polymorphism: sport-specific scoring formula.
     * @param speed    how quickly the player reacted / moved
     * @param accuracy precision of the player's actions
     * @return         computed match score for this player
     */
    @Override
    public double calculateScore(int speed, int accuracy) {
        return speed * 20.0 + accuracy * 15.0;
    }
}
