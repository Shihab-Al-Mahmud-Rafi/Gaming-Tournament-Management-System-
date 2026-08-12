import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

/**
 * Main driver — maintains all runtime state and runs the interactive menu.
 *
 * All OOP concepts are wired together here:
 *   ENCAPSULATION      — Player/Team state mutated only through their own methods.
 *   INHERITANCE        — TeamMatch / SoloMatch stored as MatchBase references.
 *   POLYMORPHISM       — match.play() dispatches without knowing the concrete type.
 *   ABSTRACTION        — menu code only depends on MatchBase, Game, etc. contracts.
 *   ASSOCIATION        — Team has Players; Match has Teams/Players and a Game.
 *   FILE OPERATIONS    — full state (players, teams, matches) persisted on exit.
 *   EXCEPTION HANDLING — DuplicatePlayerException, InvalidTeamSizeException,
 *                        and GameTypeMismatchException caught and reported cleanly.
 */
public class Main {

    // ── State ─────────────────────────────────────────────────────────────────
    private static List<Player>    players = new ArrayList<>();
    private static List<Team>      teams   = new ArrayList<>();
    private static List<MatchBase> matches = new ArrayList<>();   // match history

    private static int playerIDCounter = 1;
    private static int teamIDCounter   = 1;

    // ── Entry Point ───────────────────────────────────────────────────────────
    @SuppressWarnings("unchecked")
    public static void main(String[] args) {

        // ── Load saved state ──────────────────────────────────────────────────
        Object lp = FileManager.load("players.dat");
        Object lt = FileManager.load("teams.dat");
        Object lm = FileManager.load("matches.dat");

        if (lp instanceof List) { players = (List<Player>)    lp; }
        if (lt instanceof List) { teams   = (List<Team>)      lt; }
        if (lm instanceof List) { matches = (List<MatchBase>) lm; }

        // Sync ID counters with loaded data
        for (Player p : players) playerIDCounter = Math.max(playerIDCounter, p.getPlayerID() + 1);
        for (Team   t : teams)   teamIDCounter   = Math.max(teamIDCounter,   t.getTeamID()   + 1);

        Scanner scanner = new Scanner(System.in);

        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║    🎮 Esports Tournament System v2.0 🎮  ║");
        System.out.println("╚══════════════════════════════════════════╝");

        // ── Main Menu Loop ────────────────────────────────────────────────────
        while (true) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":  addPlayer(scanner);                 break;
                case "2":  createTeam(scanner);                break;
                case "3":  playTeamMatch(scanner, GameType.FPS);  break;
                case "4":  playTeamMatch(scanner, GameType.MOBA); break;
                case "5":  playSoloMatch(scanner);             break;
                case "6":  showPlayers();                      break;
                case "7":  showTeams();                        break;
                case "8":  showStandings();                    break;
                case "9":  showMatchHistory();                 break;
                case "0":  exitAndSave(scanner);               return;
                default:   System.out.println("❌ Invalid option. Enter 0–9.");
            }
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // 1. ADD PLAYER
    // ═══════════════════════════════════════════════════════════════════════════
    /**
     * Flaw 1 fix: validates for duplicate name and IGN before creating the player.
     * Throws DuplicatePlayerException — caught here and reported to the user.
     */
    private static void addPlayer(Scanner sc) {
        System.out.print("Real name: ");
        String name = sc.nextLine().trim();
        System.out.print("In-game name: ");
        String ign  = sc.nextLine().trim();

        // Flaw 3 fix: player must declare a game type
        System.out.println("Game type ~ 1: FPS   2: MOBA   3: SPORTS");
        System.out.print("Choice: ");
        GameType gt = parseGameType(sc.nextLine().trim());
        if (gt == null) { System.out.println("❌ Invalid game type."); return; }

        try {
            checkDuplicate(name, ign);                          // throws if duplicate
            Player p = new Player(playerIDCounter++, name, ign, gt);
            players.add(p);
            System.out.println("✅ Player added: " + p);
        } catch (DuplicatePlayerException e) {
            System.out.println("❌ " + e.getMessage());
        }
    }

    /**
     * Flaw 1 fix: checks both name and IGN against existing players.
     * EXCEPTION HANDLING — throws DuplicatePlayerException rather than returning
     * a boolean, so the caller is forced to handle it.
     */
    private static void checkDuplicate(String name, String ign) throws DuplicatePlayerException {
        for (Player p : players) {
            if (p.getName().equalsIgnoreCase(name)) {
                throw new DuplicatePlayerException(
                    "A player named '" + name + "' already exists.");
            }
            if (p.getInGameName().equalsIgnoreCase(ign)) {
                throw new DuplicatePlayerException(
                    "IGN '" + ign + "' is already taken.");
            }
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // 2. CREATE TEAM
    // ═══════════════════════════════════════════════════════════════════════════
    /**
     * Flaw 3 fix: team type is selected first; only matching unassigned players shown.
     * Flaw 4 fix: addPlayer() enforces the 5-player cap; loop stops at MAX_SIZE.
     * Flaw 5 fix: selected players are marked inTeam=true and hidden from future lists.
     */
    private static void createTeam(Scanner sc) {
        System.out.println("Game type for this team — 1: FPS   2: MOBA   (SPORTS teams not needed for solo)");
        System.out.print("Choice: ");
        GameType gt = parseGameType(sc.nextLine().trim());
        if (gt == null || gt == GameType.SPORTS) {
            System.out.println("❌ Teams are for FPS or MOBA only. Sports matches are solo.");
            return;
        }

        // Flaw 3 + 5 fix: filter by game type AND availability
        List<Player> available = players.stream()
                .filter(p -> p.getGameType() == gt && !p.isInTeam())
                .collect(Collectors.toList());

        if (available.isEmpty()) {
            System.out.println("⚠️  No available " + gt + " players. Add players first.");
            return;
        }

        System.out.print("Team name: ");
        String teamName = sc.nextLine().trim();
        Team team = new Team(teamIDCounter++, teamName, gt);

        System.out.println("Available " + gt + " players (need exactly " + Team.MAX_SIZE + "):");
        for (int i = 0; i < available.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + available.get(i));
        }

        List<Player> toAdd = new ArrayList<>();
        while (toAdd.size() < Team.MAX_SIZE) {
            int remaining = Team.MAX_SIZE - toAdd.size();
            System.out.printf("Select player (%d more needed, 0 to cancel): ", remaining);
            int idx = parseIndex(sc.nextLine().trim(), available.size());

            if (idx == -2) {    // user entered 0
                System.out.println("⚠️  Team creation cancelled.");
                teamIDCounter--;
                return;
            }
            if (idx < 0) {
                System.out.println("❌ Invalid selection.");
                continue;
            }

            Player chosen = available.get(idx);
            if (toAdd.contains(chosen)) {
                System.out.println("⚠️  Already selected. Choose a different player.");
                continue;
            }
            toAdd.add(chosen);
            System.out.println("  ✔ Added: " + chosen.getInGameName());
        }

        // Commit: add to team and mark as assigned
        for (Player p : toAdd) {
            try {
                team.addPlayer(p);           // Flaw 4 fix: throws if > 5
                p.setInTeam(true);           // Flaw 5 fix: remove from pool
            } catch (InvalidTeamSizeException e) {
                System.out.println("❌ " + e.getMessage());
                return;
            }
        }

        teams.add(team);
        System.out.println("✅ Team '" + teamName + "' created with " + team.getMembers().size() + " players.");
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // 3 & 4. PLAY TEAM MATCH  (FPS or MOBA)
    // ═══════════════════════════════════════════════════════════════════════════
    /**
     * Flaw 3 fix: only teams of the requested GameType are shown.
     * Flaw 4 fix: TeamMatch.play() validates the 5-player floor and throws.
     */
    private static void playTeamMatch(Scanner sc, GameType gt) {
        // Flaw 3 fix: filter teams by game type
        List<Team> eligible = teams.stream()
                .filter(t -> t.getGameType() == gt)
                .collect(Collectors.toList());

        if (eligible.size() < 2) {
            System.out.println("⚠️  Need at least 2 " + gt + " teams. Create more teams first.");
            return;
        }

        System.out.println("Select Team A:");
        printTeamList(eligible);
        int idxA = parseIndex(sc.nextLine().trim(), eligible.size());

        System.out.println("Select Team B:");
        printTeamList(eligible);
        int idxB = parseIndex(sc.nextLine().trim(), eligible.size());

        if (idxA < 0 || idxB < 0 || idxA == idxB) {
            System.out.println("❌ Invalid selection — teams must differ.");
            return;
        }

        Game game = (gt == GameType.FPS) ? new FPSGame() : new MOBAGame();

        try {
            // INHERITANCE + POLYMORPHISM: stored as MatchBase, concrete type is TeamMatch
            MatchBase match = new TeamMatch(eligible.get(idxA), eligible.get(idxB), game);
            match.play();                    // Polymorphism: dispatches to TeamMatch.play()
            matches.add(match);
            System.out.println("\n📋 Result: " + match.getSummary());
        } catch (GameTypeMismatchException e) {
            System.out.println("❌ Type error: " + e.getMessage());
        } catch (InvalidTeamSizeException e) {
            System.out.println("❌ Team size error: " + e.getMessage());
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // 5. PLAY SOLO SPORTS MATCH
    // ═══════════════════════════════════════════════════════════════════════════
    /**
     * Flaw 6 fix: new 1v1 mode. Uses SoloMatch (extends MatchBase) and SportsGame.
     * Flaw 3 fix: only SPORTS-type players are shown.
     */
    private static void playSoloMatch(Scanner sc) {
        // Flaw 3 fix: only SPORTS players shown
        List<Player> sportPlayers = players.stream()
                .filter(p -> p.getGameType() == GameType.SPORTS)
                .collect(Collectors.toList());

        if (sportPlayers.size() < 2) {
            System.out.println("⚠️  Need at least 2 SPORTS players. Add SPORTS-type players first.");
            return;
        }

        System.out.println("Select Player A:");
        for (int i = 0; i < sportPlayers.size(); i++)
            System.out.println("  " + (i + 1) + ". " + sportPlayers.get(i));

        int idxA = parseIndex(sc.nextLine().trim(), sportPlayers.size());

        System.out.println("Select Player B:");
        for (int i = 0; i < sportPlayers.size(); i++)
            System.out.println("  " + (i + 1) + ". " + sportPlayers.get(i));

        int idxB = parseIndex(sc.nextLine().trim(), sportPlayers.size());

        if (idxA < 0 || idxB < 0 || idxA == idxB) {
            System.out.println("❌ Invalid selection — players must differ.");
            return;
        }

        try {
            // POLYMORPHISM: stored as MatchBase, concrete type is SoloMatch
            MatchBase match = new SoloMatch(
                    sportPlayers.get(idxA), sportPlayers.get(idxB), new SportsGame());
            match.play();            // Polymorphism: dispatches to SoloMatch.play()
            matches.add(match);
            System.out.println("\n📋 Result: " + match.getSummary());
        } catch (GameTypeMismatchException e) {
            System.out.println("❌ Type error: " + e.getMessage());
        } catch (InvalidTeamSizeException e) {
            System.out.println("❌ " + e.getMessage());   // never thrown by SoloMatch, safe
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // DISPLAY HELPERS
    // ═══════════════════════════════════════════════════════════════════════════
    private static void showPlayers() {
        if (players.isEmpty()) { System.out.println("⚠️  No players registered."); return; }
        System.out.println("\n===== ALL PLAYERS =====");
        for (Player p : players) System.out.println("  " + p);
    }

    private static void showTeams() {
        if (teams.isEmpty()) { System.out.println("⚠️  No teams created."); return; }
        System.out.println("\n===== ALL TEAMS =====");
        for (Team t : teams) System.out.println(t);
    }

    private static void showStandings() {
        if (teams.isEmpty()) { System.out.println("⚠️  No teams to rank."); return; }
        Tournament tournament = new Tournament();
        for (Team t : teams) tournament.addTeam(t);
        tournament.showStandings();
    }

    private static void showMatchHistory() {
        if (matches.isEmpty()) { System.out.println("⚠️  No matches played yet."); return; }
        System.out.println("\n===== MATCH HISTORY =====");
        for (int i = 0; i < matches.size(); i++) {
            System.out.printf("  #%d  %s%n", i + 1, matches.get(i).getSummary());
        }
    }

    // ── Exit & Save ───────────────────────────────────────────────────────────
    /**
     * FILE OPERATIONS: saves all three lists to separate .dat files.
     * Demonstrated here; mechanism is inside FileManager.
     */
    private static void exitAndSave(Scanner sc) {
        FileManager.save("players.dat", players);
        FileManager.save("teams.dat",   teams);
        FileManager.save("matches.dat", matches);
        System.out.println("👋 Goodbye!");
        sc.close();
    }

    // ── Utility ───────────────────────────────────────────────────────────────
    private static void printMenu() {
        System.out.println("\n╔─────────── MENU ──────────────────╗");
        System.out.println("║ 1. Add Player                     ║");
        System.out.println("║ 2. Create Team (FPS / MOBA)       ║");
        System.out.println("║ 3. Play FPS  Team Match           ║");
        System.out.println("║ 4. Play MOBA Team Match           ║");
        System.out.println("║ 5. Play Solo Sports Match (1v1)   ║");
        System.out.println("║ 6. Show All Players               ║");
        System.out.println("║ 7. Show All Teams                 ║");
        System.out.println("║ 8. Tournament Standings           ║");
        System.out.println("║ 9. Match History                  ║");
        System.out.println("║ 0. Exit & Save                    ║");
        System.out.println("╚───────────────────────────────────╝");
        System.out.print("Choice: ");
    }

    private static void printTeamList(List<Team> list) {
        for (int i = 0; i < list.size(); i++) {
            System.out.printf("  %d. %-20s | Members: %d | Score: %.1f%n",
                    i + 1, list.get(i).getTeamName(),
                    list.get(i).getMembers().size(),
                    list.get(i).getTeamScore());
        }
        System.out.print("Enter number: ");
    }

    /** Returns -2 for "0" (cancel), -1 for invalid, 0-based index otherwise. */
    private static int parseIndex(String input, int max) {
        try {
            int i = Integer.parseInt(input);
            if (i == 0) return -2;
            i--;
            return (i >= 0 && i < max) ? i : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static GameType parseGameType(String input) {
        return switch (input) {
            case "1" -> GameType.FPS;
            case "2" -> GameType.MOBA;
            case "3" -> GameType.SPORTS;
            default  -> null;
        };
    }
}
