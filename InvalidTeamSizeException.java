/**
 * Thrown when a team exceeds the maximum size during construction,
 * or when a match is attempted with an under-sized team.
 * Demonstrates EXCEPTION HANDLING — enforces the "exactly 5 players" constraint.
 */
public class InvalidTeamSizeException extends Exception {
    public InvalidTeamSizeException(String message) {
        super(message);
    }
}
