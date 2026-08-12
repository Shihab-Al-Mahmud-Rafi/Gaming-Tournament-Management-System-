public class MOBAGame extends Game {

    public MOBAGame() {
        super("MOBA Game");
    }

    @Override
    public void startMatch() {
        System.out.println("🗡️  MOBA Match Started!");
    }

    @Override
    public double calculateScore(int objectives, int assists) {
        return objectives * 50 + assists * 10;
    }
}
