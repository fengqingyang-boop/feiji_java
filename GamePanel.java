import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GamePanel extends JPanel implements ActionListener, MouseListener, MouseMotionListener, KeyListener {
    
    public enum GameState {
        VERTICAL_GAME,
        TRANSITION_ANIMATION,
        HORIZONTAL_GAME,
        GAME_OVER
    }
    
    private static final double BOOST_MULTIPLIER = 1.8;
    
    private GameState currentState;
    private Timer gameTimer;
    private Random random;
    
    private PlayerPlane player;
    private List<EnemyPlane> enemies;
    private List<Bullet> playerBullets;
    private List<Bullet> enemyBullets;
    
    private int score;
    private int difficulty;
    private int enemySpawnTimer;
    private int enemyShootTimer;
    
    private RedFish redFish;
    private int transitionTimer;
    
    private List<Obstacle> obstacles;
    private int horizontalTimeLeft;
    private int horizontalSpawnTimer;
    
    private Point mousePosition;
    private boolean spacePressed;
    private boolean rightClickPressed;
    
    private boolean wPressed;
    private boolean sPressed;
    
    public GamePanel() {
        setBackground(Color.BLACK);
        setFocusable(true);
        addMouseListener(this);
        addMouseMotionListener(this);
        addKeyListener(this);
        
        random = new Random();
        initGame();
        
        gameTimer = new Timer(16, this);
        gameTimer.start();
    }
    
    private void initGame() {
        currentState = GameState.VERTICAL_GAME;
        player = new PlayerPlane(GameFrame.WIDTH / 2, GameFrame.HEIGHT - 100);
        enemies = new ArrayList<>();
        playerBullets = new ArrayList<>();
        enemyBullets = new ArrayList<>();
        obstacles = new ArrayList<>();
        score = 0;
        difficulty = 1;
        enemySpawnTimer = 0;
        enemyShootTimer = 0;
        mousePosition = new Point(GameFrame.WIDTH / 2, GameFrame.HEIGHT - 100);
        spacePressed = false;
        rightClickPressed = false;
        wPressed = false;
        sPressed = false;
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        switch (currentState) {
            case VERTICAL_GAME:
                updateVerticalGame();
                break;
            case TRANSITION_ANIMATION:
                updateTransition();
                break;
            case HORIZONTAL_GAME:
                updateHorizontalGame();
                break;
        }
        repaint();
    }
    
    private void updateVerticalGame() {
        double speedMultiplier = spacePressed ? BOOST_MULTIPLIER : 1.0;
        
        player.update(mousePosition, spacePressed, rightClickPressed);
        
        enemySpawnTimer++;
        int baseSpawnRate = Math.max(40, 120 - difficulty * 10);
        int spawnRate = (int)(baseSpawnRate / speedMultiplier);
        if (enemySpawnTimer >= spawnRate) {
            spawnEnemy();
            enemySpawnTimer = 0;
        }
        
        enemyShootTimer++;
        int shootRate = (int)(60 / speedMultiplier);
        if (enemyShootTimer >= shootRate) {
            for (EnemyPlane enemy : enemies) {
                if (random.nextDouble() < 0.3 * speedMultiplier) {
                    enemyBullets.add(new Bullet(
                        enemy.getX() + enemy.getWidth() / 2 - 3,
                        enemy.getY() + enemy.getHeight(),
                        0, (4 + difficulty * 0.5)
                    ));
                }
            }
            enemyShootTimer = 0;
        }
        
        for (EnemyPlane enemy : enemies) {
            enemy.update(speedMultiplier);
        }
        
        for (int i = playerBullets.size() - 1; i >= 0; i--) {
            Bullet bullet = playerBullets.get(i);
            bullet.update();
            if (bullet.getY() < -10 || bullet.getY() > GameFrame.HEIGHT ||
                bullet.getX() < -10 || bullet.getX() > GameFrame.WIDTH) {
                playerBullets.remove(i);
            }
        }
        
        for (int i = enemyBullets.size() - 1; i >= 0; i--) {
            Bullet bullet = enemyBullets.get(i);
            bullet.update(speedMultiplier);
            if (bullet.getY() < -10 || bullet.getY() > GameFrame.HEIGHT ||
                bullet.getX() < -10 || bullet.getX() > GameFrame.WIDTH) {
                enemyBullets.remove(i);
            }
        }
        
        for (int i = enemies.size() - 1; i >= 0; i--) {
            EnemyPlane enemy = enemies.get(i);
            if (enemy.getY() > GameFrame.HEIGHT + 50) {
                enemies.remove(i);
            }
        }
        
        checkCollisions();
        
        if (score % 500 == 0 && score > 0) {
            difficulty = Math.min(10, difficulty + 1);
        }
    }
    
    private void spawnEnemy() {
        int x = random.nextInt(GameFrame.WIDTH - 50) + 25;
        int type = random.nextInt(3);
        EnemyPlane enemy;
        
        switch (type) {
            case 0:
                enemy = new EnemyPlane(x, -50, 40, 40, 2 + difficulty * 0.3, 1, 30);
                break;
            case 1:
                enemy = new EnemyPlane(x, -50, 50, 50, 1.5 + difficulty * 0.2, 2, 50);
                break;
            default:
                enemy = new EnemyPlane(x, -50, 35, 35, 3 + difficulty * 0.4, 1, 20);
                break;
        }
        enemies.add(enemy);
    }
    
    private void checkCollisions() {
        Rectangle playerBounds = player.getBounds();
        
        for (int i = playerBullets.size() - 1; i >= 0; i--) {
            Bullet bullet = playerBullets.get(i);
            Rectangle bulletBounds = bullet.getBounds();
            
            for (int j = enemies.size() - 1; j >= 0; j--) {
                EnemyPlane enemy = enemies.get(j);
                if (bulletBounds.intersects(enemy.getBounds())) {
                    enemy.takeDamage();
                    playerBullets.remove(i);
                    if (enemy.isDead()) {
                        score += enemy.getScoreValue();
                        enemies.remove(j);
                    }
                    break;
                }
            }
        }
        
        for (Bullet bullet : enemyBullets) {
            if (playerBounds.intersects(bullet.getBounds())) {
                playerTakeDamage();
                return;
            }
        }
        
        for (EnemyPlane enemy : enemies) {
            if (playerBounds.intersects(enemy.getBounds())) {
                playerTakeDamage();
                return;
            }
        }
    }
    
    private void playerTakeDamage() {
        if (!player.isInvincible()) {
            if (player.getLives() > 1) {
                player.loseLife();
                player.setInvincible();
            } else {
                startTransitionAnimation();
            }
        }
    }
    
    private void startTransitionAnimation() {
        currentState = GameState.TRANSITION_ANIMATION;
        redFish = new RedFish(player.getX(), player.getY());
        transitionTimer = 0;
    }
    
    private void updateTransition() {
        transitionTimer++;
        redFish.update();
        
        if (transitionTimer >= 180) {
            startHorizontalGame();
        }
    }
    
    private void startHorizontalGame() {
        currentState = GameState.HORIZONTAL_GAME;
        obstacles = new ArrayList<>();
        horizontalTimeLeft = 900;
        horizontalSpawnTimer = 0;
    }
    
    private void updateHorizontalGame() {
        horizontalTimeLeft--;
        
        double playerY = player.getY();
        double speed = 5;
        if (wPressed && playerY > 50) {
            player.setY(playerY - speed);
        }
        if (sPressed && playerY < GameFrame.HEIGHT - 100) {
            player.setY(playerY + speed);
        }
        player.setX(100);
        
        horizontalSpawnTimer++;
        int spawnRate = Math.max(20, 60 - (900 - horizontalTimeLeft) / 20);
        if (horizontalSpawnTimer >= spawnRate) {
            spawnHorizontalObstacle();
            horizontalSpawnTimer = 0;
        }
        
        for (int i = obstacles.size() - 1; i >= 0; i--) {
            Obstacle obstacle = obstacles.get(i);
            obstacle.update();
            if (obstacle.getX() < -100) {
                obstacles.remove(i);
            }
        }
        
        Rectangle playerBounds = new Rectangle(
            (int)player.getX() - 20,
            (int)player.getY() - 20,
            40,
            40
        );
        
        for (Obstacle obstacle : obstacles) {
            if (playerBounds.intersects(obstacle.getBounds())) {
                horizontalTimeLeft = 900;
                obstacles.clear();
                break;
            }
        }
        
        if (horizontalTimeLeft <= 0) {
            returnToVerticalGame();
        }
    }
    
    private void spawnHorizontalObstacle() {
        int height = 40 + random.nextInt(60);
        int gap = 150 + random.nextInt(100);
        int y = random.nextInt(GameFrame.HEIGHT - height);
        
        obstacles.add(new Obstacle(GameFrame.WIDTH + 50, y, 60, height, -4));
        
        if (random.nextDouble() < 0.6) {
            int y2;
            if (y < GameFrame.HEIGHT / 2) {
                y2 = y + height + gap;
            } else {
                y2 = y - gap - 80;
            }
            if (y2 >= 0 && y2 + 80 <= GameFrame.HEIGHT) {
                obstacles.add(new Obstacle(GameFrame.WIDTH + 50, y2, 60, 80, -4));
            }
        }
    }
    
    private void returnToVerticalGame() {
        currentState = GameState.VERTICAL_GAME;
        player = new PlayerPlane(GameFrame.WIDTH / 2, GameFrame.HEIGHT - 100);
        enemies.clear();
        playerBullets.clear();
        enemyBullets.clear();
        player.setInvincible();
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        drawBackground(g2d);
        
        switch (currentState) {
            case VERTICAL_GAME:
                drawVerticalGame(g2d);
                break;
            case TRANSITION_ANIMATION:
                drawTransition(g2d);
                break;
            case HORIZONTAL_GAME:
                drawHorizontalGame(g2d);
                break;
        }
    }
    
    private void drawBackground(Graphics2D g2d) {
        double speedMultiplier = spacePressed ? BOOST_MULTIPLIER : 1.0;
        int scrollSpeed = (int)(20 / speedMultiplier);
        
        g2d.setColor(Color.WHITE);
        for (int i = 0; i < 50; i++) {
            int x = (i * 37) % GameFrame.WIDTH;
            int y = ((int)(System.currentTimeMillis() / scrollSpeed) + i * 53) % GameFrame.HEIGHT;
            int size = (i % 3) + 1;
            g2d.fillOval(x, y, size, size);
        }
    }
    
    private void drawVerticalGame(Graphics2D g2d) {
        for (Bullet bullet : playerBullets) {
            bullet.draw(g2d, Color.YELLOW);
        }
        
        for (Bullet bullet : enemyBullets) {
            bullet.draw(g2d, Color.RED);
        }
        
        for (EnemyPlane enemy : enemies) {
            enemy.draw(g2d);
        }
        
        player.draw(g2d);
        
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 20));
        g2d.drawString("Score: " + score, 20, 30);
        g2d.drawString("Lives: " + player.getLives(), 20, 60);
        g2d.drawString("Level: " + difficulty, 20, 90);
        
        if (spacePressed) {
            g2d.setColor(Color.GREEN);
            g2d.drawString("BOOST", GameFrame.WIDTH - 100, 30);
        }
        if (rightClickPressed) {
            g2d.setColor(Color.CYAN);
            g2d.drawString("SHRUNK", GameFrame.WIDTH - 100, 60);
        }
    }
    
    private void drawTransition(Graphics2D g2d) {
        for (EnemyPlane enemy : enemies) {
            enemy.draw(g2d);
        }
        for (Bullet bullet : enemyBullets) {
            bullet.draw(g2d, Color.RED);
        }
        
        redFish.draw(g2d, transitionTimer);
        player.draw(g2d);
        
        if (transitionTimer < 60) {
            g2d.setColor(new Color(255, 0, 0, 100));
            g2d.fillRect(0, 0, GameFrame.WIDTH, GameFrame.HEIGHT);
        }
    }
    
    private void drawHorizontalGame(Graphics2D g2d) {
        g2d.setColor(new Color(30, 30, 50));
        g2d.fillRect(0, 0, GameFrame.WIDTH, GameFrame.HEIGHT);
        
        g2d.setColor(Color.CYAN);
        for (int i = 0; i < 30; i++) {
            int x = (int)((System.currentTimeMillis() / 10) + i * 47) % GameFrame.WIDTH;
            int y = (i * 73) % GameFrame.HEIGHT;
            int size = (i % 4) + 2;
            g2d.fillOval(x, y, size, size);
        }
        
        for (Obstacle obstacle : obstacles) {
            obstacle.draw(g2d);
        }
        
        g2d.setColor(Color.BLUE);
        g2d.fillOval((int)player.getX() - 20, (int)player.getY() - 20, 40, 40);
        g2d.setColor(Color.CYAN);
        g2d.fillOval((int)player.getX() - 15, (int)player.getY() - 15, 30, 30);
        g2d.setColor(Color.WHITE);
        g2d.fillOval((int)player.getX() - 8, (int)player.getY() - 8, 16, 16);
        
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 30));
        int timeLeft = (horizontalTimeLeft + 59) / 60;
        g2d.drawString("Time left: " + timeLeft + " sec", GameFrame.WIDTH / 2 - 100, 50);
        g2d.drawString("W/S to move", GameFrame.WIDTH / 2 - 100, 100);
    }
    
    @Override
    public void mouseClicked(MouseEvent e) {}
    
    @Override
    public void mousePressed(MouseEvent e) {
        if (currentState == GameState.VERTICAL_GAME) {
            if (SwingUtilities.isLeftMouseButton(e)) {
                shoot();
            }
            if (SwingUtilities.isRightMouseButton(e)) {
                rightClickPressed = true;
            }
        }
    }
    
    @Override
    public void mouseReleased(MouseEvent e) {
        if (SwingUtilities.isRightMouseButton(e)) {
            rightClickPressed = false;
        }
    }
    
    @Override
    public void mouseEntered(MouseEvent e) {}
    
    @Override
    public void mouseExited(MouseEvent e) {}
    
    @Override
    public void mouseDragged(MouseEvent e) {
        mousePosition = e.getPoint();
    }
    
    @Override
    public void mouseMoved(MouseEvent e) {
        mousePosition = e.getPoint();
    }
    
    private void shoot() {
        if (currentState == GameState.VERTICAL_GAME) {
            double speedBoost = spacePressed ? 2 : 1;
            int width = rightClickPressed ? 4 : 6;
            int height = rightClickPressed ? 8 : 15;
            
            playerBullets.add(new Bullet(
                player.getX() - width / 2,
                player.getY() - player.getHeight() / 2,
                0, -12 * speedBoost
            ));
            
            if (spacePressed) {
                playerBullets.add(new Bullet(
                    player.getX() - 20,
                    player.getY() - player.getHeight() / 2 + 10,
                    -2, -10 * speedBoost
                ));
                playerBullets.add(new Bullet(
                    player.getX() + 20,
                    player.getY() - player.getHeight() / 2 + 10,
                    2, -10 * speedBoost
                ));
            }
        }
    }
    
    @Override
    public void keyTyped(KeyEvent e) {}
    
    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_SPACE) {
            spacePressed = true;
        }
        if (e.getKeyCode() == KeyEvent.VK_W) {
            wPressed = true;
        }
        if (e.getKeyCode() == KeyEvent.VK_S) {
            sPressed = true;
        }
    }
    
    @Override
    public void keyReleased(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_SPACE) {
            spacePressed = false;
        }
        if (e.getKeyCode() == KeyEvent.VK_W) {
            wPressed = false;
        }
        if (e.getKeyCode() == KeyEvent.VK_S) {
            sPressed = false;
        }
    }
}
