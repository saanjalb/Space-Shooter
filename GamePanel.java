import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

public class GamePanel extends JPanel implements ActionListener, KeyListener {

    // Screen
    static final int WIDTH = 800;
    static final int HEIGHT = 600;

    // Player
    int playerX = 370, playerY = 500;
    int playerWidth = 50, playerHeight = 50;
    int playerSpeed = 5;
    int health = 3;
    boolean moveLeft, moveRight, moveUp, moveDown;

    // Bullets
    int[] bulletX = new int[20];
    int[] bulletY = new int[20];
    boolean[] bulletActive = new boolean[20];
    int bulletSpeed = 10;

    // Enemies
    static final int MAX_ENEMIES = 6;
    int[] enemyX = new int[MAX_ENEMIES];
    int[] enemyY = new int[MAX_ENEMIES];
    boolean[] enemyActive = new boolean[MAX_ENEMIES];
    int[] enemySpeed = new int[MAX_ENEMIES];
    int enemyWidth = 40, enemyHeight = 40;

    // Score
    int score = 0;

    // Game state
    boolean gameOver = false;
    boolean gameWon = false;

    // Timer
    Timer timer;

    // Random
    Random rand = new Random();

    // Invincibility frames after getting hit
    int invincibleFrames = 0;

    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);

        // Initialize bullets
        for (int i = 0; i < bulletActive.length; i++) bulletActive[i] = false;

        // Initialize enemies
        spawnAllEnemies();

        timer = new Timer(16, this); // ~60 FPS
        timer.start();
    }

    void spawnAllEnemies() {
        for (int i = 0; i < MAX_ENEMIES; i++) {
            spawnEnemy(i);
        }
    }

    void spawnEnemy(int i) {
        enemyX[i] = rand.nextInt(WIDTH - enemyWidth);
        enemyY[i] = rand.nextInt(200);
        enemyActive[i] = true;
        enemySpeed[i] = 1 + rand.nextInt(3); // Speed 1-3
    }

    void shoot() {
        for (int i = 0; i < bulletActive.length; i++) {
            if (!bulletActive[i]) {
                bulletX[i] = playerX + playerWidth / 2 - 4;
                bulletY[i] = playerY;
                bulletActive[i] = true;
                break;
            }
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!gameOver && !gameWon) {
            movePlayer();
            moveBullets();
            moveEnemies();
            checkCollisions();
            checkWin();
        }
        repaint();
    }

    void movePlayer() {
        if (moveLeft && playerX > 0) playerX -= playerSpeed;
        if (moveRight && playerX < WIDTH - playerWidth) playerX += playerSpeed;
        if (moveUp && playerY > 0) playerY -= playerSpeed;
        if (moveDown && playerY < HEIGHT - playerHeight) playerY += playerSpeed;
        if (invincibleFrames > 0) invincibleFrames--;
    }

    void moveBullets() {
        for (int i = 0; i < bulletActive.length; i++) {
            if (bulletActive[i]) {
                bulletY[i] -= bulletSpeed;
                if (bulletY[i] < 0) bulletActive[i] = false;
            }
        }
    }

    void moveEnemies() {
        for (int i = 0; i < MAX_ENEMIES; i++) {
            if (enemyActive[i]) {
                enemyY[i] += enemySpeed[i];
                // Bounce side to side
                enemyX[i] += (i % 2 == 0) ? enemySpeed[i] : -enemySpeed[i];
                if (enemyX[i] < 0 || enemyX[i] > WIDTH - enemyWidth) {
                    enemySpeed[i] = -enemySpeed[i];
                }
                // If enemy reaches bottom, respawn and lose health
                if (enemyY[i] > HEIGHT) {
                    if (invincibleFrames == 0) {
                        health--;
                        invincibleFrames = 60;
                        if (health <= 0) gameOver = true;
                    }
                    spawnEnemy(i);
                }
            }
        }
    }

    void checkCollisions() {
        Rectangle playerRect = new Rectangle(playerX, playerY, playerWidth, playerHeight);

        // Bullet-Enemy collision
        for (int b = 0; b < bulletActive.length; b++) {
            if (!bulletActive[b]) continue;
            Rectangle bulletRect = new Rectangle(bulletX[b], bulletY[b], 8, 16);

            for (int en = 0; en < MAX_ENEMIES; en++) {
                if (!enemyActive[en]) continue;
                Rectangle enemyRect = new Rectangle(enemyX[en], enemyY[en], enemyWidth, enemyHeight);

                if (bulletRect.intersects(enemyRect)) {
                    bulletActive[b] = false;
                    enemyActive[en] = false;
                    score += 10;

                    // Respawn enemy after short delay
                    Timer respawn = new Timer(1500, evt -> {
                        spawnEnemy(en);
                        ((Timer) evt.getSource()).stop();
                    });
                    respawn.start();
                    break;
                }
            }
        }

        // Player-Enemy collision
        if (invincibleFrames == 0) {
            for (int en = 0; en < MAX_ENEMIES; en++) {
                if (!enemyActive[en]) continue;
                Rectangle enemyRect = new Rectangle(enemyX[en], enemyY[en], enemyWidth, enemyHeight);
                if (playerRect.intersects(enemyRect)) {
                    health--;
                    invincibleFrames = 90;
                    spawnEnemy(en);
                    if (health <= 0) gameOver = true;
                    break;
                }
            }
        }
    }

    void checkWin() {
        if (score >= 100) gameWon = true;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw stars background
        g2.setColor(new Color(30, 30, 60));
        g2.fillRect(0, 0, WIDTH, HEIGHT);
        g2.setColor(Color.WHITE);
        for (int i = 0; i < 60; i++) {
            g2.fillOval((i * 137) % WIDTH, (i * 97) % HEIGHT, 2, 2);
        }

        // Draw player (flicker when invincible)
        if (invincibleFrames == 0 || invincibleFrames % 10 < 5) {
            g2.setColor(Color.CYAN);
            int[] xp = {playerX + playerWidth / 2, playerX, playerX + playerWidth};
            int[] yp = {playerY, playerY + playerHeight, playerY + playerHeight};
            g2.fillPolygon(xp, yp, 3);
            g2.setColor(Color.WHITE);
            g2.drawPolygon(xp, yp, 3);
        }

        // Draw bullets
        g2.setColor(Color.YELLOW);
        for (int i = 0; i < bulletActive.length; i++) {
            if (bulletActive[i]) {
                g2.fillRoundRect(bulletX[i], bulletY[i], 8, 16, 4, 4);
            }
        }

        // Draw enemies
        for (int i = 0; i < MAX_ENEMIES; i++) {
            if (enemyActive[i]) {
                g2.setColor(new Color(220, 50 + (i * 30) % 150, 50));
                g2.fillOval(enemyX[i], enemyY[i], enemyWidth, enemyHeight);
                g2.setColor(Color.RED);
                g2.drawOval(enemyX[i], enemyY[i], enemyWidth, enemyHeight);
                // Eyes
                g2.setColor(Color.WHITE);
                g2.fillOval(enemyX[i] + 8, enemyY[i] + 10, 8, 8);
                g2.fillOval(enemyX[i] + 24, enemyY[i] + 10, 8, 8);
                g2.setColor(Color.BLACK);
                g2.fillOval(enemyX[i] + 10, enemyY[i] + 12, 4, 4);
                g2.fillOval(enemyX[i] + 26, enemyY[i] + 12, 4, 4);
            }
        }

        // HUD
        g2.setFont(new Font("Arial", Font.BOLD, 18));
        g2.setColor(Color.WHITE);
        g2.drawString("Score: " + score, 10, 25);
        g2.drawString("Target: 100", 10, 48);

        // Health hearts
        g2.drawString("Lives: ", WIDTH - 160, 25);
        for (int i = 0; i < health; i++) {
            g2.setColor(Color.RED);
            g2.fillOval(WIDTH - 90 + (i * 28), 10, 22, 20);
        }

        // Controls hint
        g2.setColor(new Color(150, 150, 150));
        g2.setFont(new Font("Arial", Font.PLAIN, 13));
        g2.drawString("WASD / Arrow Keys: Move | SPACE: Shoot", WIDTH / 2 - 150, HEIGHT - 10);

        // Game Over screen
        if (gameOver) {
            g2.setColor(new Color(0, 0, 0, 160));
            g2.fillRect(0, 0, WIDTH, HEIGHT);
            g2.setColor(Color.RED);
            g2.setFont(new Font("Arial", Font.BOLD, 60));
            g2.drawString("GAME OVER", WIDTH / 2 - 170, HEIGHT / 2 - 20);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 24));
            g2.drawString("Final Score: " + score, WIDTH / 2 - 80, HEIGHT / 2 + 30);
            g2.drawString("Press R to Restart", WIDTH / 2 - 90, HEIGHT / 2 + 65);
        }

        // Win screen
        if (gameWon) {
            g2.setColor(new Color(0, 0, 0, 160));
            g2.fillRect(0, 0, WIDTH, HEIGHT);
            g2.setColor(Color.GREEN);
            g2.setFont(new Font("Arial", Font.BOLD, 60));
            g2.drawString("YOU WIN!", WIDTH / 2 - 150, HEIGHT / 2 - 20);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 24));
            g2.drawString("Final Score: " + score, WIDTH / 2 - 80, HEIGHT / 2 + 30);
            g2.drawString("Press R to Restart", WIDTH / 2 - 90, HEIGHT / 2 + 65);
        }
    }

    void restart() {
        playerX = 370; playerY = 500;
        health = 3; score = 0;
        gameOver = false; gameWon = false;
        invincibleFrames = 0;
        for (int i = 0; i < bulletActive.length; i++) bulletActive[i] = false;
        spawnAllEnemies();
    }

    @Override public void keyPressed(KeyEvent e) {
        int k = e.getKeyCode();
        if (k == KeyEvent.VK_LEFT  || k == KeyEvent.VK_A) moveLeft = true;
        if (k == KeyEvent.VK_RIGHT || k == KeyEvent.VK_D) moveRight = true;
        if (k == KeyEvent.VK_UP    || k == KeyEvent.VK_W) moveUp = true;
        if (k == KeyEvent.VK_DOWN  || k == KeyEvent.VK_S) moveDown = true;
        if (k == KeyEvent.VK_SPACE) shoot();
        if (k == KeyEvent.VK_R && (gameOver || gameWon)) restart();
    }

    @Override public void keyReleased(KeyEvent e) {
        int k = e.getKeyCode();
        if (k == KeyEvent.VK_LEFT  || k == KeyEvent.VK_A) moveLeft = false;
        if (k == KeyEvent.VK_RIGHT || k == KeyEvent.VK_D) moveRight = false;
        if (k == KeyEvent.VK_UP    || k == KeyEvent.VK_W) moveUp = false;
        if (k == KeyEvent.VK_DOWN  || k == KeyEvent.VK_S) moveDown = false;
    }

    @Override public void keyTyped(KeyEvent e) {}
}
