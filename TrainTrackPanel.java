import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Panel kustom yang menggambar Single Linked List sebagai rangkaian kereta:
 * - Setiap Node = 1 gerbong (kotak biru berisi angka + roda)
 * - Panah antar gerbong = pointer "next" (kopling/sambungan kereta)
 * - Label "HEAD" = lokomotif/penunjuk ke gerbong paling depan
 * - Kotak abu-abu "NULL" = akhir rel (tanda kereta berhenti)
 *
 * Tujuan: supaya pemula bisa LANGSUNG lihat bagaimana setiap node
 * terhubung ke node berikutnya lewat referensi "next", persis seperti
 * gerbong kereta yang disambung satu-satu.
 */
public class TrainTrackPanel extends JPanel {

    private List<Integer> data = new ArrayList<>();
    private int highlightIndex = -1;     // index node yang sedang disorot (misal hasil pencarian)
    private String highlightLabel = null; // label kecil di atas gerbong yang disorot
    private double animationProgress = 1.0;
    private double pulsePhase = 0.0;
    private double parallaxX = 0.0;
    private double parallaxY = 0.0;
    private double railOffset = 0.0;
    private double energyPhase = 0.0;
    private int animationIndex = -1;
    private int animationDirection = 0;
    private final Timer animationTimer;

    private static final int CAR_WIDTH = 100;
    private static final int CAR_HEIGHT = 80;
    private static final int GAP = 50;
    private static final int START_X = 70;

    private static final Color RAIL_COLOR = UITheme.CYAN;
    private static final Color CAR_TOP = new Color(0x1F6D79);
    private static final Color CAR_BOTTOM = new Color(0x101C2B);
    private static final Color CAR_TOP_HI = new Color(0xB68F1E);
    private static final Color CAR_BOTTOM_HI = new Color(0x503816);
    private static final Color CAR_BORDER = new Color(0x2DE1FC);
    private static final Color HEAD_COLOR = UITheme.CYAN;
    private static final Color NEXT_ARROW_COLOR = new Color(0x52738A);

    public TrainTrackPanel() {
        setOpaque(false);
        setDoubleBuffered(true);
        animationTimer = new Timer(16, e -> advanceAnimation());
        animationTimer.start();
        addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override
            public void mouseMoved(java.awt.event.MouseEvent event) {
                double centerX = getWidth() / 2.0;
                double centerY = getHeight() / 2.0;
                parallaxX = (event.getX() - centerX) / Math.max(1.0, centerX) * 8.0;
                parallaxY = (event.getY() - centerY) / Math.max(1.0, centerY) * 4.0;
                repaint();
            }
        });
    }

    public void setData(List<Integer> data) {
        setData(data, -1, 0);
    }

    public void setData(List<Integer> data, int animatedIndex, int direction) {
        this.data = new ArrayList<>(data);
        animationProgress = 0.0;
        animationIndex = animatedIndex;
        animationDirection = direction;
        clampHighlight();
        revalidate();
        repaint();
        animationTimer.start();
    }

    public void setHighlight(int index, String label) {
        this.highlightIndex = index;
        this.highlightLabel = label;
        pulsePhase = 0.0;
        animationTimer.start();
        repaint();
    }

    public void clearHighlight() {
        this.highlightIndex = -1;
        this.highlightLabel = null;
        stopAnimationIfIdle();
        repaint();
    }

    private void advanceAnimation() {
        if (animationProgress < 1.0) {
            animationProgress = Math.min(1.0, animationProgress + 0.08);
        }
        if (highlightIndex >= 0) {
            pulsePhase += 0.14;
        }
        railOffset = (railOffset + 1.5) % 22.0;
        energyPhase = (energyPhase + 0.045) % 1.0;
        repaint();
    }

    private void stopAnimationIfIdle() {
        if (animationProgress >= 1.0 && highlightIndex < 0) {
            animationIndex = -1;
            animationDirection = 0;
        }
    }

    private void clampHighlight() {
        if (highlightIndex >= data.size()) {
            highlightIndex = -1;
            highlightLabel = null;
        }
    }

    @Override
    public Dimension getPreferredSize() {
        int carsWidth = Math.max(1, data.size()) * (CAR_WIDTH + GAP);
        int width = START_X + carsWidth + 140; // ruang untuk kotak NULL
        return new Dimension(Math.max(width, 700), 230);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int panelHeight = getHeight();
        g2.setPaint(new GradientPaint(0, 0, UITheme.PANEL_ALT, 0, panelHeight, UITheme.BG));
        g2.fillRect(0, 0, getWidth(), panelHeight);
        drawBackgroundDots(g2);
        int trackY = panelHeight / 2 + 30;
        int carY = trackY - CAR_HEIGHT - 4;

        drawRailTrack(g2, trackY);

        if (data.isEmpty()) {
                g2.setColor(UITheme.MUTED);
                g2.setFont(UITheme.BODY);
                g2.drawString("TRACK EMPTY  //  ADD A NODE TO DISPATCH THE FIRST CARRIAGE",
                    START_X, panelHeight / 2 - 20);
            drawHeadTag(g2, START_X, carY, true);
            drawNullBlock(g2, START_X, carY, true);
            return;
        }

        List<Integer> carPositions = new ArrayList<>();
        for (int i = 0; i < data.size(); i++) {
            int x = START_X + i * (CAR_WIDTH + GAP);
            if (i == animationIndex && animationDirection != 0) {
                int distance = animationDirection < 0 ? CAR_WIDTH + GAP + 30 : 180;
                x += (int) (animationDirection * distance * (1.0 - animationProgress));
            }
            carPositions.add(x);
        }

        drawHeadTag(g2, carPositions.get(0), carY, false);

        for (int i = 0; i < data.size(); i++) {
            boolean hi = (i == highlightIndex);
                float alpha = animationIndex < 0 || i == animationIndex
                    ? (float) Math.max(0.15, animationProgress) : 1.0f;
                double scale = i == animationIndex
                    ? AnimationUtil.easeOutBack(animationProgress) : 1.0;
                    int drawY = carY + (hi ? (int) (Math.sin(pulsePhase) * 2.0) : 0);
                    drawTrainCar(g2, carPositions.get(i), drawY, data.get(i), i, hi, alpha, scale);

            if (i < data.size() - 1) {
                drawCoupler(g2, carPositions.get(i) + CAR_WIDTH,
                        carY + CAR_HEIGHT / 2, carPositions.get(i + 1));
            }
        }

        drawNullBlock(g2, carPositions.get(carPositions.size() - 1) + CAR_WIDTH + GAP,
                carY, false);
    }

    private void drawBackgroundDots(Graphics2D g2) {
        Graphics2D background = (Graphics2D) g2.create();
        background.translate(parallaxX, parallaxY);
        background.setColor(UITheme.withAlpha(UITheme.CYAN, 15));
        for (int x = -20; x < getWidth() + 20; x += 32) {
            background.drawLine(x, 0, x + 90, getHeight());
        }
        background.setColor(UITheme.withAlpha(UITheme.CYAN, 23));
        for (int x = 18; x < getWidth() + 20; x += 28) {
            for (int y = 16; y < getHeight() + 20; y += 28) {
                background.fillOval(x, y, 2, 2);
            }
        }
        background.dispose();
    }

    private void drawRailTrack(Graphics2D g2, int trackY) {
        g2.setColor(UITheme.withAlpha(RAIL_COLOR, 35));
        g2.setStroke(new BasicStroke(10, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(0, trackY + 4, getWidth(), trackY + 4);
        g2.setPaint(new GradientPaint(0, trackY, UITheme.withAlpha(RAIL_COLOR, 220),
                getWidth(), trackY, UITheme.withAlpha(UITheme.PURPLE, 150)));
        g2.setStroke(new BasicStroke(2.5f));
        g2.drawLine(0, trackY, getWidth(), trackY);
        g2.setColor(UITheme.withAlpha(UITheme.CYAN, 180));
        for (int x = (int) -railOffset; x < getWidth(); x += 22) {
            g2.drawLine(x, trackY - 1, x, trackY + 9);
        }
    }

    private void drawHeadTag(Graphics2D g2, int x, int carY, boolean empty) {
        g2.setColor(HEAD_COLOR);
        g2.setFont(UITheme.LABEL);
        g2.drawString("HEAD", x + CAR_WIDTH / 2 - 22, carY - 28);

        g2.setStroke(new BasicStroke(3));
        int arrowX = x + CAR_WIDTH / 2;
        int yTop = carY - 22;
        int yBottom = empty ? carY - 22 : carY - 4;
        if (!empty) {
            g2.drawLine(arrowX, yTop, arrowX, yBottom);
            int[] xs = {arrowX - 6, arrowX + 6, arrowX};
            int[] ys = {yBottom - 10, yBottom - 10, yBottom};
            g2.fillPolygon(xs, ys, 3);
        } else {
            g2.setColor(new Color(150, 150, 150));
            g2.drawString("(kosong)", x + CAR_WIDTH / 2 - 5, carY - 45);
        }
    }

    private void drawTrainCar(Graphics2D g2, int x, int y, int value, int index,
                              boolean highlighted, float alpha, double scale) {
        Graphics2D carGraphics = (Graphics2D) g2.create();
        carGraphics.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        double centerX = x + CAR_WIDTH / 2.0;
        double centerY = y + CAR_HEIGHT / 2.0;
        carGraphics.translate(centerX, centerY);
        carGraphics.scale(scale, scale);
        carGraphics.translate(-centerX, -centerY);
        if (highlighted) {
            float glow = (float) (0.22 + 0.20 * AnimationUtil.pulse(pulsePhase));
            carGraphics.setColor(UITheme.withAlpha(UITheme.GOLD, Math.round(glow * 255)));
            carGraphics.fill(new RoundRectangle2D.Double(x - 7, y - 7, CAR_WIDTH + 14, CAR_HEIGHT + 14, 25, 25));
        }

        carGraphics.setColor(new Color(0, 0, 0, 125));
        carGraphics.fillRoundRect(x + 5, y + 7, CAR_WIDTH, CAR_HEIGHT, 20, 20);

        // badan gerbong dengan gradient
        Color top = highlighted ? CAR_TOP_HI : CAR_TOP;
        Color bottom = highlighted ? CAR_BOTTOM_HI : CAR_BOTTOM;
        GradientPaint gp = new GradientPaint(x, y, top, x, y + CAR_HEIGHT, bottom);
        carGraphics.setPaint(gp);
        carGraphics.fillRoundRect(x, y, CAR_WIDTH, CAR_HEIGHT, 20, 20);

        carGraphics.setColor(highlighted ? UITheme.GOLD : CAR_BORDER);
        carGraphics.setStroke(new BasicStroke(highlighted ? 3.5f : 2.5f));
        carGraphics.drawRoundRect(x, y, CAR_WIDTH, CAR_HEIGHT, 20, 20);

        // "jendela" kecil di atas gerbong
        carGraphics.setPaint(new GradientPaint(x, y, new Color(255, 255, 255, 145),
            x, y + 26, new Color(255, 255, 255, 8)));
        carGraphics.fillRoundRect(x + 10, y + 8, CAR_WIDTH - 20, 22, 9, 9);

        // nilai data
        carGraphics.setColor(UITheme.TEXT);
        carGraphics.setFont(UITheme.TITLE_BOLD.deriveFont(24f));
        FontMetrics fm = carGraphics.getFontMetrics();
        String text = String.valueOf(value);
        int textWidth = fm.stringWidth(text);
        carGraphics.drawString(text, x + CAR_WIDTH / 2 - textWidth / 2, y + CAR_HEIGHT / 2 + 24);

        // label kecil "data" di bawah nilai
        carGraphics.setFont(UITheme.LABEL);
        carGraphics.setColor(UITheme.MONO_TEXT);
        String dataLabel = "data";
        int dlw = carGraphics.getFontMetrics().stringWidth(dataLabel);
        carGraphics.drawString(dataLabel, x + CAR_WIDTH / 2 - dlw / 2, y + 40);

        // label index gerbong ke berapa
        carGraphics.setColor(UITheme.MUTED);
        carGraphics.setFont(UITheme.LABEL);
        String idx = "node[" + index + "]";
        int idxW = carGraphics.getFontMetrics().stringWidth(idx);
        carGraphics.drawString(idx, x + CAR_WIDTH / 2 - idxW / 2, y + CAR_HEIGHT + 18);

        // label keterangan hasil operasi (mis. "ditemukan!")
        if (highlighted && highlightLabel != null) {
            carGraphics.setColor(UITheme.GOLD);
            carGraphics.setFont(UITheme.LABEL);
            int lw = carGraphics.getFontMetrics().stringWidth(highlightLabel);
            carGraphics.drawString(highlightLabel, x + CAR_WIDTH / 2 - lw / 2, y - 6);
        }

        // roda kereta
        carGraphics.setColor(new Color(5, 10, 18));
        carGraphics.fillOval(x + 16, y + CAR_HEIGHT - 8, 16, 16);
        carGraphics.fillOval(x + CAR_WIDTH - 32, y + CAR_HEIGHT - 8, 16, 16);
        carGraphics.setColor(UITheme.CYAN);
        carGraphics.fillOval(x + 20, y + CAR_HEIGHT - 4, 8, 8);
        carGraphics.fillOval(x + CAR_WIDTH - 28, y + CAR_HEIGHT - 4, 8, 8);
        carGraphics.dispose();
    }

    /** Menggambar panah "next" sekaligus kopling penghubung antar gerbong. */
    private void drawCoupler(Graphics2D g2, int startX, int centerY, int endX) {
        g2.setColor(UITheme.withAlpha(UITheme.CYAN, 35));
        g2.setStroke(new BasicStroke(10, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(startX, centerY, endX - 10, centerY);
        g2.setColor(NEXT_ARROW_COLOR);
        g2.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(startX, centerY, endX - 10, centerY);

        int[] xs = {endX - 14, endX - 14, endX};
        int[] ys = {centerY - 7, centerY + 7, centerY};
        g2.fillPolygon(xs, ys, 3);

        int pulseX = (int) (startX + (endX - startX) * energyPhase);
        g2.setColor(UITheme.CYAN);
        g2.fillOval(pulseX - 4, centerY - 4, 8, 8);
        g2.setFont(UITheme.LABEL);
        g2.setColor(UITheme.MUTED);
        int midX = (startX + endX) / 2;
        g2.drawString("next", midX - 12, centerY - 10);
    }

    private void drawNullBlock(Graphics2D g2, int x, int y, boolean atStart) {
        int startX = atStart ? x : x + 6;
        if (!atStart) {
            drawCoupler(g2, x - GAP + 6, y + CAR_HEIGHT / 2, startX);
        }
        int blockY = y + CAR_HEIGHT / 2 - 18;
        g2.setColor(UITheme.PANEL_ALT);
        g2.fillRoundRect(startX, blockY, 74, 36, 12, 12);
        g2.setColor(UITheme.MUTED);
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(startX, blockY, 74, 36, 12, 12);
        g2.setColor(UITheme.withAlpha(UITheme.MUTED, 35));
        for (int hatch = startX - 25; hatch < startX + 80; hatch += 10) {
            g2.drawLine(hatch, blockY + 36, hatch + 25, blockY);
        }
        g2.setFont(UITheme.LABEL);
        g2.setColor(UITheme.TEXT);
        g2.drawString("NULL", startX + 14, blockY + 23);
    }
}
