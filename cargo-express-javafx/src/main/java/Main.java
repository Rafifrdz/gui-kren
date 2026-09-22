import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.geometry.Point3D;
import javafx.scene.Group;
import javafx.scene.AmbientLight;
import javafx.scene.PointLight;
import javafx.scene.PerspectiveCamera;
import javafx.scene.Scene;
import javafx.scene.SceneAntialiasing;
import javafx.scene.SubScene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Box;
import javafx.scene.Node;
import javafx.scene.input.MouseButton;
import javafx.geometry.Pos;
import javafx.geometry.Insets;
import javafx.stage.Stage;

public class Main extends Application {
    private static final int WIDTH = 1280;
    private static final int HEIGHT = 720;
    private final InputHandler input = new InputHandler();
    private final FirstPersonCamera firstPersonCamera = new FirstPersonCamera();
    private CargoBox highlightedCargo;

    @Override
    public void start(Stage stage) {
        Box floor = box(900, 10, 900, Color.rgb(20, 29, 42), 0, 70, 0);
        Box backWall = box(900, 260, 10, Color.rgb(18, 25, 36), 0, -55, 430);
        Box leftWall = box(10, 260, 900, Color.rgb(18, 25, 36), -445, -55, 0);
        Box rightWall = box(10, 260, 900, Color.rgb(18, 25, 36), 445, -55, 0);
        Group rails = buildAssemblyRails();
        Group leftRack = buildCargoRack(-300, 180);
        Group rightRack = buildCargoRack(300, 300);
        Group monitor = buildOrderMonitor();
        AmbientLight ambient = new AmbientLight(Color.rgb(90, 105, 130));
        PointLight cyanLight = pointLight(Color.rgb(45, 225, 252), 0, -170, 80);
        PointLight warmLight = pointLight(Color.rgb(255, 170, 80), -280, -90, 260);

        Group world = new Group(floor, backWall, leftWall, rightWall, rails,
            leftRack, rightRack, monitor, ambient, cyanLight, warmLight);
        PerspectiveCamera camera = firstPersonCamera.getCamera();

        SubScene subScene = new SubScene(world, WIDTH, HEIGHT, true, SceneAntialiasing.BALANCED);
        subScene.setFill(Color.rgb(11, 14, 20));
        subScene.setCamera(camera);
        subScene.widthProperty().bind(stage.widthProperty());
        subScene.heightProperty().bind(stage.heightProperty());

        Label status = new Label("CARGO EXPRESS  //  NODE OPERATOR\nWASD MOVE   SHIFT SPRINT   MOUSE LOOK   ESC EXIT");
        status.setTextFill(Color.rgb(190, 205, 220));
        status.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 13px; -fx-letter-spacing: 1px;");
        status.setPadding(new Insets(20));
        Label crosshair = new Label("+");
        crosshair.setTextFill(Color.rgb(45, 225, 252, 0.8));
        crosshair.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 24px; -fx-font-weight: bold;");
        Label interactionStatus = new Label("NO TARGET  //  MOVE THE CROSSHAIR OVER CARGO");
        interactionStatus.setTextFill(Color.rgb(138, 148, 166));
        interactionStatus.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 13px;");
        interactionStatus.setPadding(new Insets(18));
        StackPane.setAlignment(status, Pos.TOP_LEFT);
        StackPane.setAlignment(crosshair, Pos.CENTER);
        StackPane.setAlignment(interactionStatus, Pos.BOTTOM_LEFT);
        StackPane root = new StackPane(subScene, status, crosshair, interactionStatus);
        root.setMouseTransparent(false);
        status.setMouseTransparent(true);
        crosshair.setMouseTransparent(true);
        interactionStatus.setMouseTransparent(true);

        subScene.setOnMouseMoved(event -> {
            CargoBox cargo = cargoFrom(event.getPickResult().getIntersectedNode());
            if (cargo != highlightedCargo) {
                if (highlightedCargo != null) highlightedCargo.setHighlighted(false);
                highlightedCargo = cargo;
                if (highlightedCargo != null) {
                    highlightedCargo.setHighlighted(true);
                    interactionStatus.setText("TARGET  //  " + highlightedCargo.getCargoName() + "  //  CLICK TO SELECT");
                    interactionStatus.setTextFill(Color.rgb(45, 225, 252));
                } else {
                    interactionStatus.setText("NO TARGET  //  MOVE THE CROSSHAIR OVER CARGO");
                    interactionStatus.setTextFill(Color.rgb(138, 148, 166));
                }
            }
        });
        subScene.setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                CargoBox cargo = cargoFrom(event.getPickResult().getIntersectedNode());
                if (cargo != null) {
                    interactionStatus.setText("SELECTED  //  " + cargo.getCargoName() + "  //  READY FOR ASSEMBLY");
                    interactionStatus.setTextFill(Color.rgb(0, 229, 160));
                }
            }
        });
        Scene scene = new Scene(root, WIDTH, HEIGHT, Color.rgb(11, 14, 20));
        stage.setTitle("CARGO EXPRESS: Node Operator - Milestone 2");
        stage.setScene(scene);
        stage.setMinWidth(800);
        stage.setMinHeight(500);
        stage.show();
        input.attach(scene, stage);

        new AnimationTimer() {
            private long lastFrame;

            @Override
            public void handle(long now) {
                if (lastFrame == 0) lastFrame = now;
                double deltaSeconds = (now - lastFrame) / 1_000_000_000.0;
                lastFrame = now;
                double forward = (input.isRunningForward() ? 1.0 : 0.0)
                        - (input.isRunningBackward() ? 1.0 : 0.0);
                double strafe = (input.isStrafingRight() ? 1.0 : 0.0)
                        - (input.isStrafingLeft() ? 1.0 : 0.0);
                double speed = input.isSprinting() ? 260.0 : 140.0;
                if (forward != 0.0 || strafe != 0.0) {
                    firstPersonCamera.move(forward, strafe, speed, Math.min(deltaSeconds, 0.05));
                }
                double mouseDeltaX = input.consumeMouseDeltaX();
                double mouseDeltaY = input.consumeMouseDeltaY();
                if (mouseDeltaX != 0.0 || mouseDeltaY != 0.0) {
                    firstPersonCamera.look(mouseDeltaX, mouseDeltaY, 0.12);
                }
            }
        }.start();
    }

    private Group buildAssemblyRails() {
        Group group = new Group();
        PhongMaterial railMaterial = new PhongMaterial(Color.rgb(45, 225, 252));
        for (double x : new double[]{-42, 42}) {
            Box rail = new Box(8, 5, 720);
            rail.setMaterial(railMaterial);
            rail.setTranslateX(x);
            rail.setTranslateY(62);
            rail.setTranslateZ(80);
            group.getChildren().add(rail);
        }
        for (int z = -270; z <= 430; z += 42) {
            Box sleeper = box(130, 4, 12, Color.rgb(94, 70, 65), 0, 67, z);
            group.getChildren().add(sleeper);
        }
        return group;
    }

    private Group buildCargoRack(double x, double z) {
        Group rack = new Group();
        Color frameColor = Color.rgb(52, 65, 84);
        rack.getChildren().add(box(12, 230, 180, frameColor, x, -45, z));
        rack.getChildren().add(box(160, 12, 180, frameColor, x, -150, z));
        rack.getChildren().add(box(160, 12, 180, frameColor, x, -35, z));
        rack.getChildren().add(box(160, 12, 180, frameColor, x, 80, z));
        rack.getChildren().add(cargoBox("PERTAMAX", 0, -100, z - 35, Color.rgb(255, 77, 109)).getNode());
        rack.getChildren().add(cargoBox("PERTALITE", 0, 15, z + 25, Color.rgb(0, 229, 160)).getNode());
        rack.getChildren().add(cargoBox("SOLAR", 0, -100, z + 35, Color.rgb(255, 210, 63)).getNode());
        return rack;
    }

    private Group buildOrderMonitor() {
        Group monitor = new Group();
        monitor.getChildren().add(box(230, 150, 12, Color.rgb(42, 50, 67), 0, -65, 410));
        monitor.getChildren().add(box(190, 108, 4, Color.rgb(11, 40, 50), 0, -65, 401));
        monitor.getChildren().add(box(245, 12, 32, Color.rgb(50, 59, 76), 0, 25, 410));
        return monitor;
    }

    private CargoBox cargoBox(String name, double x, double y, double z, Color color) {
        return new CargoBox(name, color, x, y, z);
    }

    private CargoBox cargoFrom(Node node) {
        if (node == null) return null;
        Object userData = node.getUserData();
        return userData instanceof CargoBox ? (CargoBox) userData : null;
    }

    private PointLight pointLight(Color color, double x, double y, double z) {
        PointLight light = new PointLight(color);
        light.setTranslateX(x);
        light.setTranslateY(y);
        light.setTranslateZ(z);
        return light;
    }

    private Box box(double width, double height, double depth, Color color,
                    double x, double y, double z) {
        Box box = new Box(width, height, depth);
        box.setMaterial(new PhongMaterial(color));
        box.setTranslateX(x);
        box.setTranslateY(y);
        box.setTranslateZ(z);
        return box;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
