import com.battle.heroes.army.Unit;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Отбор целей для атаки")
class SuitableForAttackUnitsFinderImplTest {

    private final SuitableForAttackUnitsFinderImpl finder =
            new SuitableForAttackUnitsFinderImpl();

    private Unit unit(String type, int x, int y) {
        return new Unit(
                type, type, 100, 10, 10, "melee",
                Map.of(), Map.of(), x, y
        );
    }

    @Test
    @DisplayName("Пустое поле или null возвращает пустой список")
    void emptyFieldReturnsEmptyList() {
        assertTrue(finder.getSuitableUnits(new ArrayList<>(), true).isEmpty());
        assertTrue(finder.getSuitableUnits(null, true).isEmpty());
    }

    @Test
    @DisplayName("Юнит без соседа в соседнем столбце подходит для атаки")
    void unitWithoutNeighborIsSuitable() {
        Unit u = unit("A", 0, 0);
        List<List<Unit>> field = new ArrayList<>();
        field.add(List.of(u));
        field.add(new ArrayList<>());

        List<Unit> result = finder.getSuitableUnits(field, true);
        assertEquals(1, result.size());
        assertSame(u, result.get(0));
    }

    @Test
    @DisplayName("Юнит, закрытый соседом в той же строке, не подходит")
    void unitBlockedByNeighborIsNotSuitable() {
        Unit left = unit("L", 0, 5);
        Unit right = unit("R", 1, 5);

        List<List<Unit>> field = new ArrayList<>();
        field.add(List.of(left));
        field.add(List.of(right));

        List<Unit> result = finder.getSuitableUnits(field, true);
        assertFalse(result.contains(left));
    }

    @Test
    @DisplayName("Сосед в другой строке не закрывает юнита")
    void unitWithNeighborInDifferentRowIsSuitable() {
        Unit left = unit("L", 0, 5);
        Unit right = unit("R", 1, 6);

        List<List<Unit>> field = new ArrayList<>();
        field.add(List.of(left));
        field.add(List.of(right));

        List<Unit> result = finder.getSuitableUnits(field, true);
        assertTrue(result.contains(left));
    }

    @Test
    @DisplayName("Для правой армии проверка идёт со стороны левого соседа")
    void rightArmyTargetIsCheckedFromLeft() {
        Unit left = unit("L", 0, 5);
        Unit right = unit("R", 1, 5);

        List<List<Unit>> field = new ArrayList<>();
        field.add(List.of(left));
        field.add(List.of(right));

        List<Unit> result = finder.getSuitableUnits(field, false);
        assertFalse(result.contains(right));
    }

    @Test
    @DisplayName("Мёртвый юнит не подходит и не блокирует соседа")
    void deadUnitIsNotSuitableAndDoesNotBlock() {
        Unit left = unit("L", 0, 5);
        Unit right = unit("R", 1, 5);
        right.setAlive(false);

        List<List<Unit>> field = new ArrayList<>();
        field.add(List.of(left));
        field.add(List.of(right));

        List<Unit> result = finder.getSuitableUnits(field, true);
        assertTrue(result.contains(left));
        assertFalse(result.contains(right));
    }

    @Test
    @DisplayName("Null-столбец обрабатывается без ошибок")
    void nullColumnIsHandled() {
        Unit left = unit("L", 0, 5);

        List<List<Unit>> field = new ArrayList<>();
        field.add(List.of(left));
        field.add(null);

        List<Unit> result = finder.getSuitableUnits(field, true);
        assertTrue(result.contains(left));
    }
}