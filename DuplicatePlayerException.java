/**
 * Thrown when a player with the same name or IGN already exists.
 * Demonstrates EXCEPTION HANDLING — custom checked exception for business rule violations.
 */
public class DuplicatePlayerException extends Exception {
    public DuplicatePlayerException(String message) {
        super(message);
    }
}
