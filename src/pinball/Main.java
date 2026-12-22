package pinball;

import javax.swing.*;
import java.awt.*;
import static pinball.Settings.*;

public final class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Rectangle desktop = GraphicsEnvironment.getLocalGraphicsEnvironment()
                    .getMaximumWindowBounds();
            double fit = Math.min((desktop.width-30.0)/WIDTH, (desktop.height-52.0)/HEIGHT);
            GamePanel panel = new GamePanel(fit);
            JFrame window = new JFrame("Lucky Orbit  •  Pixel Pinball");
            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            window.setContentPane(panel);
            window.pack();
            window.setLocationRelativeTo(null);
            window.setVisible(true);
            panel.start();
        });
    }
}
