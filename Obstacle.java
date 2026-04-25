import java.awt.*;
import java.util.Random;

public class Obstacle {
    private double x;
    private double y;
    private int width;
    private int height;
    private double speed;
    private Color color;
    private Random random;
    
    public Obstacle(double x, double y, int width, int height, double speed) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.speed = speed;
        this.random = new Random();
        
        int red = 100 + random.nextInt(100);
        int green = 100 + random.nextInt(100);
        int blue = 150 + random.nextInt(100);
        this.color = new Color(red, green, blue);
    }
    
    public void update() {
        x += speed;
    }
    
    public void draw(Graphics2D g2d) {
        g2d.setColor(color);
        g2d.fillRoundRect((int)x, (int)y, width, height, 15, 15);
        
        g2d.setColor(color.darker());
        g2d.setStroke(new BasicStroke(3));
        g2d.drawRoundRect((int)x, (int)y, width, height, 15, 15);
        
        g2d.setColor(color.brighter());
        g2d.setStroke(new BasicStroke(1));
        g2d.drawLine((int)x + 10, (int)y + 10, (int)x + width - 10, (int)y + 10);
        g2d.drawLine((int)x + 10, (int)y + height - 10, (int)x + width - 10, (int)y + height - 10);
    }
    
    public Rectangle getBounds() {
        return new Rectangle((int)x, (int)y, width, height);
    }
    
    public double getX() { return x; }
    public double getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
}
