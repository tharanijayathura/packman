import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import javax.swing.*;

public class PacMan extends JPanel implements ActionListener, KeyListener {
    class Block {
        int x;
        int y;
        int width;
        int height;
        Image image;
        int startX;
        int startY;
        boolean isPowerPellet;

        Block(Image image, int x, int y, int width, int height) {
            this.image = image;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.startX = x;
            this.startY = y;
            this.isPowerPellet = false;
        }
    }

    class Ghost extends Block {
        int dx;
        int dy;
        Image normalImage;
        Image scaredImage;
        boolean isScared;
        char ghostType;

        Ghost(Image normalImage, Image scaredImage, int x, int y, char type) {
            super(normalImage, x, y, 32, 32);
            this.normalImage = normalImage;
            this.scaredImage = scaredImage;
            this.dx = 0;
            this.dy = 0;
            this.isScared = false;
            this.ghostType = type;
        }
    }

    private int rowCount = 21;
    private int columnCount = 19;
    private int tileSize = 32;
    private int boardWidth = columnCount * tileSize;
    private int boardHeight = rowCount * tileSize;

    private Image wallImage;
    private Image blueGhostImage;
    private Image orangeGhostImage;
    private Image pinkGhostImage;
    private Image redGhostImage;
    private Image scaredGhostImage;
    private Image powerFoodImage;
    private Image cherryImage;

    private Image pacmanUpImage;
    private Image pacmanDownImage;
    private Image pacmanLeftImage;
    private Image pacmanRightImage;

    private String[] tileMap = {
        "XXXXXXXXXXXXXXXXXXX",
        "X        X        X",
        "X XX XXX X XXX XX X",
        "X                 X",
        "X XX X XXXXX X XX X",
        "X    X       X    X",
        "XXXX XXXX XXXX XXXX",
        "OOOX X       X XOOO",
        "XXXX X XXrXX X XXXX",
        "O       bpo       O",
        "XXXX X XXXXX X XXXX",
        "OOOX X       X XOOO",
        "XXXX X XXXXX X XXXX",
        "X        X        X",
        "X XX XXX X XXX XX X",
        "X  X     P     X  X",
        "XX X X XXXXX X X XX",
        "X    X   X   X    X",
        "X XXXXXX X XXXXXX X",
        "X                 X",
        "XXXXXXXXXXXXXXXXXXX"
    };

    private HashSet<Block> walls;
    private HashSet<Block> foods;
    private HashSet<Block> powerPellets;
    private ArrayList<Ghost> ghosts;
    private Block pacman;

    private int pacmanDx = 0;
    private int pacmanDy = 0;
    private int score = 0;
    private int lives = 3;
    private boolean gameOver = false;
    private boolean gameWon = false;
    private int scaredTimer = 0;
    private int animationCounter = 0;

    private javax.swing.Timer gameTimer;

    PacMan() {
        setPreferredSize(new Dimension(boardWidth, boardHeight));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);

        // Load images
        try {
            wallImage = new ImageIcon("images/wall.png").getImage();
            blueGhostImage = new ImageIcon("images/blueGhost.png").getImage();
            orangeGhostImage = new ImageIcon("images/orangeGhost.png").getImage();
            pinkGhostImage = new ImageIcon("images/pinkGhost.png").getImage();
            redGhostImage = new ImageIcon("images/redGhost.png").getImage();
            scaredGhostImage = new ImageIcon("images/scaredGhost.png").getImage();
            powerFoodImage = new ImageIcon("images/powerFood.png").getImage();
            cherryImage = new ImageIcon("images/cherry.png").getImage();

            pacmanUpImage = new ImageIcon("images/pacmanUp.png").getImage();
            pacmanDownImage = new ImageIcon("images/pacmanDown.png").getImage();
            pacmanLeftImage = new ImageIcon("images/pacmanLeft.png").getImage();
            pacmanRightImage = new ImageIcon("images/pacmanRight.png").getImage();
        } catch (Exception e) {
            System.err.println("Error loading images: " + e.getMessage());
        }

        loadMap();

        gameTimer = new javax.swing.Timer(100, this);
        gameTimer.start();
    }

    public void loadMap() {
        walls = new HashSet<>();
        foods = new HashSet<>();
        powerPellets = new HashSet<>();
        ghosts = new ArrayList<>();

        for (int r = 0; r < rowCount; r++) {
            for (int c = 0; c < columnCount; c++) {
                String row = tileMap[r];
                char tileMapChar = row.charAt(c);
                int x = c * tileSize;
                int y = r * tileSize;

                switch (tileMapChar) {
                    case 'X':
                        walls.add(new Block(wallImage, x, y, tileSize, tileSize));
                        break;
                    case 'O':
                        Block powerPellet = new Block(powerFoodImage, x, y, tileSize, tileSize);
                        powerPellet.isPowerPellet = true;
                        powerPellets.add(powerPellet);
                        break;
                    case 'P':
                        pacman = new Block(pacmanRightImage, x, y, tileSize, tileSize);
                        break;
                    case 'r':
                        ghosts.add(new Ghost(redGhostImage, scaredGhostImage, x, y, 'r'));
                        break;
                    case 'b':
                        ghosts.add(new Ghost(blueGhostImage, scaredGhostImage, x, y, 'b'));
                        break;
                    case 'p':
                        ghosts.add(new Ghost(pinkGhostImage, scaredGhostImage, x, y, 'p'));
                        break;
                    case 'o':
                        ghosts.add(new Ghost(orangeGhostImage, scaredGhostImage, x, y, 'o'));
                        break;
                    case ' ':
                        // Empty space - add food
                        Block food = new Block(cherryImage, x, y, tileSize / 2, tileSize / 2);
                        foods.add(food);
                        break;
                }
            }
        }

        // Initialize ghost directions
        for (Ghost ghost : ghosts) {
            ghost.dx = -1;
            ghost.dy = 0;
        }
    }

    private boolean checkWallCollision(int x, int y) {
        Rectangle testRect = new Rectangle(x, y, tileSize, tileSize);
        for (Block wall : walls) {
            if (testRect.intersects(new Rectangle(wall.x, wall.y, wall.width, wall.height))) {
                return true;
            }
        }
        return false;
    }

    private void movePacman() {
        if (pacman == null || gameOver || gameWon) return;

        int newX = pacman.x + pacmanDx;
        int newY = pacman.y + pacmanDy;

        // Wrap around screen edges
        if (newX < 0) newX = boardWidth - tileSize;
        if (newX >= boardWidth) newX = 0;
        if (newY < 0) newY = boardHeight - tileSize;
        if (newY >= boardHeight) newY = 0;

        // Check wall collision
        if (!checkWallCollision(newX, newY)) {
            pacman.x = newX;
            pacman.y = newY;
        } else {
            pacmanDx = 0;
            pacmanDy = 0;
        }

        // Check food collection
        Rectangle pacmanRect = new Rectangle(pacman.x, pacman.y, tileSize, tileSize);
        Iterator<Block> foodIter = foods.iterator();
        while (foodIter.hasNext()) {
            Block food = foodIter.next();
            Rectangle foodRect = new Rectangle(food.x, food.y, food.width, food.height);
            if (pacmanRect.intersects(foodRect)) {
                foodIter.remove();
                score += 10;
            }
        }

        // Check power pellet collection
        Iterator<Block> pelletIter = powerPellets.iterator();
        while (pelletIter.hasNext()) {
            Block pellet = pelletIter.next();
            Rectangle pelletRect = new Rectangle(pellet.x, pellet.y, pellet.width, pellet.height);
            if (pacmanRect.intersects(pelletRect)) {
                pelletIter.remove();
                score += 50;
                scaredTimer = 300; // 30 seconds at 100ms intervals
                for (Ghost ghost : ghosts) {
                    ghost.isScared = true;
                }
            }
        }

        // Check win condition
        if (foods.isEmpty() && powerPellets.isEmpty()) {
            gameWon = true;
        }
    }

    private void moveGhosts() {
        if (gameOver || gameWon) return;

        for (Ghost ghost : ghosts) {
            int newX = ghost.x + ghost.dx;
            int newY = ghost.y + ghost.dy;

            // Wrap around screen edges
            if (newX < 0) newX = boardWidth - tileSize;
            if (newX >= boardWidth) newX = 0;
            if (newY < 0) newY = boardHeight - tileSize;
            if (newY >= boardHeight) newY = 0;

            // Simple AI: try to move towards pacman when not scared, away when scared
            if (Math.random() < 0.1 || checkWallCollision(newX, newY)) {
                ArrayList<int[]> directions = new ArrayList<>();
                directions.add(new int[]{-1, 0}); // left
                directions.add(new int[]{1, 0});  // right
                directions.add(new int[]{0, -1}); // up
                directions.add(new int[]{0, 1});  // down

                Collections.shuffle(directions);

                for (int[] dir : directions) {
                    int testX = ghost.x + dir[0] * tileSize;
                    int testY = ghost.y + dir[1] * tileSize;

                    // Wrap around
                    if (testX < 0) testX = boardWidth - tileSize;
                    if (testX >= boardWidth) testX = 0;
                    if (testY < 0) testY = boardHeight - tileSize;
                    if (testY >= boardHeight) testY = 0;

                    if (!checkWallCollision(testX, testY)) {
                        ghost.dx = dir[0];
                        ghost.dy = dir[1];
                        break;
                    }
                }
            } else {
                if (!checkWallCollision(newX, newY)) {
                    ghost.x = newX;
                    ghost.y = newY;
                }
            }

            // Check collision with pacman
            Rectangle ghostRect = new Rectangle(ghost.x, ghost.y, tileSize, tileSize);
            Rectangle pacmanRect = new Rectangle(pacman.x, pacman.y, tileSize, tileSize);

            if (ghostRect.intersects(pacmanRect)) {
                if (ghost.isScared) {
                    // Eat ghost
                    ghost.x = ghost.startX;
                    ghost.y = ghost.startY;
                    ghost.isScared = false;
                    score += 200;
                } else {
                    // Pacman dies
                    lives--;
                    if (lives <= 0) {
                        gameOver = true;
                    } else {
                        // Reset positions
                        pacman.x = pacman.startX;
                        pacman.y = pacman.startY;
                        pacmanDx = 0;
                        pacmanDy = 0;
                        for (Ghost g : ghosts) {
                            g.x = g.startX;
                            g.y = g.startY;
                        }
                    }
                }
            }
        }

        // Update scared timer
        if (scaredTimer > 0) {
            scaredTimer--;
            if (scaredTimer == 0) {
                for (Ghost ghost : ghosts) {
                    ghost.isScared = false;
                }
            }
        }
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw walls
        for (Block wall : walls) {
            g2d.drawImage(wall.image, wall.x, wall.y, wall.width, wall.height, null);
        }

        // Draw foods
        for (Block food : foods) {
            g2d.drawImage(food.image, food.x + tileSize / 4, food.y + tileSize / 4, 
                         food.width, food.height, null);
        }

        // Draw power pellets
        for (Block pellet : powerPellets) {
            g2d.drawImage(pellet.image, pellet.x, pellet.y, pellet.width, pellet.height, null);
        }

        // Draw ghosts
        for (Ghost ghost : ghosts) {
            Image ghostImage = ghost.isScared ? ghost.scaredImage : ghost.normalImage;
            g2d.drawImage(ghostImage, ghost.x, ghost.y, ghost.width, ghost.height, null);
        }

        // Draw pacman
        if (pacman != null) {
            Image pacmanImage = pacmanRightImage;
            if (pacmanDx < 0) pacmanImage = pacmanLeftImage;
            else if (pacmanDx > 0) pacmanImage = pacmanRightImage;
            else if (pacmanDy < 0) pacmanImage = pacmanUpImage;
            else if (pacmanDy > 0) pacmanImage = pacmanDownImage;

            g2d.drawImage(pacmanImage, pacman.x, pacman.y, pacman.width, pacman.height, null);
        }

        // Draw UI
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 16));
        g2d.drawString("Score: " + score, 10, 20);
        g2d.drawString("Lives: " + lives, 10, 40);

        if (gameOver) {
            g2d.setColor(Color.RED);
            g2d.setFont(new Font("Arial", Font.BOLD, 32));
            String message = "GAME OVER!";
            int messageWidth = g2d.getFontMetrics().stringWidth(message);
            g2d.drawString(message, (boardWidth - messageWidth) / 2, boardHeight / 2);
        }

        if (gameWon) {
            g2d.setColor(Color.GREEN);
            g2d.setFont(new Font("Arial", Font.BOLD, 32));
            String message = "YOU WIN!";
            int messageWidth = g2d.getFontMetrics().stringWidth(message);
            g2d.drawString(message, (boardWidth - messageWidth) / 2, boardHeight / 2);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        animationCounter++;
        movePacman();
        moveGhosts();
        repaint();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        switch (key) {
            case KeyEvent.VK_LEFT:
            case KeyEvent.VK_A:
                pacmanDx = -tileSize / 4;
                pacmanDy = 0;
                break;
            case KeyEvent.VK_RIGHT:
            case KeyEvent.VK_D:
                pacmanDx = tileSize / 4;
                pacmanDy = 0;
                break;
            case KeyEvent.VK_UP:
            case KeyEvent.VK_W:
                pacmanDx = 0;
                pacmanDy = -tileSize / 4;
                break;
            case KeyEvent.VK_DOWN:
            case KeyEvent.VK_S:
                pacmanDx = 0;
                pacmanDy = tileSize / 4;
                break;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }
}

