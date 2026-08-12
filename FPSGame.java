public class FPSGame extends Game {

    public FPSGame() {
        super("FPS Game");
    }

    @Override
    public void startMatch() {
        System.out.println("🔫 FPS Match Started!");
    }

    @Override
    public double calculateScore(int kills, int assists) {
        return kills * 10 + assists * 5;
    }
}
