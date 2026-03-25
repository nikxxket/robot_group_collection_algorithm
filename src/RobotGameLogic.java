import java.util.*;

public class RobotGameLogic {
    private int N; // Размер поля
    private int robotCount; // Количество роботов
    private Cell[][] grid; // Сетка игрового поля
    private List<Robot> robots; // Список всех роботов
    private List<Item> items; // Список всех предметов
    private int steps = 0; // Счетчик шагов
    private boolean gameFinished = false;
    private Random rand;

    // Класс, представляющий клетку игрового поля
    public static class Cell {
        public Robot robot; // Робот, находящийся в клетке
        public Item item;   // Предмет, находящийся в клетке
        public int x, y;    // Координаты клетки

        public Cell(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    // Класс, представляющий робота
    public static class Robot {
        public int x, y; // Координаты робота
        public int level; // Уровень робота (1, 2 или 3)
        public boolean moving; // Флаг движения
        public List<Robot> group = new ArrayList<>(); // Группа роботов
        public Item targetItem; // Текущая цель робота

        public Robot(int x, int y, int level) {
            this.x = x;
            this.y = y;
            this.level = level;
            group.add(this); // Каждый робот изначально в своей группе
        }

        // Получить суммарный уровень группы
        public int getTotalLevel() {
            return group.stream().mapToInt(r -> r.level).sum();
        }
    }

    // Класс, представляющий предмет (яблоко)
    public static class Item {
        public int x, y; // Координаты предмета
        public int level; // Уровень предмета (1, 2 или 3)
        public boolean collected = false; // Собран ли предмет

        public Item(int x, int y, int level) {
            this.x = x;
            this.y = y;
            this.level = level;
        }
    }

    public RobotGameLogic() {
        rand = new Random();
        initGame();
    }

    // Инициализация игрового поля
    private void initGame() {
        N = 20; // Размер поля 20x20
        robotCount = (N * N) / 50; // Количество роботов = (N*N)/50 = 8 для поля 20x20
        grid = new Cell[N][N];
        robots = new ArrayList<>();
        items = new ArrayList<>();

        // Инициализация всех клеток
        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) {
                grid[i][j] = new Cell(i, j);
            }
        }

        // Создание роботов с проверкой, что они не появляются на одной клетке с яблоками
        for (int i = 0; i < robotCount; i++) {
            int x, y;
            boolean validPosition;
            do {
                x = rand.nextInt(N);
                y = rand.nextInt(N);
                // Проверяем, что клетка не занята другим роботом и нет яблока
                validPosition = (grid[x][y].robot == null && grid[x][y].item == null);
            } while (!validPosition);

            int level = rand.nextInt(3) + 1; // Случайный уровень от 1 до 3
            Robot robot = new Robot(x, y, level);
            robots.add(robot);
            grid[x][y].robot = robot;
        }

        // Создание предметов (20% клеток) с проверкой, что они не появляются на одной клетке с роботами
        int itemCount = (N * N) / 5;
        for (int i = 0; i < itemCount; i++) {
            int x, y;
            boolean validPosition;
            do {
                x = rand.nextInt(N);
                y = rand.nextInt(N);
                // Проверяем, что клетка не занята предметом и нет робота
                validPosition = (grid[x][y].item == null && grid[x][y].robot == null);
            } while (!validPosition);

            int level = rand.nextInt(3) + 1; // Случайный уровень от 1 до 3
            Item item = new Item(x, y, level);
            items.add(item);
            grid[x][y].item = item;
        }
    }

    // Выполнение одного шага игры
    public void step() {
        if (gameFinished) return;

        // Каждый робот движется к ближайшему предмету
        for (Robot robot : robots) {
            if (robot.moving) continue;

            // Если у робота нет цели или цель уже собрана, ищем новую
            if (robot.targetItem == null || robot.targetItem.collected) {
                robot.targetItem = findNearestItem(robot);
            }

            Item target = robot.targetItem;
            if (target == null) continue;

            // Движение к цели
            int dx = Integer.compare(target.x, robot.x);
            int dy = Integer.compare(target.y, robot.y);

            // Пытаемся двигаться сначала по горизонтали, потом по вертикали
            if (dx != 0) {
                moveRobot(robot, robot.x + dx, robot.y);
            } else if (dy != 0) {
                moveRobot(robot, robot.x, robot.y + dy);
            }

            // Попытка собрать предметы вокруг
            collectNearbyItems(robot);
        }

        // Объединение роботов в группы
        handleGroupMerging();

        steps++;

        // Проверка завершения игры
        if (allItemsCollected()) {
            gameFinished = true;
        }
    }

    // Поиск ближайшего предмета для робота
    private Item findNearestItem(Robot robot) {
        Item nearest = null;
        double minDist = Double.MAX_VALUE;

        // Сначала ищем предмет в поле зрения (5x5)
        for (Item item : items) {
            if (item.collected) continue;

            // Проверка видимости (5x5 = расстояние не более 2 клеток)
            if (Math.abs(robot.x - item.x) <= 2 && Math.abs(robot.y - item.y) <= 2) {
                double dist = Math.hypot(robot.x - item.x, robot.y - item.y);
                if (dist < minDist) {
                    minDist = dist;
                    nearest = item;
                }
            }
        }

        // Если предметов в зоне видимости нет, ищем любой предмет на поле
        if (nearest == null) {
            for (Item item : items) {
                if (!item.collected) {
                    double dist = Math.hypot(robot.x - item.x, robot.y - item.y);
                    if (dist < minDist) {
                        minDist = dist;
                        nearest = item;
                    }
                }
            }
        }

        return nearest;
    }

    // Перемещение робота
    private void moveRobot(Robot robot, int newX, int newY) {
        // Проверка границ поля
        if (newX < 0 || newX >= N || newY < 0 || newY >= N) return;
        // Проверка, не занята ли клетка другим роботом
        if (grid[newX][newY].robot != null) return;

        // Очищаем старую позицию
        grid[robot.x][robot.y].robot = null;

        // Перемещаем робота
        robot.x = newX;
        robot.y = newY;
        grid[newX][newY].robot = robot;
    }

    // Сбор предметов рядом с роботом
    private void collectNearbyItems(Robot robot) {
        // Проверяем все 8 соседних клеток и текущую клетку
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                int x = robot.x + dx;
                int y = robot.y + dy;
                if (x >= 0 && x < N && y >= 0 && y < N) {
                    Item item = grid[x][y].item;
                    if (item != null && !item.collected) {
                        // Проверяем, может ли группа роботов захватить предмет
                        if (robot.getTotalLevel() >= item.level) {
                            item.collected = true; // Собираем предмет
                            grid[x][y].item = null;

                            // Если собранный предмет был целью робота, сбрасываем цель
                            if (robot.targetItem == item) {
                                robot.targetItem = null;
                            }
                        }
                    }
                }
            }
        }
    }

    // Объединение роботов в группы
    private void handleGroupMerging() {
        boolean merged;
        do {
            merged = false;
            for (int i = 0; i < robots.size(); i++) {
                Robot r1 = robots.get(i);
                for (int j = i + 1; j < robots.size(); j++) {
                    Robot r2 = robots.get(j);
                    // Если роботы находятся рядом и принадлежат разным группам
                    if (areAdjacent(r1, r2) && r1.group != r2.group) {
                        // Объединяем группы
                        r2.group.addAll(r1.group);
                        for (Robot r : r1.group) {
                            r.group = r2.group;
                        }
                        merged = true;
                        break;
                    }
                }
                if (merged) break;
            }
        } while (merged);
    }

    // Проверка, находятся ли роботы рядом (соседние клетки)
    private boolean areAdjacent(Robot r1, Robot r2) {
        return Math.abs(r1.x - r2.x) <= 1 && Math.abs(r1.y - r2.y) <= 1;
    }

    // Проверка, собраны ли все предметы
    public boolean allItemsCollected() {
        return items.stream().allMatch(i -> i.collected);
    }

    public boolean isGameFinished() {
        return gameFinished;
    }

    public int getSteps() {
        return steps;
    }

    public int getN() {
        return N;
    }

    public List<Robot> getRobots() {
        return robots;
    }

    public List<Item> getItems() {
        return items;
    }

    public Cell[][] getGrid() {
        return grid;
    }
}