import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;

public class RobotGameGUI extends JFrame {
    private static final int CELL_SIZE = 40; // Размер одной клетки в пикселях
    private RobotGameLogic logic; // Логика игры
    private GamePanel gamePanel; // Панель для отрисовки игры
    private javax.swing.Timer timer; // Таймер для управления шагами
    private BufferedImage robotImg, appleImg; // Изображения робота и яблока

    // Панель для отрисовки игры
    class GamePanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2d = (Graphics2D) g;
            int N = logic.getN();

            // Отрисовка поля зрения для каждого робота
            for (RobotGameLogic.Robot robot : logic.getRobots()) {
                // Закрашиваем клетки 5x5 вокруг робота светло-серым цветом
                int startX = Math.max(0, robot.x - 2);
                int endX = Math.min(N - 1, robot.x + 2);
                int startY = Math.max(0, robot.y - 2);
                int endY = Math.min(N - 1, robot.y + 2);

                g2d.setColor(new Color(200, 200, 200, 100)); // Светло-серый с прозрачностью
                for (int i = startX; i <= endX; i++) {
                    for (int j = startY; j <= endY; j++) {
                        g2d.fillRect(i * CELL_SIZE, j * CELL_SIZE, CELL_SIZE, CELL_SIZE);
                    }
                }
            }

            // Отрисовка сетки
            g.setColor(Color.LIGHT_GRAY);
            for (int i = 0; i <= N; i++) {
                g.drawLine(0, i * CELL_SIZE, N * CELL_SIZE, i * CELL_SIZE);
                g.drawLine(i * CELL_SIZE, 0, i * CELL_SIZE, N * CELL_SIZE);
            }

            // Отрисовка предметов
            for (RobotGameLogic.Item item : logic.getItems()) {
                if (!item.collected) {
                    if (appleImg != null) {
                        // Рисуем изображение яблока
                        g.drawImage(appleImg, item.x * CELL_SIZE, item.y * CELL_SIZE, CELL_SIZE, CELL_SIZE, null);
                        g.setColor(Color.BLACK);
                        g.drawString("L" + item.level, item.x * CELL_SIZE + 5, item.y * CELL_SIZE + 20);
                    } else {
                        // Если изображение не загружено, рисуем круг
                        g.setColor(Color.RED);
                        g.fillOval(item.x * CELL_SIZE + 5, item.y * CELL_SIZE + 5, CELL_SIZE - 10, CELL_SIZE - 10);
                        g.setColor(Color.BLACK);
                        g.drawString("L" + item.level, item.x * CELL_SIZE + 5, item.y * CELL_SIZE + 20);
                    }
                }
            }

            // Отрисовка роботов
            for (RobotGameLogic.Robot robot : logic.getRobots()) {
                if (robotImg != null) {
                    // Рисуем изображение робота
                    g.drawImage(robotImg, robot.x * CELL_SIZE, robot.y * CELL_SIZE, CELL_SIZE, CELL_SIZE, null);
                    g.setColor(Color.WHITE);
                    g.drawString("L" + robot.level, robot.x * CELL_SIZE + 5, robot.y * CELL_SIZE + 20);
                } else {
                    // Если изображение не загружено, рисуем квадрат
                    g.setColor(Color.BLUE);
                    g.fillRect(robot.x * CELL_SIZE + 5, robot.y * CELL_SIZE + 5, CELL_SIZE - 10, CELL_SIZE - 10);
                    g.setColor(Color.WHITE);
                    g.drawString("L" + robot.level, robot.x * CELL_SIZE + 5, robot.y * CELL_SIZE + 20);
                }
            }

            // Отрисовка счетчика шагов
            g.setColor(Color.BLACK);
            g.setFont(new Font("Arial", Font.BOLD, 14));
            g.drawString("Шагов: " + logic.getSteps(), 10, N * CELL_SIZE + 20);
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(logic.getN() * CELL_SIZE, logic.getN() * CELL_SIZE + 40);
        }
    }

    // Конструктор игры
    public RobotGameGUI() {
        logic = new RobotGameLogic(); // Инициализация логики
        loadImages(); // Загрузка изображений
        setupUI(); // Настройка интерфейса
        startGame(); // Запуск игры
    }

    // Загрузка изображений из папки src
    private void loadImages() {
        try {
            // Загружаем изображения из папки src
            robotImg = ImageIO.read(new File("images/robot.png"));
            appleImg = ImageIO.read(new File("images/apple.png"));
            System.out.println("Изображения успешно загружены");
        } catch (IOException e) {
            System.err.println("Ошибка загрузки изображений: " + e.getMessage());
            System.err.println("Убедитесь, что файлы robot.png и apple.png находятся в папке src");
            robotImg = null;
            appleImg = null;
        }
    }

    // Настройка пользовательского интерфейса
    private void setupUI() {
        setTitle("Поиск пищи роботами");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        gamePanel = new GamePanel();
        add(gamePanel);
        pack();
        setLocationRelativeTo(null); // Окно по центру экрана
    }

    // Запуск игрового цикла
    private void startGame() {
        timer = new javax.swing.Timer(500, new ActionListener() { // Таймер с интервалом 500 мс
            @Override
            public void actionPerformed(ActionEvent e) {
                if (logic.allItemsCollected()) { // Проверка, собраны ли все предметы
                    timer.stop();
                    JOptionPane.showMessageDialog(RobotGameGUI.this,
                            "Миссия выполнена!\nКоличество шагов: " + logic.getSteps());
                    return;
                }
                logic.step(); // Выполнить один шаг
                gamePanel.repaint(); // Перерисовать поле
            }
        });
        timer.start();
    }

    // Главный метод для запуска игры
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new RobotGameGUI().setVisible(true);
        });
    }
}