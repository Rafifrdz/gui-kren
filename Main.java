import javax.swing.*;
import java.awt.*;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("NODE EXPRESS: Rangkai atau Mati");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setMinimumSize(new Dimension(900, 680));
            frame.setSize(1120, 780);
            frame.setLocationRelativeTo(null);
            frame.getContentPane().setBackground(UITheme.BG);

            CardLayout cards = new CardLayout();
            JPanel root = new JPanel(cards);
            root.setBackground(UITheme.BG);
            LevelSelectScreen selectScreen = new LevelSelectScreen(mission -> {
                MissionManager manager = new MissionManager();
                SingleLinkedListGUI gameScreen = new SingleLinkedListGUI(manager, mission);
                root.add(gameScreen, "game");
                cards.show(root, "game");
            });
            root.add(selectScreen, "map");
            frame.setContentPane(root);
            frame.setVisible(true);
        });
    }
}
