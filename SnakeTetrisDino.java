import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import javax.swing.Timer;

public class SnakeTetrisDino extends JPanel implements ActionListener, KeyListener {
    // Constantes del juego
    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;
    private static final int UNIT_SIZE = 20;
    private static final int GAME_UNITS = (WIDTH * HEIGHT) / (UNIT_SIZE * UNIT_SIZE);
    private static final int DELAY = 100;
    
    // Elementos de Snake
    private final int[] snakeX = new int[GAME_UNITS];
    private final int[] snakeY = new int[GAME_UNITS];
    private int snakeLength = 3;
    private char direction = 'R';
    private char nextDirection = 'R';
    private boolean moving = false;
    private int snakeFoodX, snakeFoodY;
    private boolean snakeFoodActive = false;
    
    // Elementos de Tetris
    private int[][] tetrisGrid;
    private TetrisBlock currentBlock;
    private int tetrisScore = 0;
    private boolean tetrisActive = false;
    private int tetrisTimer = 0;
    
    // Elementos de Dino
    private int dinoX = 50;
    private int dinoY = HEIGHT - 100;
    private int dinoJumpVelocity = 0;
    private boolean isJumping = false;
    private ArrayList<Obstacle> obstacles;
    private int dinoScore = 0;
    
    // Estado del juego
    private boolean gameRunning = false;
    private boolean gameOver = false;
    private boolean showMenu = true;
    private int totalScore = 0;
    private Timer timer;
    private Random random;
    
    // Botones del menú
    private JButton startButton;
    private JButton restartButton;
    private JButton exitButton;
    
    // Bloques de Tetris
    private class TetrisBlock {
        int[][] shape;
        int x, y;
        Color color;
        
        TetrisBlock(int[][] shape, Color color) {
            this.shape = shape;
            this.color = color;
            this.x = WIDTH / UNIT_SIZE / 2 - shape[0].length / 2;
            this.y = 0;
        }
    }
    
    // Obstáculos del Dino
    private class Obstacle {
        int x, y, width, height;
        Color color;
        
        Obstacle(int x, int y, int width, int height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.color = Color.GRAY;
        }
    }
    
    // Formas de los bloques de Tetris
    private final int[][][] TETRIS_SHAPES = {
        {{1, 1, 1, 1}}, // I
        {{1, 1}, {1, 1}}, // O
        {{1, 1, 1}, {0, 1, 0}}, // T
        {{1, 1, 1}, {1, 0, 0}}, // L
        {{1, 1, 1}, {0, 0, 1}}, // J
        {{0, 1, 1}, {1, 1, 0}}, // S
        {{1, 1, 0}, {0, 1, 1}}  // Z
    };
    
    private final Color[] TETRIS_COLORS = {
        Color.CYAN, Color.YELLOW, Color.MAGENTA, 
        Color.ORANGE, Color.BLUE, Color.GREEN, Color.RED
    };
    
    public SnakeTetrisDino() {
        this.setPreferredSize(new Dimension(WIDTH, HEIGHT));
        this.setBackground(Color.BLACK);
        this.setFocusable(true);
        this.setLayout(null); // Usar layout absoluto para los botones
        this.addKeyListener(this);
        
        tetrisGrid = new int[HEIGHT / UNIT_SIZE][WIDTH / UNIT_SIZE];
        obstacles = new ArrayList<>();
        random = new Random();
        
        createMenuButtons();
        showMainMenu();
    }
    
    private void createMenuButtons() {
        // Botón Iniciar
        startButton = new JButton("INICIAR JUEGO");
        styleButton(startButton);
        startButton.setBounds(WIDTH/2 - 100, HEIGHT/2 - 50, 200, 50);
        startButton.addActionListener(e -> startGame());
        
        // Botón Reiniciar
        restartButton = new JButton("REINICIAR JUEGO");
        styleButton(restartButton);
        restartButton.setBounds(WIDTH/2 - 100, HEIGHT/2 + 20, 200, 50);
        restartButton.addActionListener(e -> startGame());
        
        // Botón Salir
        exitButton = new JButton("SALIR");
        styleButton(exitButton);
        exitButton.setBounds(WIDTH/2 - 100, HEIGHT/2 + 90, 200, 50);
        exitButton.addActionListener(e -> System.exit(0));
        
        this.add(startButton);
        this.add(restartButton);
        this.add(exitButton);
    }
    
    private void styleButton(JButton button) {
        button.setFont(new Font("Arial", Font.BOLD, 18));
        button.setBackground(new Color(70, 130, 180));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createRaisedBevelBorder());
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Efecto hover
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                button.setBackground(new Color(100, 149, 237));
            }
            public void mouseExited(MouseEvent evt) {
                button.setBackground(new Color(70, 130, 180));
            }
        });
    }
    
    public void showMainMenu() {
        showMenu = true;
        gameRunning = false;
        gameOver = false;
        
        startButton.setVisible(true);
        restartButton.setVisible(false);
        exitButton.setVisible(true);
        
        if (timer != null) {
            timer.stop();
        }
        repaint();
    }
    
    public void showGameOverMenu() {
        showMenu = true;
        gameRunning = false;
        gameOver = true;
        
        startButton.setVisible(false);
        restartButton.setVisible(true);
        exitButton.setVisible(true);
        
        if (timer != null) {
            timer.stop();
        }
        repaint();
    }
    
    public void startGame() {
        // Ocultar menú
        showMenu = false;
        gameRunning = true;
        gameOver = false;
        
        startButton.setVisible(false);
        restartButton.setVisible(false);
        exitButton.setVisible(false);
        
        // Reinicializar snake
        for (int i = 0; i < snakeLength; i++) {
            snakeX[i] = 100 - i * UNIT_SIZE;
            snakeY[i] = 100;
        }
        
        // Generar primera comida para la serpiente
        spawnSnakeFood();
        
        // Reinicializar tetris
        tetrisGrid = new int[HEIGHT / UNIT_SIZE][WIDTH / UNIT_SIZE];
        spawnTetrisBlock();
        
        // Reinicializar dino
        dinoY = HEIGHT - 100;
        obstacles.clear();
        
        totalScore = 0;
        snakeLength = 3;
        tetrisScore = 0;
        dinoScore = 0;
        direction = 'R';
        nextDirection = 'R';
        
        if (timer != null) {
            timer.stop();
        }
        timer = new Timer(DELAY, this);
        timer.start();
        
        this.requestFocus(); // Asegurar que el panel tenga el foco para los eventos de teclado
    }
    
    public void spawnSnakeFood() {
        boolean onSnake;
        do {
            onSnake = false;
            snakeFoodX = random.nextInt(WIDTH / UNIT_SIZE) * UNIT_SIZE;
            snakeFoodY = random.nextInt(HEIGHT / UNIT_SIZE) * UNIT_SIZE;
            
            // Verificar que no aparezca sobre la serpiente
            for (int i = 0; i < snakeLength; i++) {
                if (snakeX[i] == snakeFoodX && snakeY[i] == snakeFoodY) {
                    onSnake = true;
                    break;
                }
            }
            
            // Verificar que no aparezca en área del tetris
            if (snakeFoodY < 200) { // Zona superior para tetris
                onSnake = true;
            }
        } while (onSnake);
        
        snakeFoodActive = true;
    }
    
    public void spawnTetrisBlock() {
        int shapeIndex = random.nextInt(TETRIS_SHAPES.length);
        currentBlock = new TetrisBlock(TETRIS_SHAPES[shapeIndex], TETRIS_COLORS[shapeIndex]);
        tetrisActive = true;
    }
    
    public void spawnObstacle() {
        int obstacleType = random.nextInt(2);
        
        if (obstacleType == 0) {
            // Cactus pequeño
            obstacles.add(new Obstacle(WIDTH, HEIGHT - 80, 20, 40));
        } else {
            // Cactus grande
            obstacles.add(new Obstacle(WIDTH, HEIGHT - 100, 20, 60));
        }
    }
    
    public void moveSnake() {
        // Actualizar dirección
        direction = nextDirection;
        
        // Mover cuerpo
        for (int i = snakeLength; i > 0; i--) {
            snakeX[i] = snakeX[i - 1];
            snakeY[i] = snakeY[i - 1];
        }
        
        // Mover cabeza
        switch (direction) {
            case 'U': snakeY[0] -= UNIT_SIZE; break;
            case 'D': snakeY[0] += UNIT_SIZE; break;
            case 'L': snakeX[0] -= UNIT_SIZE; break;
            case 'R': snakeX[0] += UNIT_SIZE; break;
        }
        
        // Verificar si come comida
        if (snakeX[0] == snakeFoodX && snakeY[0] == snakeFoodY) {
            snakeLength++;
            totalScore += 10;
            spawnSnakeFood();
        }
        
        // Verificar colisiones con bordes
        if (snakeX[0] < 0 || snakeX[0] >= WIDTH || snakeY[0] < 0 || snakeY[0] >= HEIGHT) {
            showGameOverMenu();
        }
        
        // Verificar colisión consigo misma
        for (int i = snakeLength; i > 0; i--) {
            if (snakeX[0] == snakeX[i] && snakeY[0] == snakeY[i]) {
                showGameOverMenu();
            }
        }
    }
    
    public void moveTetrisBlock() {
        if (!tetrisActive) return;
        
        tetrisTimer++;
        if (tetrisTimer >= 10) {
            currentBlock.y++;
            tetrisTimer = 0;
            
            // Verificar colisión
            if (checkTetrisCollision()) {
                placeTetrisBlock();
                checkTetrisLines();
                spawnTetrisBlock();
                
                // Verificar game over en tetris
                if (checkTetrisGameOver()) {
                    showGameOverMenu();
                }
            }
        }
    }
    
    public void moveTetrisBlockLeft() {
        if (!tetrisActive) return;
        
        currentBlock.x--;
        if (checkTetrisCollision() || currentBlock.x < 0) {
            currentBlock.x++;
        }
    }
    
    public void moveTetrisBlockRight() {
        if (!tetrisActive) return;
        
        currentBlock.x++;
        int rightBound = WIDTH / UNIT_SIZE - currentBlock.shape[0].length;
        if (checkTetrisCollision() || currentBlock.x > rightBound) {
            currentBlock.x--;
        }
    }
    
    public void moveTetrisBlockDown() {
        if (!tetrisActive) return;
        
        currentBlock.y++;
        if (checkTetrisCollision()) {
            currentBlock.y--;
            placeTetrisBlock();
            checkTetrisLines();
            spawnTetrisBlock();
            
            if (checkTetrisGameOver()) {
                showGameOverMenu();
            }
        }
    }
    
    public boolean checkTetrisCollision() {
        for (int i = 0; i < currentBlock.shape.length; i++) {
            for (int j = 0; j < currentBlock.shape[i].length; j++) {
                if (currentBlock.shape[i][j] != 0) {
                    int newY = currentBlock.y + i;
                    int newX = currentBlock.x + j;
                    
                    // Verificar límites
                    if (newX < 0 || newX >= WIDTH / UNIT_SIZE || newY >= HEIGHT / UNIT_SIZE) {
                        return true;
                    }
                    
                    // Verificar colisión con bloques existentes
                    if (newY >= 0 && tetrisGrid[newY][newX] != 0) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
    
    public void placeTetrisBlock() {
        for (int i = 0; i < currentBlock.shape.length; i++) {
            for (int j = 0; j < currentBlock.shape[i].length; j++) {
                if (currentBlock.shape[i][j] != 0) {
                    int gridY = currentBlock.y + i;
                    int gridX = currentBlock.x + j;
                    
                    if (gridY >= 0 && gridY < HEIGHT / UNIT_SIZE && 
                        gridX >= 0 && gridX < WIDTH / UNIT_SIZE) {
                        tetrisGrid[gridY][gridX] = 1;
                    }
                }
            }
        }
    }
    
    public void checkTetrisLines() {
        int linesCleared = 0;
        for (int i = HEIGHT / UNIT_SIZE - 1; i >= 0; i--) {
            boolean lineComplete = true;
            for (int j = 0; j < WIDTH / UNIT_SIZE; j++) {
                if (tetrisGrid[i][j] == 0) {
                    lineComplete = false;
                    break;
                }
            }
            
            if (lineComplete) {
                // Eliminar línea
                for (int k = i; k > 0; k--) {
                    System.arraycopy(tetrisGrid[k - 1], 0, tetrisGrid[k], 0, WIDTH / UNIT_SIZE);
                }
                Arrays.fill(tetrisGrid[0], 0);
                
                linesCleared++;
                i++; // Revisar la misma línea de nuevo
            }
        }
        
        // Calcular puntuación
        if (linesCleared > 0) {
            int score = 0;
            switch (linesCleared) {
                case 1: score = 100; break;
                case 2: score = 300; break;
                case 3: score = 500; break;
                case 4: score = 800; break;
            }
            tetrisScore += score;
            totalScore += score;
        }
    }
    
    public boolean checkTetrisGameOver() {
        for (int j = 0; j < WIDTH / UNIT_SIZE; j++) {
            if (tetrisGrid[0][j] != 0) {
                return true;
            }
        }
        return false;
    }
    
    public void moveDino() {
        // Gravedad para el dino
        if (isJumping) {
            dinoY -= dinoJumpVelocity;
            dinoJumpVelocity -= 1;
            
            if (dinoY >= HEIGHT - 100) {
                dinoY = HEIGHT - 100;
                isJumping = false;
                dinoJumpVelocity = 0;
            }
        }
        
        // Mover obstáculos
        Iterator<Obstacle> iterator = obstacles.iterator();
        while (iterator.hasNext()) {
            Obstacle obstacle = iterator.next();
            obstacle.x -= 5;
            
            // Verificar colisión
            if (obstacle.x + obstacle.width >= dinoX && 
                obstacle.x <= dinoX + 30 && 
                obstacle.y + obstacle.height >= dinoY && 
                obstacle.y <= dinoY + 50) {
                showGameOverMenu();
            }
            
            // Eliminar obstáculos que salen de pantalla
            if (obstacle.x + obstacle.width < 0) {
                iterator.remove();
                dinoScore += 10;
                totalScore += 10;
            }
        }
        
        // Generar nuevos obstáculos
        if (Math.random() < 0.02) {
            spawnObstacle();
        }
    }
    
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }
    
    public void draw(Graphics g) {
        if (gameRunning) {
            drawGame(g);
        } else if (showMenu) {
            drawMenu(g);
        }
    }
    
    public void drawGame(Graphics g) {
        // Dibujar comida de la serpiente
        if (snakeFoodActive) {
            g.setColor(Color.RED);
            g.fillOval(snakeFoodX, snakeFoodY, UNIT_SIZE, UNIT_SIZE);
        }
        
        // Dibujar snake
        g.setColor(Color.GREEN);
        for (int i = 0; i < snakeLength; i++) {
            // Cabeza de color diferente
            if (i == 0) {
                g.setColor(new Color(0, 200, 0));
            } else {
                g.setColor(Color.GREEN);
            }
            g.fillRect(snakeX[i], snakeY[i], UNIT_SIZE, UNIT_SIZE);
            
            // Bordes para mejor visibilidad
            g.setColor(Color.BLACK);
            g.drawRect(snakeX[i], snakeY[i], UNIT_SIZE, UNIT_SIZE);
        }
        
        // Dibujar tetris
        for (int i = 0; i < HEIGHT / UNIT_SIZE; i++) {
            for (int j = 0; j < WIDTH / UNIT_SIZE; j++) {
                if (tetrisGrid[i][j] != 0) {
                    g.setColor(Color.BLUE);
                    g.fillRect(j * UNIT_SIZE, i * UNIT_SIZE, UNIT_SIZE, UNIT_SIZE);
                    g.setColor(Color.WHITE);
                    g.drawRect(j * UNIT_SIZE, i * UNIT_SIZE, UNIT_SIZE, UNIT_SIZE);
                }
            }
        }
        
        // Dibujar bloque actual de tetris
        if (tetrisActive && currentBlock != null) {
            g.setColor(currentBlock.color);
            for (int i = 0; i < currentBlock.shape.length; i++) {
                for (int j = 0; j < currentBlock.shape[i].length; j++) {
                    if (currentBlock.shape[i][j] != 0) {
                        g.fillRect((currentBlock.x + j) * UNIT_SIZE, 
                                  (currentBlock.y + i) * UNIT_SIZE, 
                                  UNIT_SIZE, UNIT_SIZE);
                        g.setColor(Color.BLACK);
                        g.drawRect((currentBlock.x + j) * UNIT_SIZE, 
                                  (currentBlock.y + i) * UNIT_SIZE, 
                                  UNIT_SIZE, UNIT_SIZE);
                        g.setColor(currentBlock.color);
                    }
                }
            }
        }
        
        // Dibujar dino
        g.setColor(Color.ORANGE);
        g.fillRect(dinoX, dinoY, 30, 50);
        g.setColor(Color.BLACK);
        g.drawRect(dinoX, dinoY, 30, 50);
        
        // Dibujar obstáculos
        for (Obstacle obstacle : obstacles) {
            g.setColor(obstacle.color);
            g.fillRect(obstacle.x, obstacle.y, obstacle.width, obstacle.height);
            g.setColor(Color.BLACK);
            g.drawRect(obstacle.x, obstacle.y, obstacle.width, obstacle.height);
        }
        
        // Dibujar puntuación
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("Puntuación Total: " + totalScore, 10, 20);
        g.drawString("Snake Length: " + snakeLength, 10, 45);
        g.drawString("Tetris Score: " + tetrisScore, 10, 70);
        g.drawString("Dino Score: " + dinoScore, 10, 95);
        
        // Dibujar controles
        g.setFont(new Font("Arial", Font.PLAIN, 12));
        g.drawString("Controles:", 10, HEIGHT - 80);
        g.drawString("Snake: Flechas", 10, HEIGHT - 60);
        g.drawString("Tetris: A/D (Izq/Der), S (Bajar), W (Rotar)", 10, HEIGHT - 40);
        g.drawString("Dino: ESPACIO (Saltar)", 10, HEIGHT - 20);
    }
    
    public void drawMenu(Graphics g) {
        // Fondo del menú
        GradientPaint gradient = new GradientPaint(0, 0, new Color(30, 30, 70), 0, HEIGHT, new Color(10, 10, 30));
        Graphics2D g2d = (Graphics2D) g;
        g2d.setPaint(gradient);
        g2d.fillRect(0, 0, WIDTH, HEIGHT);
        
        // Título
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 60));
        g2d.drawString("TRIPLE JUEGO", WIDTH/2 - 220, HEIGHT/2 - 150);
        
        // Subtítulo
        g2d.setFont(new Font("Arial", Font.BOLD, 30));
        g2d.drawString("Snake + Tetris + Dino", WIDTH/2 - 180, HEIGHT/2 - 100);
        
        if (gameOver) {
            // Mensaje de Game Over
            g2d.setColor(Color.RED);
            g2d.setFont(new Font("Arial", Font.BOLD, 50));
            g2d.drawString("GAME OVER", WIDTH/2 - 150, HEIGHT/2 - 200);
            
            // Puntuación final
            g2d.setColor(Color.YELLOW);
            g2d.setFont(new Font("Arial", Font.BOLD, 30));
            g2d.drawString("Puntuación Final: " + totalScore, WIDTH/2 - 150, HEIGHT/2 - 150);
        }
        
        // Instrucciones
        g2d.setColor(Color.LIGHT_GRAY);
        g2d.setFont(new Font("Arial", Font.PLAIN, 16));
        g2d.drawString("Presiona ESC para volver al menú durante el juego", WIDTH/2 - 200, HEIGHT - 30);
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (gameRunning && !gameOver && !showMenu) {
            moveSnake();
            moveTetrisBlock();
            moveDino();
        }
        repaint();
    }
    
    @Override
    public void keyPressed(KeyEvent e) {
        if (gameRunning && !showMenu) {
            switch (e.getKeyCode()) {
                // Controles Snake
                case KeyEvent.VK_LEFT:
                    if (direction != 'R') {
                        nextDirection = 'L';
                        moving = true;
                    }
                    break;
                case KeyEvent.VK_RIGHT:
                    if (direction != 'L') {
                        nextDirection = 'R';
                        moving = true;
                    }
                    break;
                case KeyEvent.VK_UP:
                    if (direction != 'D') {
                        nextDirection = 'U';
                        moving = true;
                    }
                    break;
                case KeyEvent.VK_DOWN:
                    if (direction != 'U') {
                        nextDirection = 'D';
                        moving = true;
                    }
                    break;
                    
                // Controles Tetris
                case KeyEvent.VK_A:
                    moveTetrisBlockLeft();
                    break;
                case KeyEvent.VK_D:
                    moveTetrisBlockRight();
                    break;
                case KeyEvent.VK_S:
                    moveTetrisBlockDown();
                    break;
                case KeyEvent.VK_W:
                    rotateTetrisBlock();
                    break;
                    
                // Controles Dino
                case KeyEvent.VK_SPACE:
                    if (!isJumping) {
                        isJumping = true;
                        dinoJumpVelocity = 15;
                    }
                    break;
                    
                // Volver al menú
                case KeyEvent.VK_ESCAPE:
                    showMainMenu();
                    break;
            }
        } else if (showMenu) {
            // En el menú, ESPACIO inicia el juego
            if (e.getKeyCode() == KeyEvent.VK_SPACE) {
                startGame();
            }
        }
    }
    
    public void rotateTetrisBlock() {
        if (!tetrisActive) return;
        
        int[][] rotated = new int[currentBlock.shape[0].length][currentBlock.shape.length];
        
        for (int i = 0; i < currentBlock.shape.length; i++) {
            for (int j = 0; j < currentBlock.shape[i].length; j++) {
                rotated[j][currentBlock.shape.length - 1 - i] = currentBlock.shape[i][j];
            }
        }
        
        int[][] oldShape = currentBlock.shape;
        currentBlock.shape = rotated;
        
        // Si la rotación causa colisión, revertir
        if (checkTetrisCollision()) {
            currentBlock.shape = oldShape;
        }
    }
    
    @Override
    public void keyReleased(KeyEvent e) {}
    
    @Override
    public void keyTyped(KeyEvent e) {}
    
    public static void main(String[] args) {
        JFrame frame = new JFrame("Snake + Tetris + Dino");
        SnakeTetrisDino game = new SnakeTetrisDino();
        frame.add(game);
        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
