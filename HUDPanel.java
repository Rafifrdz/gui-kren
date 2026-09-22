import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class HUDPanel extends JPanel {
    private Mission mission;
    private GameState state;
    private int progress;
    private String feedbackText;
    private Color feedbackColor;
    private double feedbackLife;
    private boolean complete;
    private boolean failed;
    private int earnedStars;
    private Runnable continueAction;
    private Runnable retryAction;
    private NullPointerGhost ghost;
    private NeonButton primaryResultButton;
    private NeonButton secondaryResultButton;

    public HUDPanel() {
        setOpaque(false);
        setDoubleBuffered(true);
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(900, 270);
    }

    public void setMission(Mission mission, GameState state) {
        this.mission = mission;
        this.state = state;
        this.progress = 0;
        this.complete = false;
        this.failed = false;
        this.feedbackLife = 0;
        removeResultButtons();
        repaint();
    }

    public void setGhost(NullPointerGhost ghost) { this.ghost = ghost; }
    public void setProgress(int progress) { this.progress = progress; repaint(); }
    public void setComplete(int stars, Runnable continueAction, Runnable retryAction) {
        complete = true; earnedStars = stars; this.continueAction = continueAction; this.retryAction = retryAction;
        showResultButtons(true);
        repaint();
    }
    public void setFailed(Runnable retryAction) {
        failed = true; this.retryAction = retryAction;
        showResultButtons(false);
        repaint();
    }
    public void showFeedback(String text, Color color) { feedbackText = text; feedbackColor = color; feedbackLife = 1.0; repaint(); }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D graphics = (Graphics2D) g.create();
        UITheme.quality(graphics);
        if (mission != null && state != null) {
            drawMissionCard(graphics);
            drawStats(graphics);
        }
        if (feedbackLife > 0) {
            graphics.setColor(UITheme.withAlpha(feedbackColor, (int) (feedbackLife * 255)));
            graphics.setFont(UITheme.BODY_BOLD);
            graphics.drawString(feedbackText, 34, getHeight() - 28 - (int) ((1.0 - feedbackLife) * 28));
        }
        if (ghost != null) ghost.paint(graphics, getWidth(), getHeight());
        if (complete || failed) drawResultOverlay(graphics);
        graphics.dispose();
    }

    private void drawMissionCard(Graphics2D g) {
        panel(g, 20, 18, Math.min(520, getWidth() - 40), 124);
        g.setFont(UITheme.LABEL); g.setColor(UITheme.CYAN);
        g.drawString(String.format("CHAPTER %02d  /  LEVEL %02d", mission.getChapterNumber(), mission.getLevelNumber()), 38, 43);
        g.setFont(UITheme.TITLE_BOLD.deriveFont(18f)); g.setColor(UITheme.TEXT);
        g.drawString(mission.getTitle().toUpperCase(), 38, 69);
        g.setFont(UITheme.BODY); g.setColor(UITheme.MUTED);
        String briefing = mission.getBriefingText();
        g.drawString(briefing.length() > 68 ? briefing.substring(0, 68) + "..." : briefing, 38, 92);
        g.setColor(UITheme.CYAN); g.drawString(mission.objectiveText(), 38, 118);
        int barWidth = 250;
        g.setColor(UITheme.BORDER); g.fillRoundRect(300, 106, barWidth, 8, 8, 8);
        g.setPaint(new GradientPaint(300, 0, UITheme.CYAN, 300 + barWidth, 0, UITheme.PURPLE));
        g.fillRoundRect(300, 106, (int) (barWidth * Math.min(1.0, progress / (double) Math.max(1, mission.getObjectiveTarget()))), 8, 8, 8);
        g.setFont(UITheme.LABEL); g.setColor(UITheme.MONO_TEXT);
        g.drawString(progress + " / " + mission.getObjectiveTarget(), 300, 96);
    }

    private void drawStats(Graphics2D g) {
        int x = Math.max(560, getWidth() - 280);
        panel(g, x, 18, Math.min(250, getWidth() - x - 20), 124);
        g.setFont(UITheme.LABEL); g.setColor(UITheme.MUTED); g.drawString("CHAIN STABILITY", x + 18, 43);
        Color health = state.getStability() < 30 ? UITheme.RED : state.getStability() < 60 ? UITheme.GOLD : UITheme.GREEN;
        g.setColor(UITheme.BORDER); g.fillRoundRect(x + 18, 54, 210, 12, 8, 8);
        g.setColor(health); g.fillRoundRect(x + 18, 54, (int) (210 * state.getStability() / 100.0), 12, 8, 8);
        g.setFont(UITheme.TITLE_BOLD.deriveFont(20f)); g.setColor(health); g.drawString(state.getStability() + "%", x + 18, 91);
        g.setFont(UITheme.LABEL); g.setColor(UITheme.GOLD); g.drawString("SCORE  " + state.getScore(), x + 112, 78);
        g.setColor(UITheme.CYAN); g.drawString("OPS  " + state.getOperationsUsed(), x + 112, 98);
        g.setColor(mission.getTimeLimitSeconds() > 0 && state.getRemainingSeconds() < 5 ? UITheme.RED : UITheme.MUTED);
        g.drawString(mission.getTimeLimitSeconds() > 0 ? "TIME  " + state.getRemainingSeconds() + "s" : "TIME  --", x + 112, 118);
    }

    private void drawResultOverlay(Graphics2D g) {
        g.setColor(new Color(5, 8, 15, 220)); g.fillRect(0, 0, getWidth(), getHeight());
        g.setFont(UITheme.TITLE_BOLD.deriveFont(30f)); g.setColor(complete ? UITheme.GREEN : UITheme.RED);
        String title = complete ? "MISSION COMPLETE" : "MISI GAGAL";
        g.drawString(title, getWidth() / 2 - g.getFontMetrics().stringWidth(title) / 2, getHeight() / 2 - 25);
        g.setFont(UITheme.BODY); g.setColor(UITheme.MUTED);
        String message = complete ? "Rangkaian aman. Pointer next bekerja sesuai teori." : "Coba lagi. Periksa kondisi list sebelum melakukan operasi.";
        g.drawString(message, getWidth() / 2 - g.getFontMetrics().stringWidth(message) / 2, getHeight() / 2 + 5);
        if (complete) {
            g.setFont(UITheme.TITLE_BOLD.deriveFont(28f)); g.setColor(UITheme.GOLD);
            g.drawString("★ ".repeat(Math.max(1, earnedStars)), getWidth() / 2 - earnedStars * 28, getHeight() / 2 + 52);
        }
    }

    private void showResultButtons(boolean success) {
        removeResultButtons();
        setLayout(null);
        primaryResultButton = new NeonButton(success ? "LANJUT" : "COBA LAGI", success ? UITheme.GREEN : UITheme.RED);
        primaryResultButton.addActionListener(event -> {
            if (success && continueAction != null) continueAction.run();
            if (!success && retryAction != null) retryAction.run();
        });
        primaryResultButton.setBounds(getWidth() / 2 - 130, getHeight() / 2 + 76, 120, 38);
        add(primaryResultButton);
        if (success) {
            secondaryResultButton = new NeonButton("ULANGI", UITheme.CYAN);
            secondaryResultButton.addActionListener(event -> { if (retryAction != null) retryAction.run(); });
            secondaryResultButton.setBounds(getWidth() / 2 + 10, getHeight() / 2 + 76, 120, 38);
            add(secondaryResultButton);
        }
        revalidate();
    }

    private void removeResultButtons() {
        if (primaryResultButton != null) remove(primaryResultButton);
        if (secondaryResultButton != null) remove(secondaryResultButton);
        primaryResultButton = null;
        secondaryResultButton = null;
    }

    private void panel(Graphics2D g, int x, int y, int width, int height) {
        g.setColor(new Color(19, 24, 36, 238)); g.fill(new RoundRectangle2D.Double(x, y, width, height, 18, 18));
        g.setColor(UITheme.BORDER); g.draw(new RoundRectangle2D.Double(x, y, width, height, 18, 18));
    }
}
