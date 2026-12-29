import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.ArrayList;
import java.util.List;

/**
 * Реализация интерфейса {@link GeneratePreset}.
 * Формирует пресет армии компьютера жадным алгоритмом: юниты набираются
 * по убыванию отношения атака/стоимость (при равенстве — здоровье/стоимость),
 * с ограничением 11 юнитов на тип и общим лимитом очков.
 *
 * <p>Юниты расставляются в зоне компьютера: столбцы {@code x = 0..2},
 * ряды {@code y = 0..20} (высота поля 21). Расстановка выполняется
 * последовательным заполнением столбцов.
 */
public class GeneratePresetImpl implements GeneratePreset {

    /** Максимальное количество юнитов одного типа в армии. */
    private static final int MAX_UNITS_PER_TYPE = 11;

    /** Количество столбцов, отведённых под армию компьютера (x = 0..2). */
    private static final int ARMY_COLUMNS = 3;

    /** Высота игрового поля (количество рядов по y). */
    private static final int BOARD_HEIGHT = 21;

    /** Максимальная вместимость поля для армии компьютера. */
    private static final int MAX_ARMY_CAPACITY = ARMY_COLUMNS * BOARD_HEIGHT;

    /**
     * Формирует армию компьютера на основе списка типов юнитов и лимита очков.
     *
     * <p><b>Сложность по времени:</b> O(n log n), где n — количество типов юнитов.
     * Обоснование: сортировка типов занимает O(n log n). Затем для каждого типа
     * выполняется не более 11 итераций, каждая за O(1) (вычисление координат и
     * создание копии). Итого O(n log n + 11n) = O(n log n), что лучше требуемой
     * границы O(n · m), где m — максимальное число юнитов на тип.
     *
     * @param unitList  список юнитов, по одному объекту каждого типа;
     *                  используется как набор прототипов для копирования
     * @param maxPoints максимальное суммарное количество очков армии
     * @return объект {@link Army} со списком юнитов и заполненным полем points
     */
    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        Army army = new Army();
        List<Unit> selectedUnits = new ArrayList<>();
        int usedPoints = 0;

        if (unitList == null || unitList.isEmpty() || maxPoints <= 0) {
            army.setPoints(0);
            return army;
        }

        List<Unit> sortedTypes = new ArrayList<>(unitList);
        sortedTypes.sort(this::compareEfficiency);

        int totalPlaced = 0;

        for (Unit prototype : sortedTypes) {
            if (prototype == null || prototype.getCost() <= 0) {
                continue;
            }
            int taken = 0;
            while (taken < MAX_UNITS_PER_TYPE
                    && totalPlaced < MAX_ARMY_CAPACITY
                    && usedPoints + prototype.getCost() <= maxPoints) {
                int x = totalPlaced % ARMY_COLUMNS;
                int y = totalPlaced / ARMY_COLUMNS;
                Unit unit = createUnitCopy(prototype, taken + 1, x, y);
                selectedUnits.add(unit);
                usedPoints += prototype.getCost();
                totalPlaced++;
                taken++;
            }
        }

        army.getUnits().addAll(selectedUnits);
        army.setPoints(usedPoints);
        return army;
    }

    /**
     * Сравнивает два типа юнитов по эффективности: сначала по отношению
     * атака/стоимость (по убыванию), при равенстве — здоровье/стоимость (по убыванию).
     * Сравнение выполняется перекрёстным умножением в {@code long}, чтобы
     * избежать погрешностей вычислений с плавающей точкой.
     *
     * @param first  первый тип юнита
     * @param second второй тип юнита
     * @return отрицательное, ноль или положительное число
     */
    private int compareEfficiency(Unit first, Unit second) {
        long firstAttackScaled = (long) first.getBaseAttack() * second.getCost();
        long secondAttackScaled = (long) second.getBaseAttack() * first.getCost();
        int byAttack = Long.compare(secondAttackScaled, firstAttackScaled);
        if (byAttack != 0) {
            return byAttack;
        }
        long firstHealthScaled = (long) first.getHealth() * second.getCost();
        long secondHealthScaled = (long) second.getHealth() * first.getCost();
        return Long.compare(secondHealthScaled, firstHealthScaled);
    }

    /**
     * Создаёт копию юнита-прототипа с уникальным именем и заданными координатами.
     *
     * @param prototype юнит-прототип типа
     * @param index     порядковый номер юнита данного типа (для уникального имени)
     * @param x         координата x на поле
     * @param y         координата y на поле
     * @return новый экземпляр {@link Unit}
     */
    private Unit createUnitCopy(Unit prototype, int index, int x, int y) {
        String name = prototype.getUnitType() + " " + index;
        return new Unit(
                name,
                prototype.getUnitType(),
                prototype.getHealth(),
                prototype.getBaseAttack(),
                prototype.getCost(),
                prototype.getAttackType(),
                prototype.getAttackBonuses(),
                prototype.getDefenceBonuses(),
                x,
                y
        );
    }
}