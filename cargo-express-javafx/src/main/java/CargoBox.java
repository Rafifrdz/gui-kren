import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Box;

public class CargoBox {
    private final String cargoName;
    private final Box node;
    private final PhongMaterial material;
    private final Color baseColor;

    public CargoBox(String cargoName, Color color, double x, double y, double z) {
        this.cargoName = cargoName;
        this.baseColor = color;
        this.material = new PhongMaterial(color);
        this.node = new Box(55, 55, 55);
        this.node.setMaterial(material);
        this.node.setTranslateX(x);
        this.node.setTranslateY(y);
        this.node.setTranslateZ(z);
        this.node.setUserData(this);
    }

    public void setHighlighted(boolean highlighted) {
        material.setDiffuseColor(highlighted ? baseColor.brighter() : baseColor);
        material.setSpecularColor(highlighted ? Color.WHITE : Color.color(0.15, 0.15, 0.15));
    }

    public String getCargoName() { return cargoName; }
    public Node getNode() { return node; }
}
