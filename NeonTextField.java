import javax.swing.JTextField;
import javax.swing.Timer;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class NeonTextField extends JTextField {

    private double focusAmount;
    private final Timer focusTimer;

    public NeonTextField(int columns) {
        super(columns);
        setFont(UITheme.BODY);
        setForeground(UITheme.TEXT);
        setCaretColor(UITheme.CYAN);
        setOpaque(false);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 13, 8, 13));
        setDoubleBuffered(true);
        focusTimer = AnimationUtil.timer(16, event -> {
            double target = hasFocus() ? 1.0 : 0.0;
            focusAmount += (target - focusAmount) * 0.2;
            repaint();
            if (Math.abs(target - focusAmount) < 0.01) {
                focusAmount = target;
                ((Timer) event.getSource()).stop();
            }
        });
        addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent event) {
                focusTimer.start();
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent event) {
                focusTimer.start();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D graphics = (Graphics2D) g.create();
        UITheme.quality(graphics);
        Shape shape = new RoundRectangle2D.Double(1, 1, getWidth() - 2, getHeight() - 2, 12, 12);
        graphics.setColor(new Color(0, 0, 0, 80));
        graphics.fill(new RoundRectangle2D.Double(3, 5, getWidth() - 4, getHeight() - 2, 12, 12));
        graphics.setPaint(new GradientPaint(0, 0, UITheme.PANEL_ALT, 0, getHeight(), UITheme.PANEL));
        graphics.fill(shape);
        graphics.setColor(UITheme.withAlpha(UITheme.CYAN, (int) (65 + focusAmount * 150)));
        graphics.setStroke(new BasicStroke((float) (1.0 + focusAmount)));
        graphics.draw(shape);
        graphics.dispose();
        super.paintComponent(g);
    }
}
