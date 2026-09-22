import java.util.List;

public class MissionManager {
    public enum Operation { TAMBAH_DEPAN, TAMBAH_BELAKANG, HAPUS_DEPAN, HAPUS_NILAI, CARI }
    private final List<Mission> missions = Mission.mvpMissions();
    private final GameState state = new GameState();
    private Mission activeMission;
    private HUDPanel hud;
    private NullPointerGhost ghost;
    private int objectiveProgress;
    private boolean running;
    private final javax.swing.Timer missionTimer = AnimationUtil.timer(1000, event -> {
        if (!running || activeMission == null || activeMission.getTimeLimitSeconds() == 0) return;
        state.tickSecond();
        if (state.getRemainingSeconds() <= 0) fail();
        else hud.repaint();
    });

    public void start(Mission mission, HUDPanel hud) {
        this.activeMission = mission;
        this.hud = hud;
        this.ghost = new NullPointerGhost(hud);
        hud.setGhost(ghost);
        state.resetForLevel(mission);
        objectiveProgress = 0;
        running = true;
        hud.setMission(mission, state);
        missionTimer.stop();
        if (mission.getTimeLimitSeconds() > 0) missionTimer.start();
    }

    public void onOperation(Operation operation, int value, boolean valid, int listSize) {
        if (!running || activeMission == null) return;
        state.useOperation();
        if (!valid) {
            state.damage(20);
            ghost.appear("CEK isEmpty() DULU  //  HAPUS DARI LIST KOSONG");
            if (activeMission.getObjectiveType() == Mission.ObjectiveType.HAPUS_DEPAN && listSize == 0) {
                objectiveProgress = activeMission.getObjectiveTarget();
                hud.setProgress(objectiveProgress);
            }
            if (state.isGameOver()) fail();
            else if (objectiveProgress >= activeMission.getObjectiveTarget()) complete();
            hud.repaint();
            return;
        }
        state.addScore(10);
        Mission.ObjectiveType type = activeMission.getObjectiveType();
        boolean matches = type == Mission.ObjectiveType.TAMBAH_DEPAN && operation == Operation.TAMBAH_DEPAN
                || type == Mission.ObjectiveType.TAMBAH_BELAKANG && operation == Operation.TAMBAH_BELAKANG
                || type == Mission.ObjectiveType.HAPUS_DEPAN && operation == Operation.HAPUS_DEPAN
                || type == Mission.ObjectiveType.JUMLAH_GERBONG && listSize >= activeMission.getObjectiveTarget();
        if (matches && objectiveProgress < activeMission.getObjectiveTarget()) objectiveProgress++;
        hud.setProgress(objectiveProgress);
        hud.showFeedback("+10 FUEL POINTS", UITheme.GREEN);
        if (objectiveProgress >= activeMission.getObjectiveTarget()) complete();
    }

    private void complete() {
        running = false;
        int extra = Math.max(0, state.getOperationsUsed() - activeMission.getMaxOptimalOperations());
        int stars = extra == 0 ? 3 : extra == 1 ? 2 : 1;
        state.addScore(stars * 50);
        hud.setComplete(stars, () -> {}, () -> reset());
    }

    private void fail() { running = false; hud.setFailed(this::reset); }
    public void reset() { if (activeMission != null) start(activeMission, hud); }
    public GameState getState() { return state; }
    public Mission getActiveMission() { return activeMission; }
    public List<Mission> getMissions() { return missions; }
}
