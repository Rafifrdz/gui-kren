import javax.swing.JPanel;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class GlassPanel extends JPanel {

    private final int radius;
    private boolean hovered;

    public GlassPanel() {
        this(18);
    }

    public GlassPanel(int radius) {
        this.radius = radius;
        setOpaque(false);
        setDoubleBuffered(true);
    }

    public void setHovered(boolean hovered) {
        this.hovered = hovered;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D graphics = (Graphics2D) g.create();
        UITheme.quality(graphics);
        Shape shape = new RoundRectangle2D.Double(5, 5, getWidth() - 10, getHeight() - 10, radius, radius);
        graphics.setColor(new Color(0, 0, 0, 100));
        graphics.fill(new RoundRectangle2D.Double(8, 10, getWidth() - 10, getHeight() - 8, radius, radius));
        graphics.setPaint(new GradientPaint(0, 0, UITheme.PANEL_ALT, 0, getHeight(), UITheme.PANEL));
        graphics.fill(shape);
        graphics.setColor(hovered ? UITheme.withAlpha(UITheme.CYAN, 105) : UITheme.BORDER);
        graphics.setStroke(new BasicStroke(hovered ? 1.4f : 1f));
        graphics.draw(shape);
        graphics.dispose();
        super.paintComponent(g);
    }
}
