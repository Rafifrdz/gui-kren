import javax.swing.JButton;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

public class NeonButton extends JButton {

    private final Color accent;
    private double hoverAmount;
    private double pressAmount;
    private double rippleProgress = 1.0;
    private Point ripplePoint = new Point();
    private final Timer motionTimer;

    public NeonButton(String text, Color accent) {
        super(text);
        this.accent = accent;
        setFont(UITheme.BODY_BOLD);
        setForeground(UITheme.TEXT);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 15, 12, 15));
        motionTimer = AnimationUtil.timer(16, event -> {
            double target = getModel().isRollover() ? 1.0 : 0.0;
            hoverAmount += (target - hoverAmount) * 0.22;
            pressAmount += ((getModel().isPressed() ? 1.0 : 0.0) - pressAmount) * 0.28;
            if (rippleProgress < 1.0) rippleProgress = Math.min(1.0, rippleProgress + 0.07);
            repaint();
            if (Math.abs(target - hoverAmount) < 0.01 && rippleProgress >= 1.0 && pressAmount < 0.01) {
                hoverAmount = target;
                ((Timer) event.getSource()).stop();
            }
        });
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent event) {
                motionTimer.start();
            }

            @Override
            public void mouseExited(MouseEvent event) {
                motionTimer.start();
            }

            @Override
            public void mousePressed(MouseEvent event) {
                ripplePoint = event.getPoint();
                rippleProgress = 0.0;
                motionTimer.start();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D graphics = (Graphics2D) g.create();
        UITheme.quality(graphics);
        double scale = 1.0 - pressAmount * 0.02;
        int width = (int) (getWidth() * scale);
        int height = (int) (getHeight() * scale);
        int offsetX = (getWidth() - width) / 2;
        int offsetY = (getHeight() - height) / 2;
        Shape shape = new RoundRectangle2D.Double(offsetX + 1, offsetY + 1, width - 2, height - 2, 14, 14);
        int glowAlpha = (int) (28 + hoverAmount * 70);
        graphics.setColor(UITheme.withAlpha(accent, glowAlpha));
        graphics.fill(new RoundRectangle2D.Double(offsetX - 5, offsetY + 3, width + 10, height + 9, 17, 17));
        Color top = blend(UITheme.PANEL_ALT, accent, 0.22 + hoverAmount * 0.12);
        Color bottom = blend(UITheme.PANEL, accent, 0.08 + hoverAmount * 0.12);
        graphics.setPaint(new GradientPaint(0, offsetY, top, 0, offsetY + height, bottom));
        graphics.fill(shape);
        graphics.setColor(UITheme.withAlpha(accent, 110 + (int) (hoverAmount * 90)));
        graphics.setStroke(new BasicStroke(hoverAmount > 0.5 ? 1.5f : 1f));
        graphics.draw(shape);
        if (rippleProgress < 1.0) {
            float alpha = (float) (0.24 * (1.0 - rippleProgress));
            graphics.setColor(UITheme.withAlpha(Color.WHITE, (int) (alpha * 255)));
            double size = Math.max(getWidth(), getHeight()) * (0.4 + rippleProgress * 1.5);
            graphics.fill(new Ellipse2D.Double(ripplePoint.x - size / 2, ripplePoint.y - size / 2, size, size));
        }
        graphics.dispose();
        super.paintComponent(g);
    }

    private Color blend(Color first, Color second, double amount) {
        double t = Math.max(0.0, Math.min(1.0, amount));
        return new Color((int) (first.getRed() + (second.getRed() - first.getRed()) * t),
                (int) (first.getGreen() + (second.getGreen() - first.getGreen()) * t),
                (int) (first.getBlue() + (second.getBlue() - first.getBlue()) * t));
    }
}
