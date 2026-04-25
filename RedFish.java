import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Arc2D;

public class RedFish {
    private double x;
    private double y;
    private double targetY;
    private int width;
    private int height;
    private int state;
    private int timer;
    private double playerX;
    private double playerY;
    
    public RedFish(double playerX, double playerY) {
        this.playerX = playerX;
        this.playerY = playerY;
        this.x = playerX;
        this.y = -150;
        this.targetY = playerY - 50;
        this.width = 120;
        this.height = 100;
        this.state = 0;
        this.timer = 0;
    }
    
    public void update() {
        timer++;
        
        switch (state) {
            case 0:
                y += 5;
                if (y >= targetY) {
                    y = targetY;
                    state = 1;
                    timer = 0;
                }
                break;
            case 1:
                if (timer >= 30) {
                    state = 2;
                    timer = 0;
                }
                break;
            case 2:
                if (timer >= 40) {
                    state = 3;
                    timer = 0;
                }
                break;
            case 3:
                y -= 3;
                if (y < -200) {
                    state = 4;
                }
                break;
        }
    }
    
    public void draw(Graphics2D g2d, int transitionTimer) {
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        switch (state) {
            case 0:
                drawFish(g2d, false);
                break;
            case 1:
                drawFish(g2d, false);
                break;
            case 2:
                drawFish(g2d, true);
                break;
            case 3:
                if (timer < 20) {
                    drawFish(g2d, true);
                } else {
                    drawFish(g2d, false);
                }
                break;
            case 4:
                break;
        }
    }
    
    private void drawFish(Graphics2D g2d, boolean mouthOpen) {
        double bodyX = x - width / 2;
        double bodyY = y - height / 2;
        
        g2d.setColor(Color.RED);
        Ellipse2D.Double body = new Ellipse2D.Double(bodyX, bodyY, width, height);
        g2d.fill(body);
        
        g2d.setColor(new Color(200, 0, 0));
        g2d.fillArc((int)bodyX, (int)bodyY + height / 4, width / 2, height / 2, 90, 180);
        
        g2d.setColor(Color.RED);
        int tailWidth = width / 3;
        int tailHeight = height;
        int[] tailXPoints = {
            (int)(x - width / 2),
            (int)(x - width / 2 - tailWidth),
            (int)(x - width / 2 - tailWidth)
        };
        int[] tailYPoints = {
            (int)y,
            (int)(y - tailHeight / 2),
            (int)(y + tailHeight / 2)
        };
        g2d.fillPolygon(tailXPoints, tailYPoints, 3);
        
        g2d.setColor(Color.ORANGE);
        int finWidth = width / 4;
        int finHeight = height / 3;
        g2d.fillArc((int)(x - finWidth / 2), (int)(bodyY - finHeight / 2), finWidth, finHeight, 0, 180);
        
        g2d.setColor(Color.WHITE);
        int eyeSize = width / 6;
        int eyeX = (int)(x + width / 4);
        int eyeY = (int)(y - height / 4);
        g2d.fillOval(eyeX, eyeY, eyeSize, eyeSize);
        
        g2d.setColor(Color.BLACK);
        int pupilSize = eyeSize / 2;
        g2d.fillOval(eyeX + eyeSize / 4, eyeY + eyeSize / 4, pupilSize, pupilSize);
        
        if (mouthOpen) {
            g2d.setColor(new Color(139, 0, 0));
            int mouthWidth = width / 2;
            int mouthHeight = height / 2;
            int mouthX = (int)(x + width / 4);
            int mouthY = (int)(y - mouthHeight / 4);
            
            Arc2D.Double mouth = new Arc2D.Double(
                mouthX, mouthY,
                mouthWidth, mouthHeight,
                -90, 180, Arc2D.PIE
            );
            g2d.fill(mouth);
            
            g2d.setColor(Color.PINK);
            g2d.fillArc(mouthX + 5, mouthY + 10, mouthWidth - 10, mouthHeight - 20, -90, 180);
        } else {
            g2d.setColor(new Color(139, 0, 0));
            int mouthWidth = width / 3;
            int mouthHeight = 5;
            int mouthX = (int)(x + width / 4);
            int mouthY = (int)(y + height / 6);
            g2d.fillOval(mouthX, mouthY, mouthWidth, mouthHeight);
        }
        
        g2d.setColor(Color.WHITE);
        int scaleX = (int)width / 20;
        int scaleY = (int)height / 20;
        g2d.fillOval((int)(x - scaleX / 2), (int)(y - scaleY / 2), scaleX, scaleY);
        g2d.fillOval((int)(x - width / 4 - scaleX / 2), (int)(y - height / 4 - scaleY / 2), scaleX, scaleY);
        g2d.fillOval((int)(x - width / 4 - scaleX / 2), (int)(y + height / 4 - scaleY / 2), scaleX, scaleY);
    }
}
