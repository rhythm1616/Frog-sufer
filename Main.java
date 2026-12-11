
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;
import javax.swing.*;

public class Main extends JPanel implements ActionListener {

    // Window settings
    final int WIDTH = 900;
    final int HEIGHT = 650;

    javax.swing.Timer timer;
    Random random = new Random();

    // Game settings
    int lane = 1;
    int playerY = 520;

    int jumpTicks = 0;
    int slideTicks = 0;
    int animationFrame = 0;

    int score = 0;
    int coins = 0;
    int speed = 7;

    int roadMove = 0;
    int spawnCounter = 0;
    int coinCounter = 0;

    boolean started = false;
    boolean paused = false;
    boolean gameOver = false;

    // Game objects
    ArrayList<Obstacle> obstacles = new ArrayList<>();
    ArrayList<Coin> coinList = new ArrayList<>();

    Color[] obstacleColors = {
        Color.RED,
        Color.BLUE,
        Color.MAGENTA
    };

    // Obstacle types
    static final int TRAIN = 0;
    static final int HURDLE = 1;
    static final int LOW_BARRIER = 2;

    class Obstacle {
        int lane;
        int y;
        int type;

        Obstacle(int lane, int y, int type) {
            this.lane = lane;
            this.y = y;
            this.type = type;
        }
    }

    class Coin {
        int lane;
        int y;

        Coin(int lane, int y) {
            this.lane = lane;
            this.y = y;
        }
    }

    // Constructor
    public Main() {

        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setFocusable(true);

        setupControls();

        timer = new javax.swing.Timer(30, this);
        timer.start();
    }

    // Keyboard controls
    void setupControls() {

        // Left
        addKeyAction("LEFT", "left", () -> {
            if (started && !paused && !gameOver && lane > 0) {
                lane--;
            }
        });

        addKeyAction("A", "leftA", () -> {
            if (started && !paused && !gameOver && lane > 0) {
                lane--;
            }
        });

        // Right
        addKeyAction("RIGHT", "right", () -> {
            if (started && !paused && !gameOver && lane < 2) {
                lane++;
            }
        });

        addKeyAction("D", "rightD", () -> {
            if (started && !paused && !gameOver && lane < 2) {
                lane++;
            }
        });

        // Jump
        addKeyAction("SPACE", "jump", () -> {
            if (started && !paused && !gameOver
                    && jumpTicks == 0 && slideTicks == 0) {
                jumpTicks = 18;
            }
        });

        addKeyAction("UP", "jumpUp", () -> {
            if (started && !paused && !gameOver
                    && jumpTicks == 0 && slideTicks == 0) {
                jumpTicks = 18;
            }
        });

        // Slide
        addKeyAction("DOWN", "slide", () -> {
            if (started && !paused && !gameOver
                    && slideTicks == 0 && jumpTicks == 0) {
                slideTicks = 18;
            }
        });

        // Pause
        addKeyAction("P", "pause", () -> {
            if (started && !gameOver) {
                paused = !paused;
                repaint();
            }
        });

        // Start / Restart
        addKeyAction("ENTER", "enter", () -> {
            if (!started || gameOver) {
                restartGame();
            }
        });
    }

    void addKeyAction(String key, String name, Runnable action) {

        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(
            KeyStroke.getKeyStroke(key), name
        );

        getActionMap().put(name, new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                action.run();
            }
        });
    }

    // Restart game
    void restartGame() {

        lane = 1;
        jumpTicks = 0;
        slideTicks = 0;
        animationFrame = 0;

        score = 0;
        coins = 0;
        speed = 7;

        roadMove = 0;
        spawnCounter = 0;
        coinCounter = 0;

        obstacles.clear();
        coinList.clear();

        started = true;
        paused = false;
        gameOver = false;

        repaint();
    }

    // Frog jump height
    int getJumpHeight() {

        if (jumpTicks <= 0) {
            return 0;
        }

        return (18 - Math.abs(9 - jumpTicks)) * 5;
    }

    // Perspective lane position
    int getLaneX(int lane, int y) {

        int topX = 330 + lane * 120;
        int bottomX = 180 + lane * 270;

        int position = Math.max(0, Math.min(650, y));

        return topX + (bottomX - topX) * position / 650;
    }

    // Game update
    @Override
    public void actionPerformed(ActionEvent e) {

        if (!started || paused || gameOver) {
            repaint();
            return;
        }

        animationFrame++;
        score++;

        roadMove += speed;

        if (roadMove >= 100) {
            roadMove = 0;
        }

        // Jump and slide countdown
        if (jumpTicks > 0) {
            jumpTicks--;
        }

        if (slideTicks > 0) {
            slideTicks--;
        }

        // Increase difficulty
        speed = Math.min(16, 7 + score / 1200);

        // Spawn obstacles
        spawnCounter++;

        if (spawnCounter >= Math.max(22, 65 - speed * 2)) {

            spawnCounter = 0;

            int type = random.nextInt(3);
            int obstacleLane = random.nextInt(3);

            obstacles.add(
                new Obstacle(obstacleLane, -160, type)
            );
        }

        // Spawn coins
        coinCounter++;

        if (coinCounter >= 24) {

            coinCounter = 0;

            coinList.add(
                new Coin(random.nextInt(3), -30)
            );
        }

        moveObstacles();
        moveCoins();

        repaint();
    }

    // Move and detect obstacles
    void moveObstacles() {

        Iterator<Obstacle> it = obstacles.iterator();

        while (it.hasNext()) {

            Obstacle ob = it.next();

            ob.y += speed;

            boolean nearPlayer =
                ob.y + 150 > playerY - 30 &&
                ob.y < playerY + 55;

            if (ob.lane == lane && nearPlayer) {

                boolean hit = false;

                if (ob.type == TRAIN) {
                    hit = true;
                }

                if (ob.type == HURDLE &&
                    getJumpHeight() < 40) {
                    hit = true;
                }

                if (ob.type == LOW_BARRIER &&
                    slideTicks == 0) {
                    hit = true;
                }

                if (hit) {
                    gameOver = true;
                }
            }

            if (ob.y > HEIGHT + 200) {
                it.remove();
            }
        }
    }

    // Move and collect coins
    void moveCoins() {

        Iterator<Coin> it = coinList.iterator();

        while (it.hasNext()) {

            Coin c = it.next();

            c.y += speed;

            if (c.lane == lane &&
                Math.abs(c.y - playerY) < 45) {

                coins += 10;
                it.remove();

            } else if (c.y > HEIGHT) {
                it.remove();
            }
        }
    }

    // Main drawing
    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;

        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        drawBackground(g2);
        drawRoad(g2);
        drawCoins(g2);
        drawObstacles(g2);
        drawFrog(g2);
        drawScore(g2);

        if (!started) {
            drawStartScreen(g2);
        }

        if (paused) {
            drawPauseScreen(g2);
        }

        if (gameOver) {
            drawGameOver(g2);
        }
    }

    // Colourful background
    void drawBackground(Graphics2D g) {

        GradientPaint sky = new GradientPaint(
            0, 0, new Color(50, 180, 255),
            0, 400, new Color(255, 150, 210)
        );

        g.setPaint(sky);
        g.fillRect(0, 0, WIDTH, HEIGHT);

        // Sun
        g.setColor(Color.YELLOW);
        g.fillOval(730, 40, 90, 90);

        // Hills
        g.setColor(new Color(80, 220, 120));
        g.fillOval(-150, 230, 450, 300);
        g.fillOval(150, 250, 400, 280);

        g.setColor(new Color(40, 180, 100));
        g.fillOval(500, 230, 450, 350);

        // Trees
        for (int i = 0; i < 9; i++) {

            int x = i * 115;

            g.setColor(new Color(110, 65, 30));
            g.fillRect(x, 310, 18, 100);

            g.setColor(obstacleColors[i % 3]);
            g.fillOval(x - 25, 270, 70, 70);

            g.setColor(Color.GREEN);
            g.fillOval(x - 10, 250, 55, 55);
        }

        // Clouds
        g.setColor(Color.WHITE);

        g.fillOval(80, 65, 80, 40);
        g.fillOval(120, 45, 80, 60);
        g.fillOval(160, 65, 80, 40);

        g.fillOval(450, 90, 70, 35);
        g.fillOval(480, 70, 70, 55);
    }

    // Three railway tracks
    void drawRoad(Graphics2D g) {

        int[] x = {270, 630, 850, 50};
        int[] y = {0, 0, 650, 650};

        // Railway area
        g.setColor(new Color(65, 65, 85));
        g.fillPolygon(x, y, 4);

        // Outer borders
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(5));

        g.drawLine(270, 0, 50, 650);
        g.drawLine(630, 0, 850, 650);

        // Lane dividers
        for (int i = 1; i <= 2; i++) {

            int topX = 270 + i * 120;
            int bottomX = 50 + i * 266;

            for (int j = -1; j < 8; j++) {

                int yy = j * 100 + roadMove;

                if (yy >= 0 && yy <= 650) {

                    int bx = topX +
                        (bottomX - topX) * yy / 650;

                    g.setColor(Color.YELLOW);
                    g.fillRoundRect(bx - 3, yy, 6, 45, 5, 5);
                }
            }
        }

        // Railway sleepers
        g.setColor(new Color(150, 95, 55));

        for (int j = -1; j < 8; j++) {

            int yy = j * 100 + roadMove;

            if (yy >= 0 && yy <= 650) {

                g.fillRect(100, yy, 700, 8);
            }
        }
    }

    // Frog character
    void drawFrog(Graphics2D g) {

        int x = getLaneX(lane, playerY);
        int y = playerY - getJumpHeight();

        // Shadow
        g.setColor(new Color(0, 0, 0, 70));
        g.fillOval(x - 45, playerY + 20, 90, 20);

        // Body
        g.setColor(new Color(40, 210, 80));

        if (slideTicks > 0) {
            g.fillOval(x - 45, y + 10, 90, 40);
        } else {
            g.fillOval(x - 38, y, 76, 75);
        }

        // Head
        g.fillOval(x - 43, y - 30, 86, 65);

        // Eyes
        g.setColor(new Color(30, 160, 50));
        g.fillOval(x - 35, y - 48, 30, 35);
        g.fillOval(x + 5, y - 48, 30, 35);

        g.setColor(Color.WHITE);
        g.fillOval(x - 29, y - 42, 20, 24);
        g.fillOval(x + 11, y - 42, 20, 24);

        // Pupils
        g.setColor(Color.BLACK);
        g.fillOval(x - 23, y - 34, 10, 13);
        g.fillOval(x + 17, y - 34, 10, 13);

        // Smile
        g.setStroke(new BasicStroke(3));
        g.drawArc(x - 18, y - 8, 36, 20, 190, 160);

        // Cheeks
        g.setColor(Color.PINK);
        g.fillOval(x - 38, y - 5, 15, 10);
        g.fillOval(x + 23, y - 5, 15, 10);

        // Animated legs
        g.setColor(new Color(30, 180, 60));

        int movement =
            (animationFrame / 3) % 2 == 0 ? 10 : -10;

        if (slideTicks > 0) {

            g.fillOval(x - 45, y + 30, 35, 18);
            g.fillOval(x + 10, y + 30, 35, 18);

        } else {

            g.fillOval(x - 40 + movement, y + 58, 30, 20);
            g.fillOval(x + 10 - movement, y + 58, 30, 20);
        }
    }

    // Draw obstacles
    void drawObstacles(Graphics2D g) {

        for (Obstacle ob : obstacles) {

            int x = getLaneX(ob.lane, ob.y);

            if (ob.type == TRAIN) {

                // Train body
                g.setColor(obstacleColors[ob.lane]);
                g.fillRoundRect(
                    x - 55, ob.y, 110, 155, 20, 20
                );

                // Front window
                g.setColor(Color.CYAN);
                g.fillRoundRect(
                    x - 38, ob.y + 20, 76, 55, 12, 12
                );

                // Windows
                g.setColor(Color.WHITE);
                g.fillRect(x - 28, ob.y + 30, 22, 35);
                g.fillRect(x + 6, ob.y + 30, 22, 35);

                // Lights
                g.setColor(Color.YELLOW);
                g.fillOval(x - 42, ob.y + 125, 18, 18);
                g.fillOval(x + 24, ob.y + 125, 18, 18);

                // Wheels
                g.setColor(Color.BLACK);
                g.fillOval(x - 48, ob.y + 140, 25, 25);
                g.fillOval(x + 23, ob.y + 140, 25, 25);
            }

            else if (ob.type == HURDLE) {

                // Jumpable barrier
                g.setColor(new Color(150, 60, 220));
                g.fillRoundRect(
                    x - 38, ob.y, 76, 50, 12, 12
                );

                g.setColor(Color.YELLOW);
                g.setStroke(new BasicStroke(5));
                g.drawRoundRect(
                    x - 38, ob.y, 76, 50, 12, 12
                );

                g.setColor(Color.WHITE);
                g.setFont(new Font("Arial", Font.BOLD, 20));
                g.drawString("!", x - 5, ob.y + 33);
            }

            else {

                // Slide-under barrier
                g.setColor(Color.ORANGE);
                g.fillRoundRect(
                    x - 50, ob.y, 100, 30, 10, 10
                );

                g.setColor(Color.WHITE);
                g.setStroke(new BasicStroke(4));
                g.drawLine(
                    x - 40, ob.y + 15,
                    x + 40, ob.y + 15
                );
            }
        }
    }

    // Draw collectible coins
    void drawCoins(Graphics2D g) {

        for (Coin c : coinList) {

            int x = getLaneX(c.lane, c.y);

            g.setColor(new Color(210, 130, 0));
            g.fillOval(x - 18, c.y - 18, 36, 36);

            g.setColor(Color.YELLOW);
            g.fillOval(x - 14, c.y - 14, 28, 28);

            g.setColor(new Color(180, 100, 0));
            g.setFont(new Font("Arial", Font.BOLD, 18));
            g.drawString("$", x - 5, c.y + 6);
        }
    }

    // Score display
    void drawScore(Graphics2D g) {

        g.setFont(new Font("Arial", Font.BOLD, 23));

        g.setColor(Color.WHITE);
        g.drawString("SCORE: " + score, 25, 40);
        g.drawString("COINS: " + coins, 25, 75);

        g.setColor(Color.YELLOW);
        g.drawString("FROG SURFER", 365, 40);

        g.setFont(new Font("Arial", Font.BOLD, 15));
        g.setColor(Color.WHITE);
        g.drawString("P = PAUSE", 760, 40);
    }

    // Start screen
    void drawStartScreen(Graphics2D g) {

        g.setColor(new Color(0, 0, 0, 180));
        g.fillRoundRect(180, 170, 540, 310, 30, 30);

        g.setFont(new Font("Arial", Font.BOLD, 48));
        g.setColor(Color.GREEN);
        g.drawString("FROG SURFER", 285, 245);

        g.setFont(new Font("Arial", Font.BOLD, 25));
        g.setColor(Color.WHITE);
        g.drawString("Welcome to the Jungle!", 295, 300);

        g.setColor(Color.YELLOW);
        g.drawString("Press ENTER to Start", 310, 360);

        g.setFont(new Font("Arial", Font.PLAIN, 17));
        g.setColor(Color.WHITE);
        g.drawString("Arrow Keys: Move | SPACE: Jump", 290, 410);
        g.drawString("DOWN: Slide | P: Pause", 330, 440);
    }

    // Pause screen
    void drawPauseScreen(Graphics2D g) {

        g.setColor(new Color(0, 0, 0, 180));
        g.fillRoundRect(270, 230, 360, 180, 25, 25);

        g.setFont(new Font("Arial", Font.BOLD, 45));
        g.setColor(Color.YELLOW);
        g.drawString("PAUSED", 360, 300);

        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.setColor(Color.WHITE);
        g.drawString("Press P to Continue", 340, 350);
    }

    // Game over screen
    void drawGameOver(Graphics2D g) {

        g.setColor(new Color(0, 0, 0, 190));
        g.fillRoundRect(210, 190, 480, 270, 30, 30);

        g.setFont(new Font("Arial", Font.BOLD, 43));
        g.setColor(Color.RED);
        g.drawString("GAME OVER!", 315, 265);

        g.setFont(new Font("Arial", Font.BOLD, 24));
        g.setColor(Color.WHITE);

        g.drawString("Final Score: " + score, 345, 320);
        g.drawString("Coins Collected: " + coins, 320, 360);

        g.setColor(Color.YELLOW);
        g.drawString("Press ENTER to Restart", 305, 410);
    }

    // Main method
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            JFrame frame = new JFrame("Frog Surfer - Endless Runner");

            Main game = new Main();

            frame.add(game);

            frame.pack();

            frame.setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE
            );

            frame.setLocationRelativeTo(null);
            frame.setResizable(false);
            frame.setVisible(true);

            game.requestFocusInWindow();
        });
    }
}
