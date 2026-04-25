import java.awt.*;

public class PlayerPlane {
    private double x;
    private double y;
    private int width;
    private int height;
    private int lives;
    private boolean invincible;
    private int invincibleTimer;
    private double targetX;
    private double targetY;
    
    private static final int NORMAL_WIDTH = 50;
    private static final int NORMAL_HEIGHT = 60;
    private static final int SHRINK_WIDTH = 25;
    private static final int SHRINK_HEIGHT = 30;
    private static final double NORMAL_SPEED = 8;
    private static final double BOOST_SPEED = 12;
    private static final int INVINCIBLE_DURATION = 180;
    
    public PlayerPlane(int x, int y) {
        this.x = x;
        this.y = y;
        this.width = NORMAL_WIDTH;
        this.height = NORMAL_HEIGHT;
        this.lives = 3;
        this.invincible = false;
        this.invincibleTimer = 0;
        this.targetX = x;
        this.targetY = y;
    }
    
    public void update(Point target, boolean boosting, boolean shrinking) {
        this.targetX = target.x;
        this.targetY = target.y;
        
        double speed = boosting ? BOOST_SPEED : NORMAL_SPEED;
        
        double dx = targetX - x;
        double dy = targetY - y;
        double distance = Math.sqrt(dx * dx + dy * dy);
        
        if (distance > speed) {
            x += (dx / distance) * speed;
            y += (dy / distance) * speed;
        } else {
            x = targetX;
            y = targetY;
        }
        
        width = shrinking ? SHRINK_WIDTH : NORMAL_WIDTH;
        height = shrinking ? SHRINK_HEIGHT : NORMAL_HEIGHT;
        
        x = Math.max(width / 2, Math.min(GameFrame.WIDTH - width / 2, x));
        y = Math.max(height / 2, Math.min(GameFrame.HEIGHT - height / 2, y));
        
        if (invincible) {
            invincibleTimer--;
            if (invincibleTimer <= 0) {
                invincible = false;
            }
        }
    }
    
    public void draw(Graphics2D g2d) {
        if (invincible && (invincibleTimer / 5) % 2 == 0) {
            return;
        }
        
        g2d.setColor(Color.BLUE);
        int[] xPoints = {
            (int)x,
            (int)x - width / 2,
            (int)x + width / 2
        };
        int[] yPoints = {
            (int)y - height / 2,
            (int)y + height / 2,
            (int)y + height / 2
        };
        g2d.fillPolygon(xPoints, yPoints, 3);
        
        g2d.setColor(Color.CYAN);
        int flameHeight = height / 3;
        int flameWidth = width / 4;
        int[] flameXPoints = {
            (int)x - flameWidth / 2,
            (int)x,
            (int)x + flameWidth / 2
        };
        int[] flameYPoints = {
            (int)y + height / 2,
            (int)y + height / 2 + flameHeight,
            (int)y + height / 2
        };
        g2d.fillPolygon(flameXPoints, flameYPoints, 3);
        
        g2d.setColor(Color.WHITE);
        int cockpitSize = width / 5;
        g2d.fillOval((int)x - cockpitSize / 2, (int)y - cockpitSize / 2, cockpitSize, cockpitSize);
    }
    
    public Rectangle getBounds() {
        return new Rectangle(
            (int)x - width / 2,
            (int)y - height / 2,
            width,
            height
        );
    }
    
    public double getX() { return x; }
    public double getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public int getLives() { return lives; }
    
    public void setX(double x) { this.x = x; }
    public void setY(double y) { this.y = y; }
    
    public void loseLife() {
        if (lives > 0) {
            lives--;
        }
    }
    
    public boolean isInvincible() {
        return invincible;
    }
    
    public void setInvincible() {
        this.invincible = true;
        this.invincibleTimer = INVINCIBLE_DURATION;
    }
}
