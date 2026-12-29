import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;

/**
 * Реализация интерфейса {@link UnitTargetPathFinder}.
 * Ищет кратчайший путь между атакующим и атакуемым юнитом на поле с препятствиями
 * (живые юниты, кроме старта и цели) алгоритмом A* по 8 направлениям
 * с октильной эвристикой.
 */
public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {

    /** Ширина игрового поля. */
    private static final int WIDTH = 27;

    /** Высота игрового поля. */
    private static final int HEIGHT = 21;

    /** Восемь возможных направлений движения (включая диагонали). */
    private static final int[][] DIRECTIONS = {
            {-1, 0}, {1, 0}, {0, -1}, {0, 1},
            {-1, -1}, {1, 1}, {-1, 1}, {1, -1}
    };

    /** Стоимость ортогонального шага. */
    private static final double ORTHOGONAL_COST = 1.0;

    /** Стоимость диагонального шага (октильная метрика). */
    private static final double DIAGONAL_COST = Math.sqrt(2);

    /**
     * Находит кратчайший путь между атакующим и атакуемым юнитом.
     *
     * <p><b>Сложность по времени:</b> O(W · H · log(W · H)) в худшем случае,
     * где W = 27 — ширина поля, H = 21 — высота.
     * Обоснование: каждая клетка добавляется в приоритетную очередь не более
     * одного раза (при улучшении g-значения), извлечение из очереди стоит
     * O(log(W · H)). С октильной эвристикой, допустимой и согласованной для
     * 8 направлений, A* находит оптимальный путь, исследуя не больше клеток,
     * чем BFS. Итого O(W · H · log(W · H)) — соответствует требуемой границе.
     *
     * @param attackUnit      юнит, который атакует (старт пути)
     * @param targetUnit      юнит, который подвергается атаке (цель пути)
     * @param existingUnitList список всех существующих юнитов на поле (препятствия)
     * @return список клеток пути от атакующего к цели включительно
     *         или пустой список, если маршрут не найден
     */
    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        if (attackUnit == null || targetUnit == null) {
            return new ArrayList<>();
        }

        int startX = attackUnit.getxCoordinate();
        int startY = attackUnit.getyCoordinate();
        int targetX = targetUnit.getxCoordinate();
        int targetY = targetUnit.getyCoordinate();

        if (startX == targetX && startY == targetY) {
            return Collections.singletonList(new Edge(startX, startY));
        }

        boolean[][] blocked = buildBlockedGrid(existingUnitList, attackUnit, targetUnit);

        double[][] gScore = new double[WIDTH][HEIGHT];
        Edge[][] parent = new Edge[WIDTH][HEIGHT];
        boolean[][] closed = new boolean[WIDTH][HEIGHT];
        fillGScore(gScore);

        PriorityQueue<Node> open = new PriorityQueue<>();
        gScore[startX][startY] = 0.0;
        open.add(new Node(startX, startY, heuristic(startX, startY, targetX, targetY)));

        while (!open.isEmpty()) {
            Node current = open.poll();
            int currentX = current.x;
            int currentY = current.y;

            if (closed[currentX][currentY]) {
                continue;
            }
            closed[currentX][currentY] = true;

            if (currentX == targetX && currentY == targetY) {
                break;
            }

            for (int[] direction : DIRECTIONS) {
                int nextX = currentX + direction[0];
                int nextY = currentY + direction[1];

                if (!isValidCell(nextX, nextY, blocked, targetX, targetY)) {
                    continue;
                }
                if (closed[nextX][nextY]) {
                    continue;
                }

                double stepCost = (direction[0] != 0 && direction[1] != 0)
                        ? DIAGONAL_COST : ORTHOGONAL_COST;
                double tentativeG = gScore[currentX][currentY] + stepCost;

                if (tentativeG < gScore[nextX][nextY]) {
                    gScore[nextX][nextY] = tentativeG;
                    parent[nextX][nextY] = new Edge(currentX, currentY);
                    double f = tentativeG + heuristic(nextX, nextY, targetX, targetY);
                    open.add(new Node(nextX, nextY, f));
                }
            }
        }

        if (parent[targetX][targetY] == null) {
            return new ArrayList<>();
        }
        return restorePath(parent, startX, startY, targetX, targetY);
    }

    /**
     * Октильная эвристика: допустима и согласована для 8 направлений.
     *
     * @param x1 x-координата первой клетки
     * @param y1 y-координата первой клетки
     * @param x2 x-координата второй клетки
     * @param y2 y-координата второй клетки
     * @return оценка оставшейся стоимости пути
     */
    private double heuristic(int x1, int y1, int x2, int y2) {
        int dx = Math.abs(x1 - x2);
        int dy = Math.abs(y1 - y2);
        int min = Math.min(dx, dy);
        int max = Math.max(dx, dy);
        return (max - min) * ORTHOGONAL_COST + min * DIAGONAL_COST;
    }

    /**
     * Строит матрицу препятствий: живые юниты, кроме атакующего и цели.
     *
     * @param existingUnitList список всех юнитов на поле
     * @param attackUnit       атакующий юнит (исключается из препятствий)
     * @param targetUnit       атакуемый юнит (исключается из препятствий)
     * @return матрица {@code [x][y]}, где {@code true} означает занятую клетку
     */
    private boolean[][] buildBlockedGrid(List<Unit> existingUnitList, Unit attackUnit, Unit targetUnit) {
        boolean[][] blocked = new boolean[WIDTH][HEIGHT];
        if (existingUnitList == null) {
            return blocked;
        }
        for (Unit unit : existingUnitList) {
            if (unit == null || !unit.isAlive() || unit == attackUnit || unit == targetUnit) {
                continue;
            }
            int x = unit.getxCoordinate();
            int y = unit.getyCoordinate();
            if (x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT) {
                blocked[x][y] = true;
            }
        }
        return blocked;
    }

    /**
     * Инициализирует матрицу g-значений бесконечностью.
     *
     * @param gScore матрица g-значений {@code [x][y]}
     */
    private void fillGScore(double[][] gScore) {
        for (int x = 0; x < WIDTH; x++) {
            for (int y = 0; y < HEIGHT; y++) {
                gScore[x][y] = Double.POSITIVE_INFINITY;
            }
        }
    }

    /**
     * Проверяет, что клетка в пределах поля, не занята и достижима.
     * Целевая клетка всегда считается проходимой.
     *
     * @param x       координата x проверяемой клетки
     * @param y       координата y проверяемой клетки
     * @param blocked матрица препятствий
     * @param targetX x-координата цели
     * @param targetY y-координата цели
     * @return {@code true}, если клетку можно посетить
     */
    private boolean isValidCell(int x, int y, boolean[][] blocked, int targetX, int targetY) {
        if (x < 0 || x >= WIDTH || y < 0 || y >= HEIGHT) {
            return false;
        }
        if (x == targetX && y == targetY) {
            return true;
        }
        return !blocked[x][y];
    }

    /**
     * Восстанавливает путь по массиву родителей от цели к старту и разворачивает его.
     *
     * @param parent  массив предыдущих клеток
     * @param startX  x-координата старта
     * @param startY  y-координата старта
     * @param targetX x-координата цели
     * @param targetY y-координата цели
     * @return список клеток пути от старта к цели включительно
     */
    private List<Edge> restorePath(Edge[][] parent, int startX, int startY, int targetX, int targetY) {
        List<Edge> path = new ArrayList<>();
        int currentX = targetX;
        int currentY = targetY;
        while (currentX != startX || currentY != startY) {
            path.add(new Edge(currentX, currentY));
            Edge previous = parent[currentX][currentY];
            currentX = previous.getX();
            currentY = previous.getY();
        }
        path.add(new Edge(startX, startY));
        Collections.reverse(path);
        return path;
    }

    /** Узел приоритетной очереди A*. */
    private static final class Node implements Comparable<Node> {
        final int x;
        final int y;
        final double f;

        Node(int x, int y, double f) {
            this.x = x;
            this.y = y;
            this.f = f;
        }

        @Override
        public int compareTo(Node other) {
            return Double.compare(this.f, other.f);
        }
    }
}