/**
 * Thrown when a match is attempted between players or teams of incompatible game types,
 * or when a SPORTS-type player is added to an FPS/MOBA team.
 * Demonstrates EXCEPTION HANDLING — guards the type-safety of match creation.
 */
public class GameTypeMismatchException extends Exception {
    public GameTypeMismatchException(String message) {
        super(message);
    }
}
