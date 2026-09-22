import javax.swing.Timer;
import java.awt.*;

public class NullPointerGhost implements Enemy {
    private final HUDPanel hud;
    private boolean visible;
    private double progress;
    private String message = "ALERT";
    private final Timer timer;

    public NullPointerGhost(HUDPanel hud) {
        this.hud = hud;
        timer = AnimationUtil.timer(16, event -> {
            progress += 0.035;
            update();
            if (progress >= 1.0) {
                visible = false;
                ((Timer) event.getSource()).stop();
                hud.repaint();
            }
        });
    }

    @Override
    public void appear(String message) {
        this.message = message;
        progress = 0.0;
        visible = true;
        timer.start();
        hud.showFeedback(message, UITheme.RED);
        hud.repaint();
    }

    @Override
    public void update() { hud.repaint(); }
    @Override
    public boolean isVisible() { return visible; }

    public void paint(Graphics2D graphics, int width, int height) {
        if (!visible) return;
        double alpha = progress < 0.2 ? progress / 0.2 : progress > 0.78 ? (1.0 - progress) / 0.22 : 1.0;
        double wobble = Math.sin(progress * 25.0) * 5.0;
        int x = (int) (width - 145 + (1.0 - Math.min(progress * 2.0, 1.0)) * 170 + wobble);
        int y = height / 2 - 70 + (int) (Math.sin(progress * 12.0) * 8.0);
        Composite old = graphics.getComposite();
        graphics.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) alpha));
        graphics.setColor(UITheme.withAlpha(UITheme.RED, 35));
        graphics.fillOval(x - 10, y - 10, 105, 125);
        graphics.setColor(new Color(35, 30, 55));
        graphics.fillOval(x, y, 85, 105);
        graphics.setColor(UITheme.RED);
        graphics.setStroke(new BasicStroke(2f));
        graphics.drawOval(x, y, 85, 105);
        graphics.setColor(UITheme.GOLD);
        graphics.fillOval(x + 20, y + 34, 12, 16);
        graphics.fillOval(x + 54, y + 34, 12, 16);
        graphics.setColor(UITheme.RED);
        graphics.drawString("NULL", x + 28, y + 83);
        graphics.setFont(UITheme.LABEL);
        graphics.setColor(UITheme.TEXT);
        graphics.drawString("NULL POINTER GHOST", Math.max(10, x - 35), y - 12);
        graphics.setComposite(old);
    }
}
