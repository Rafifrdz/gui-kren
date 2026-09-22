import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.awt.AWTException;
import java.awt.Robot;
import java.awt.event.KeyEvent;
import java.util.HashSet;
import java.util.Set;

public class InputHandler {
    private final Set<String> pressedKeys = new HashSet<>();
    private Robot robot;
    private boolean recentering;
    private double mouseDeltaX;
    private double mouseDeltaY;

    public void attach(Scene scene, Stage stage) {
        scene.setCursor(Cursor.NONE);
        scene.setOnMouseMoved(event -> {
            if (recentering) {
                recentering = false;
                return;
            }
            double centerX = scene.getWidth() / 2.0;
            double centerY = scene.getHeight() / 2.0;
            double deltaX = event.getSceneX() - centerX;
            double deltaY = event.getSceneY() - centerY;
            if (Math.abs(deltaX) > 0.1 || Math.abs(deltaY) > 0.1) {
                mouseDeltaX += deltaX;
                mouseDeltaY += deltaY;
                recenterCursor(scene, stage);
            }
        });
        scene.setOnMouseClicked(event -> scene.getRoot().requestFocus());
        scene.setOnKeyPressed(event -> {
            pressedKeys.add(event.getCode().getName().toUpperCase());
            if (event.getCode().getCode() == KeyEvent.VK_ESCAPE) stage.close();
        });
        scene.setOnKeyReleased(event -> pressedKeys.remove(event.getCode().getName().toUpperCase()));
        scene.getRoot().setFocusTraversable(true);
        scene.getRoot().requestFocus();
        createRobot();
    }

    private void createRobot() {
        try {
            robot = new Robot();
        } catch (AWTException ignored) {
            robot = null;
        }
    }

    private void recenterCursor(Scene scene, Stage stage) {
        if (robot == null || !stage.isShowing()) return;
        double screenX = stage.getX() + scene.getX() + scene.getWidth() / 2.0;
        double screenY = stage.getY() + scene.getY() + scene.getHeight() / 2.0;
        recentering = true;
        robot.mouseMove((int) screenX, (int) screenY);
    }

    public boolean isPressed(String key) { return pressedKeys.contains(key); }
    public boolean isRunningForward() { return isPressed("W"); }
    public boolean isRunningBackward() { return isPressed("S"); }
    public boolean isStrafingLeft() { return isPressed("A"); }
    public boolean isStrafingRight() { return isPressed("D"); }
    public boolean isSprinting() { return isPressed("SHIFT"); }

    public double consumeMouseDeltaX() {
        double delta = mouseDeltaX;
        mouseDeltaX = 0.0;
        return delta;
    }

    public double consumeMouseDeltaY() {
        double delta = mouseDeltaY;
        mouseDeltaY = 0.0;
        return delta;
    }
}
