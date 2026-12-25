import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Реализация интерфейса {@link SuitableForAttackUnitsFinder}.
 * Определяет юнитов противника, подходящих для атаки: юнит не должен быть
 * закрыт в соседнем столбце со стороны атакующей армии другим живым юнитом
 * с той же y-координатой.
 */
public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {

    /**
     * Возвращает список юнитов, подходящих для атаки.
     *
     * <p><b>Сложность по времени:</b> O(n), где n — общее количество юнитов
     * в переданном двумерном списке.
     * Обоснование: первый проход строит для каждого столбца множество занятых
     * y-координат живых юнитов — каждый юнит обрабатывается один раз, добавление
     * в {@link HashSet} за O(1), итого O(n). Второй проход перебирает всех юнитов
     * и для каждого выполняет одну проверку наличия в множестве соседнего столбца
     * за O(1). Итого O(n) + O(n) = O(n) — соответствует требуемой линейной сложности.
     *
     * @param unitsByRow       двумерный список юнитов противника: внешний индекс — столбец x,
     *                         внутренний список — юниты столбца с разными y
     * @param isLeftArmyTarget {@code true}, если атаке подвергаются юниты левой армии (компьютера);
     *                         {@code false}, если правой армии (игрока)
     * @return список юнитов, не закрытых со стороны атакующей армии
     */
    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        List<Unit> suitableUnits = new ArrayList<>();
        if (unitsByRow == null || unitsByRow.isEmpty()) {
            return suitableUnits;
        }

        List<Set<Integer>> occupiedRowsByColumn = buildOccupiedRows(unitsByRow);
        int attackerDirection = isLeftArmyTarget ? 1 : -1;

        for (int column = 0; column < unitsByRow.size(); column++) {
            List<Unit> columnUnits = unitsByRow.get(column);
            if (columnUnits == null || columnUnits.isEmpty()) {
                continue;
            }
            int neighboringColumn = column + attackerDirection;
            boolean hasNeighbor = neighboringColumn >= 0 && neighboringColumn < unitsByRow.size();
            Set<Integer> neighborOccupied = hasNeighbor ? occupiedRowsByColumn.get(neighboringColumn) : null;

            for (Unit unit : columnUnits) {
                if (unit == null || !unit.isAlive()) {
                    continue;
                }
                if (!hasNeighbor || !neighborOccupied.contains(unit.getyCoordinate())) {
                    suitableUnits.add(unit);
                }
            }
        }
        return suitableUnits;
    }

    /**
     * Для каждого столбца собирает множество y-координат живых юнитов.
     *
     * @param unitsByRow двумерный список юнитов (внешний индекс — столбец x)
     * @return список множеств занятых y-координат по столбцам
     */
    private List<Set<Integer>> buildOccupiedRows(List<List<Unit>> unitsByRow) {
        List<Set<Integer>> occupied = new ArrayList<>(unitsByRow.size());
        for (List<Unit> column : unitsByRow) {
            Set<Integer> rows = new HashSet<>();
            if (column != null) {
                for (Unit unit : column) {
                    if (unit != null && unit.isAlive()) {
                        rows.add(unit.getyCoordinate());
                    }
                }
            }
            occupied.add(rows);
        }
        return occupied;
    }
}