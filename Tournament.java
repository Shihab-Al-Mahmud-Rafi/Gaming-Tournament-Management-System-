import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Tournament implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<Team> teams;

    public Tournament() {
        this.teams = new ArrayList<>();
    }

    public void addTeam(Team t) {
        teams.add(t);
    }

    public List<Team> getTeams() {
        return teams;
    }

    public void showStandings() {
        if (teams.isEmpty()) {
            System.out.println("No teams registered yet.");
            return;
        }

        // Lambda expression to sort teams by score descending
        teams.sort((a, b) -> Double.compare(b.getTeamScore(), a.getTeamScore()));

        System.out.println("========== 🏆 TOURNAMENT STANDINGS 🏆 ==========");
        int rank = 1;
        for (Team t : teams) {
            System.out.printf("#%d | %-20s | Total Score: %.1f%n",
                    rank++, t.getTeamName(), t.getTeamScore());
        }
        System.out.println("=================================================");
    }
}
