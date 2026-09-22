import javafx.scene.PerspectiveCamera;
import javafx.scene.transform.Rotate;

public class FirstPersonCamera {
    private static final double MIN_PITCH = -89.0;
    private static final double MAX_PITCH = 89.0;

    private final PerspectiveCamera camera;
    private double yaw;
    private double pitch;

    public FirstPersonCamera() {
        camera = new PerspectiveCamera(true);
        camera.setNearClip(0.1);
        camera.setFarClip(1000.0);
        camera.setFieldOfView(65.0);
        camera.setTranslateY(-85.0);
        camera.setTranslateZ(-360.0);
        applyRotation();
    }

    public void look(double deltaX, double deltaY, double sensitivity) {
        yaw += deltaX * sensitivity;
        pitch = Math.max(MIN_PITCH, Math.min(MAX_PITCH, pitch - deltaY * sensitivity));
        applyRotation();
    }

    public void move(double forward, double strafe, double speed, double deltaSeconds) {
        double yawRadians = Math.toRadians(yaw);
        double x = Math.sin(yawRadians) * forward + Math.cos(yawRadians) * strafe;
        double z = Math.cos(yawRadians) * forward - Math.sin(yawRadians) * strafe;
        double distance = speed * deltaSeconds;
        camera.setTranslateX(clamp(camera.getTranslateX() + x * distance, -420.0, 420.0));
        camera.setTranslateZ(clamp(camera.getTranslateZ() + z * distance, -420.0, 420.0));
    }

    private void applyRotation() {
        camera.setRotationAxis(Rotate.Y_AXIS);
        camera.setRotate(yaw);
        camera.getTransforms().setAll(new Rotate(pitch, Rotate.X_AXIS));
    }

    private double clamp(double value, double minimum, double maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }

    public PerspectiveCamera getCamera() { return camera; }
}
