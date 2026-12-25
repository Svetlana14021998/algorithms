import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Генерация армии противника")
class GeneratePresetImplTest {

    private final GeneratePresetImpl generator = new GeneratePresetImpl();

    private Unit prototype(String type, int health, int attack, int cost) {
        return new Unit(
                type, type, health, attack, cost, "melee",
                Map.of(), Map.of(), 0, 0
        );
    }

    @Test
    @DisplayName("Пустой список типов возвращает пустую армию")
    void emptyListReturnsEmptyArmy() {
        Army army = generator.generate(new ArrayList<>(), 100);
        assertTrue(army.getUnits().isEmpty());
        assertEquals(0, army.getPoints());
    }

    @Test
    @DisplayName("Null-список возвращает пустую армию")
    void nullListReturnsEmptyArmy() {
        Army army = generator.generate(null, 100);
        assertTrue(army.getUnits().isEmpty());
        assertEquals(0, army.getPoints());
    }

    @Test
    @DisplayName("Неположительный лимит очков возвращает пустую армию")
    void nonPositiveMaxPointsReturnsEmptyArmy() {
        List<Unit> types = List.of(prototype("A", 100, 10, 1));
        Army army = generator.generate(types, 0);
        assertTrue(army.getUnits().isEmpty());
        assertEquals(0, army.getPoints());
    }

    @Test
    @DisplayName("На один тип набирается не более 11 юнитов")
    void respectsMaxUnitsPerType() {
        List<Unit> types = List.of(prototype("A", 100, 10, 1));
        Army army = generator.generate(types, 1000);
        assertEquals(11, army.getUnits().size());
        assertEquals(11, army.getPoints());
    }

    @Test
    @DisplayName("Суммарная стоимость не превышает лимит очков")
    void respectsMaxPoints() {
        List<Unit> types = List.of(prototype("A", 100, 10, 10));
        Army army = generator.generate(types, 55);
        assertEquals(5, army.getUnits().size());
        assertEquals(50, army.getPoints());
    }

    @Test
    @DisplayName("Предпочтение отдаётся юнитам с лучшим отношением атака/стоимость")
    void prefersHigherAttackPerCost() {
        Unit strong = prototype("Strong", 100, 100, 10);
        Unit weak = prototype("Weak", 100, 10, 10);
        Army army = generator.generate(List.of(weak, strong), 100);
        assertTrue(army.getUnits().stream().allMatch(u -> u.getUnitType().equals("Strong")));
    }

    @Test
    @DisplayName("При равной атаке предпочтение отдаётся здоровью/стоимость")
    void tieBreakerUsesHealthPerCost() {
        Unit healthy = prototype("Healthy", 200, 50, 10);
        Unit fragile = prototype("Fragile", 50, 50, 10);
        Army army = generator.generate(List.of(fragile, healthy), 100);
        assertTrue(army.getUnits().stream().allMatch(u -> u.getUnitType().equals("Healthy")));
    }

    @Test
    @DisplayName("Координаты юнитов находятся в зоне компьютера (x 0..2, y 0..20)")
    void coordinatesAreWithinComputerZone() {
        List<Unit> types = List.of(
                prototype("A", 100, 10, 1),
                prototype("B", 100, 20, 1)
        );
        Army army = generator.generate(types, 1000);
        for (Unit unit : army.getUnits()) {
            assertTrue(unit.getxCoordinate() >= 0 && unit.getxCoordinate() < 3);
            assertTrue(unit.getyCoordinate() >= 0 && unit.getyCoordinate() < 21);
        }
    }

    @Test
    @DisplayName("Имена юнитов одного типа уникальны")
    void uniqueNamesWithinType() {
        List<Unit> types = List.of(prototype("A", 100, 10, 1));
        Army army = generator.generate(types, 1000);
        long uniqueNames = army.getUnits().stream().map(Unit::getName).distinct().count();
        assertEquals(army.getUnits().size(), uniqueNames);
    }
}