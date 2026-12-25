import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.Unit;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Поиск кратчайшего пути")
class UnitTargetPathFinderImplTest {

    private final UnitTargetPathFinderImpl finder = new UnitTargetPathFinderImpl();

    private Unit unit(String type, int x, int y) {
        return new Unit(
                type, type, 100, 10, 10, "melee",
                Map.of(), Map.of(), x, y
        );
    }

    @Test
    @DisplayName("Null-аргументы возвращают пустой путь")
    void nullArgumentsReturnEmptyPath() {
        assertTrue(finder.getTargetPath(null, null, new ArrayList<>()).isEmpty());
        Unit u = unit("U", 0, 0);
        assertTrue(finder.getTargetPath(u, null, new ArrayList<>()).isEmpty());
        assertTrue(finder.getTargetPath(null, u, new ArrayList<>()).isEmpty());
    }

    @Test
    @DisplayName("Старт и цель в одной клетке — путь из одной клетки")
    void sameStartAndTargetReturnsSingleCell() {
        Unit start = unit("S", 5, 5);
        Unit target = unit("T", 5, 5);

        List<Edge> path = finder.getTargetPath(start, target, List.of(start, target));
        assertEquals(1, path.size());
        assertEquals(5, path.get(0).getX());
        assertEquals(5, path.get(0).getY());
    }

    @Test
    @DisplayName("Прямой горизонтальный путь")
    void straightHorizontalPath() {
        Unit start = unit("S", 0, 0);
        Unit target = unit("T", 3, 0);

        List<Edge> path = finder.getTargetPath(start, target, List.of(start, target));
        assertEquals(4, path.size());
        assertEquals(0, path.get(0).getX());
        assertEquals(3, path.get(path.size() - 1).getX());
    }

    @Test
    @DisplayName("Диагональный путь")
    void diagonalPath() {
        Unit start = unit("S", 0, 0);
        Unit target = unit("T", 2, 2);

        List<Edge> path = finder.getTargetPath(start, target, List.of(start, target));
        assertEquals(3, path.size());
    }

    @Test
    @DisplayName("Препятствие обходится, путь не проходит через занятую клетку")
    void obstacleAvoided() {
        Unit start = unit("S", 0, 0);
        Unit target = unit("T", 2, 0);
        Unit blocker = unit("B", 1, 0);

        List<Edge> path = finder.getTargetPath(start, target, List.of(start, target, blocker));
        assertFalse(path.isEmpty());
        for (Edge edge : path) {
            assertFalse(edge.getX() == 1 && edge.getY() == 0);
        }
    }

    @Test
    @DisplayName("Недостижимая цель возвращает пустой путь")
    void unreachableTargetReturnsEmptyList() {
        Unit start = unit("S", 0, 0);
        Unit target = unit("T", 2, 0);

        List<Unit> all = new ArrayList<>();
        all.add(start);
        all.add(target);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (dx == 0 && dy == 0) continue;
                int x = 2 + dx;
                int y = 0 + dy;
                if (x >= 0 && y >= 0) {
                    all.add(unit("B" + x + "_" + y, x, y));
                }
            }
        }

        List<Edge> path = finder.getTargetPath(start, target, all);
        assertTrue(path.isEmpty());
    }

    @Test
    @DisplayName("Путь начинается в клетке атакующего и заканчивается в клетке цели")
    void pathStartsAtAttackerAndEndsAtTarget() {
        Unit start = unit("S", 1, 1);
        Unit target = unit("T", 4, 4);

        List<Edge> path = finder.getTargetPath(start, target, List.of(start, target));
        assertFalse(path.isEmpty());
        assertEquals(1, path.get(0).getX());
        assertEquals(1, path.get(0).getY());
        assertEquals(4, path.get(path.size() - 1).getX());
        assertEquals(4, path.get(path.size() - 1).getY());
    }
}