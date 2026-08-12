import java.io.*;

/**
 * Utility class for persisting and restoring system state via Java Object Serialization.
 *
 * OOP Concepts:
 *   FILE OPERATIONS    — uses ObjectOutputStream / ObjectInputStream to write and
 *                        read the full object graph (players, teams, match history)
 *                        to binary .dat files on disk.
 *   EXCEPTION HANDLING — every I/O error is caught and reported without crashing
 *                        the application; the caller receives null on failure.
 *   ENCAPSULATION      — I/O mechanics are hidden inside static methods; callers
 *                        only provide a filename and the object to save or load.
 */
public class FileManager {

    // ── Save ─────────────────────────────────────────────────────────────────
    /**
     * Serializes {@code obj} to {@code filename}.
     * IOException is caught internally — the app continues even if saving fails.
     */
    public static void save(String filename, Object obj) {
        try (ObjectOutputStream oos =
                     new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(obj);
            System.out.println("✅ Saved → " + filename);
        } catch (IOException e) {
            System.out.println("❌ Save failed for '" + filename + "': " + e.getMessage());
        }
    }

    // ── Load ─────────────────────────────────────────────────────────────────
    /**
     * Deserializes an object from {@code filename}.
     * Returns null (and prints a warning) if the file does not exist or is corrupt.
     * Multi-catch handles both IOException and ClassNotFoundException gracefully.
     */
    public static Object load(String filename) {
        try (ObjectInputStream ois =
                     new ObjectInputStream(new FileInputStream(filename))) {
            Object obj = ois.readObject();
            System.out.println("✅ Loaded ← " + filename);
            return obj;
        } catch (FileNotFoundException e) {
            // Normal on first run — no data file yet
            System.out.println("ℹ️  No saved data found for '" + filename + "' (starting fresh).");
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("⚠️  Could not load '" + filename + "': " + e.getMessage());
        }
        return null;
    }
}
