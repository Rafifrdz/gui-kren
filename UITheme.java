import java.awt.*;
import java.io.InputStream;

public final class UITheme {

    public static final Color BG = new Color(0x0B0E14);
    public static final Color PANEL = new Color(0x131824);
    public static final Color PANEL_ALT = new Color(0x1A2130);
    public static final Color BORDER = new Color(0x2A3242);
    public static final Color CYAN = new Color(0x2DE1FC);
    public static final Color GREEN = new Color(0x00E5A0);
    public static final Color RED = new Color(0xFF4D6D);
    public static final Color PURPLE = new Color(0x7B61FF);
    public static final Color GOLD = new Color(0xFFD23F);
    public static final Color TEXT = new Color(0xF5F7FA);
    public static final Color MUTED = new Color(0x8A94A6);
    public static final Color MONO_TEXT = new Color(0xB8C4D8);

    public static final Font TITLE = loadFont("/fonts/Orbitron-Regular.ttf", "SansSerif", Font.BOLD, 30);
    public static final Font TITLE_BOLD = loadFont("/fonts/Orbitron-Bold.ttf", "SansSerif", Font.BOLD, 30);
    public static final Font BODY = loadFont("/fonts/JetBrainsMono-Regular.ttf", "Monospaced", Font.PLAIN, 12);
    public static final Font BODY_BOLD = loadFont("/fonts/JetBrainsMono-Bold.ttf", "Monospaced", Font.BOLD, 12);
    public static final Font LABEL = loadFont("/fonts/JetBrainsMono-Bold.ttf", "Monospaced", Font.BOLD, 10);

    private UITheme() {
    }

    public static Font loadFont(String resource, String fallback, int style, int size) {
        try (InputStream stream = UITheme.class.getResourceAsStream(resource)) {
            if (stream != null) {
                return Font.createFont(Font.TRUETYPE_FONT, stream).deriveFont(style, (float) size);
            }
        } catch (Exception ignored) {
        }
        return new Font(fallback, style, size);
    }

    public static void quality(Graphics2D graphics) {
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        graphics.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    public static Color withAlpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.max(0, Math.min(255, alpha)));
    }
}
