import java.awt.*;

public class Bullet {
    private double x;
    private double y;
    private double baseVx;
    private double baseVy;
    private int width;
    private int height;
    
    public Bullet(double x, double y, double vx, double vy) {
        this.x = x;
        this.y = y;
        this.baseVx = vx;
        this.baseVy = vy;
        this.width = 6;
        this.height = 15;
    }
    
    public Bullet(double x, double y, double vx, double vy, int width, int height) {
        this.x = x;
        this.y = y;
        this.baseVx = vx;
        this.baseVy = vy;
        this.width = width;
        this.height = height;
    }
    
    public void update(double speedMultiplier) {
        x += baseVx * speedMultiplier;
        y += baseVy * speedMultiplier;
    }
    
    public void update() {
        update(1.0);
    }
    
    public void draw(Graphics2D g2d, Color color) {
        g2d.setColor(color);
        if (baseVy < 0) {
            int[] xPoints = {
                (int)(x + width / 2),
                (int)x,
                (int)(x + width)
            };
            int[] yPoints = {
                (int)y,
                (int)(y + height),
                (int)(y + height)
            };
            g2d.fillPolygon(xPoints, yPoints, 3);
        } else {
            int[] xPoints = {
                (int)(x + width / 2),
                (int)x,
                (int)(x + width)
            };
            int[] yPoints = {
                (int)(y + height),
                (int)y,
                (int)y
            };
            g2d.fillPolygon(xPoints, yPoints, 3);
        }
    }
    
    public Rectangle getBounds() {
        return new Rectangle((int)x, (int)y, width, height);
    }
    
    public double getX() { return x; }
    public double getY() { return y; }
    public double getVx() { return baseVx; }
    public double getVy() { return baseVy; }
}
