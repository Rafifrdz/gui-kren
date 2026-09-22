import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.function.Consumer;

public class LevelSelectScreen extends JPanel {
    private final Consumer<Mission> onSelect;

    public LevelSelectScreen(Consumer<Mission> onSelect) {
        this.onSelect = onSelect;
        setBackground(UITheme.BG);
        setLayout(new BorderLayout());
        add(buildTop(), BorderLayout.NORTH);
        add(buildMap(), BorderLayout.CENTER);
    }

    private JPanel buildTop() {
        JPanel top = new JPanel(); top.setOpaque(false); top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBorder(BorderFactory.createEmptyBorder(46, 64, 20, 64));
        JLabel eyebrow = new JLabel("NODE EXPRESS  /  WORLD MAP"); eyebrow.setFont(UITheme.LABEL); eyebrow.setForeground(UITheme.CYAN);
        JLabel title = new JLabel("RANGKAI ATAU MATI"); title.setFont(UITheme.TITLE_BOLD); title.setForeground(UITheme.TEXT);
        JLabel subtitle = new JLabel("Pilih rute latihanmu. Setiap stasiun mengajarkan satu aturan linked list."); subtitle.setFont(UITheme.BODY); subtitle.setForeground(UITheme.MUTED);
        top.add(eyebrow); top.add(Box.createVerticalStrut(8)); top.add(title); top.add(Box.createVerticalStrut(8)); top.add(subtitle);
        return top;
    }

    private JPanel buildMap() {
        JPanel map = new JPanel(new GridLayout(2, 1, 0, 18)); map.setOpaque(false); map.setBorder(BorderFactory.createEmptyBorder(20, 64, 50, 64));
        Mission[] missions = Mission.mvpMissions().toArray(new Mission[0]);
        map.add(chapter("CHAPTER 01  /  THE FIRST ROUTE", missions, 0));
        map.add(chapter("CHAPTER 02  /  NULL POINTER TERRITORY", missions, 3));
        return map;
    }

    private JPanel chapter(String title, Mission[] missions, int start) {
        JPanel row = new JPanel(new BorderLayout(0, 8)); row.setOpaque(false);
        JLabel label = new JLabel(title); label.setFont(UITheme.LABEL); label.setForeground(UITheme.MUTED); row.add(label, BorderLayout.NORTH);
        JPanel stations = new JPanel(new GridLayout(1, 3, 24, 0)); stations.setOpaque(false);
        for (int i = 0; i < 3; i++) stations.add(station(missions[start + i]));
        row.add(stations, BorderLayout.CENTER); return row;
    }

    private JComponent station(Mission mission) {
        return new LevelStation(mission);
    }

    private final class LevelStation extends JButton {
        private final Mission mission;
        private boolean hovered;
        private double hoverAmount;
        private final Timer hoverTimer;

        private LevelStation(Mission mission) {
            this.mission = mission;
            setOpaque(false);
            setPreferredSize(new Dimension(220, 150));
            setText("");
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setFocusable(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addActionListener(event -> onSelect.accept(this.mission));
            hoverTimer = AnimationUtil.timer(16, event -> {
                double target = hovered ? 1.0 : 0.0;
                hoverAmount += (target - hoverAmount) * 0.2;
                repaint();
                if (Math.abs(target - hoverAmount) < 0.01) ((Timer) event.getSource()).stop();
            });
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseEntered(java.awt.event.MouseEvent event) { hovered = true; hoverTimer.start(); }
                @Override public void mouseExited(java.awt.event.MouseEvent event) { hovered = false; hoverTimer.start(); }
            });
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D graphics = (Graphics2D) g.create();
            UITheme.quality(graphics);
            int lift = (int) (hoverAmount * -4);
            Shape card = new RoundRectangle2D.Double(3, 8 + lift, getWidth() - 7, getHeight() - 14, 18, 18);
            graphics.setColor(new Color(0, 0, 0, 130));
            graphics.fill(new RoundRectangle2D.Double(7, 14, getWidth() - 7, getHeight() - 11, 18, 18));
            graphics.setPaint(new GradientPaint(0, 0, UITheme.PANEL_ALT, 0, getHeight(), UITheme.PANEL));
            graphics.fill(card);
            graphics.setColor(UITheme.withAlpha(UITheme.CYAN, 70 + (int) (hoverAmount * 130)));
            graphics.setStroke(new BasicStroke((float) (1 + hoverAmount)));
            graphics.draw(card);
            graphics.setColor(UITheme.CYAN);
            graphics.fill(new Ellipse2D.Double(20, 38 + lift, 42, 42));
            graphics.setColor(UITheme.BG);
            graphics.setFont(UITheme.TITLE_BOLD.deriveFont(18f));
            graphics.drawString(String.valueOf(mission.getLevelNumber()), 34, 67 + lift);
            graphics.setColor(UITheme.TEXT);
            graphics.setFont(UITheme.LABEL);
            graphics.drawString(mission.getTitle().toUpperCase(), 82, 51 + lift);
            graphics.setColor(UITheme.MUTED);
            graphics.setFont(UITheme.BODY);
            graphics.drawString("SELECT STATION", 82, 73 + lift);
            graphics.setColor(hovered ? UITheme.GREEN : UITheme.CYAN);
            graphics.drawString("DISPATCH  ->", 82, 99 + lift);
            graphics.dispose();
        }
    }
}
