import java.awt.*;

public class EnemyPlane {
    private double x;
    private double y;
    private int width;
    private int height;
    private double baseSpeed;
    private int hp;
    private int maxHp;
    private int scoreValue;
    private double baseVx;
    private double baseVy;
    private int pattern;
    
    public EnemyPlane(double x, double y, int width, int height, double speed, int hp, int scoreValue) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.baseSpeed = speed;
        this.hp = hp;
        this.maxHp = hp;
        this.scoreValue = scoreValue;
        this.baseVy = speed;
        this.baseVx = 0;
        this.pattern = (int)(Math.random() * 3);
        
        switch (pattern) {
            case 0:
                baseVx = (Math.random() > 0.5 ? 1 : -1) * (speed * 0.3);
                break;
            case 1:
                baseVx = 0;
                break;
            case 2:
                baseVx = (Math.random() > 0.5 ? 1 : -1) * (speed * 0.5);
                break;
        }
    }
    
    public void update(double speedMultiplier) {
        double vy = baseVy * speedMultiplier;
        double vx = baseVx * speedMultiplier;
        
        y += vy;
        
        if (pattern == 0) {
            x += vx;
            if (x < width / 2 || x > GameFrame.WIDTH - width / 2) {
                baseVx = -baseVx;
            }
        } else if (pattern == 2) {
            double angle = System.currentTimeMillis() / 500.0;
            x += Math.sin(angle) * baseSpeed * 0.8 * speedMultiplier;
        }
        
        x = Math.max(width / 2, Math.min(GameFrame.WIDTH - width / 2, x));
    }
    
    public void draw(Graphics2D g2d) {
        g2d.setColor(Color.RED);
        int[] xPoints = {
            (int)x,
            (int)x - width / 2,
            (int)x + width / 2
        };
        int[] yPoints = {
            (int)y + height / 2,
            (int)y - height / 2,
            (int)y - height / 2
        };
        g2d.fillPolygon(xPoints, yPoints, 3);
        
        g2d.setColor(Color.DARK_GRAY);
        g2d.fillRect((int)x - width / 2, (int)y - height / 2 - 10, width, 5);
        
        g2d.setColor(Color.GREEN);
        int healthWidth = (int)((double)hp / maxHp * width);
        g2d.fillRect((int)x - width / 2, (int)y - height / 2 - 10, healthWidth, 5);
        
        g2d.setColor(Color.ORANGE);
        int cockPitSize = width / 4;
        g2d.fillOval((int)x - cockPitSize / 2, (int)y - cockPitSize / 2, cockPitSize, cockPitSize);
    }
    
    public Rectangle getBounds() {
        return new Rectangle(
            (int)x - width / 2,
            (int)y - height / 2,
            width,
            height
        );
    }
    
    public void takeDamage() {
        hp--;
    }
    
    public boolean isDead() {
        return hp <= 0;
    }
    
    public double getX() { return x; }
    public double getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public int getScoreValue() { return scoreValue; }
}
