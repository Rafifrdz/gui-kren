public class GameState {
    private int score;
    private int stability;
    private int chapter;
    private int level;
    private int remainingSeconds;
    private int operationsUsed;

    public GameState() {
        stability = 100;
    }

    public void addScore(int points) { score = Math.max(0, score + points); }
    public void damage(int amount) { stability = Math.max(0, stability - Math.max(0, amount)); }
    public void heal(int amount) { stability = Math.min(100, stability + Math.max(0, amount)); }
    public boolean isGameOver() { return stability <= 0; }
    public void resetForLevel(Mission mission) {
        chapter = mission.getChapterNumber();
        level = mission.getLevelNumber();
        remainingSeconds = mission.getTimeLimitSeconds();
        operationsUsed = 0;
        stability = 100;
    }
    public int getScore() { return score; }
    public int getStability() { return stability; }
    public int getChapter() { return chapter; }
    public int getLevel() { return level; }
    public int getRemainingSeconds() { return remainingSeconds; }
    public int getOperationsUsed() { return operationsUsed; }
    public void useOperation() { operationsUsed++; }
    public void tickSecond() { if (remainingSeconds > 0) remainingSeconds--; }
}
