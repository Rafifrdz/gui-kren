import javax.swing.Timer;
import java.awt.event.ActionListener;

public final class AnimationUtil {

    private AnimationUtil() {
    }

    public static double clamp(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }

    public static double easeOutCubic(double value) {
        double t = clamp(value) - 1.0;
        return t * t * t + 1.0;
    }

    public static double easeOutBack(double value) {
        double t = clamp(value) - 1.0;
        double overshoot = 1.70158;
        return t * t * ((overshoot + 1.0) * t + overshoot) + 1.0;
    }

    public static double easeInOutCubic(double value) {
        double t = clamp(value);
        return t < 0.5 ? 4.0 * t * t * t : 1.0 - Math.pow(-2.0 * t + 2.0, 3.0) / 2.0;
    }

    public static double pulse(double phase) {
        return 0.5 + 0.5 * Math.sin(phase);
    }

    public static Timer timer(int delay, ActionListener listener) {
        Timer timer = new Timer(delay, listener);
        timer.setCoalesce(true);
        return timer;
    }
}
