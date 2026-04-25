import javax.swing.*;
import java.awt.*;

public class GameFrame extends JFrame {
    public static final int WIDTH = 600;
    public static final int HEIGHT = 800;
    
    private GamePanel gamePanel;
    
    public GameFrame() {
        setTitle("飞机大战");
        setSize(WIDTH, HEIGHT);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        
        gamePanel = new GamePanel();
        add(gamePanel);
        
        setVisible(true);
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new GameFrame();
        });
    }
}
