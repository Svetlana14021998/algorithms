import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Реализация интерфейса {@link SimulateBattle}.
 * Проводит пошаговую симуляцию боя: каждый раунд юниты ходят по убыванию атаки,
 * ходы строго чередуются между армиями (игрок → компьютер); мёртвые до своего
 * хода исключаются из очереди. Бой завершается, когда у одной из армий не
 * остаётся живых юнитов.
 */
public class SimulateBattleImpl implements SimulateBattle {

    /** Логгер боя; используется после каждой атаки юнита. */
    private PrintBattleLog printBattleLog;

    /**
     * Проводит симуляцию боя между армией игрока и армией компьютера.
     *
     * <p><b>Сложность по времени:</b> O(R · n log n), где R — количество раундов,
     * n — суммарное количество юнитов в обеих армиях.
     * Обоснование: в начале каждого раунда строится отсортированный список живых
     * юнитов — O(n log n). Внутри раунда каждый юнит ходит не более одного раза,
     * ход стоит O(1); проверка живости — O(1) по счётчику {@code alive}.
     * Итого за раунд O(n log n), за R раундов O(R · n log n). Так как R ≤ n
     * (каждый раунд погибает хотя бы один юнит), сложность не превышает
     * O(n² log n) — требуемой границы.
     *
     * @param playerArmy   армия игрока
     * @param computerArmy армия компьютера
     * @throws InterruptedException если выполнение было прервано во время атаки юнита
     */
    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        if (playerArmy == null || computerArmy == null) {
            return;
        }

        int playerAlive = countAlive(playerArmy);
        int computerAlive = countAlive(computerArmy);

        while (playerAlive > 0 && computerAlive > 0) {
            List<Unit> playerOrder = buildOrder(playerArmy);
            List<Unit> computerOrder = buildOrder(computerArmy);

            int playerIndex = 0;
            int computerIndex = 0;

            while (true) {
                Unit playerUnit = null;
                while (playerIndex < playerOrder.size()) {
                    Unit candidate = playerOrder.get(playerIndex++);
                    if (candidate.isAlive()) {
                        playerUnit = candidate;
                        break;
                    }
                }

                if (playerUnit != null) {
                    computerAlive -= performAttack(playerUnit);
                }

                if (computerAlive <= 0) {
                    break;
                }

                Unit computerUnit = null;
                while (computerIndex < computerOrder.size()) {
                    Unit candidate = computerOrder.get(computerIndex++);
                    if (candidate.isAlive()) {
                        computerUnit = candidate;
                        break;
                    }
                }

                if (computerUnit != null) {
                    playerAlive -= performAttack(computerUnit);
                }

                if (playerAlive <= 0 || computerAlive <= 0) {
                    break;
                }

                if (playerUnit == null || computerUnit == null) {
                    break;
                }
            }
        }
    }

    /**
     * Выполняет атаку юнита, логирует результат и сообщает, погиб ли кто-то.
     *
     * @param attacker атакующий юнит
     * @return 1, если в результате атаки погиб юнит-цель, иначе 0
     * @throws InterruptedException если выполнение было прервано
     */
    private int performAttack(Unit attacker) throws InterruptedException {
        Unit target = attacker.getProgram().attack();
        printBattleLog.printBattleLog(attacker, target);
        if (target != null && !target.isAlive()) {
            return 1;
        }
        return 0;
    }

    /**
     * Строит отсортированный по убыванию атаки список живых юнитов армии.
     *
     * @param army армия
     * @return список живых юнитов, отсортированный по убыванию атаки
     */
    private List<Unit> buildOrder(Army army) {
        List<Unit> alive = new ArrayList<>();
        for (Unit unit : army.getUnits()) {
            if (unit.isAlive()) {
                alive.add(unit);
            }
        }
        alive.sort(Comparator.comparingInt(Unit::getBaseAttack).reversed());
        return alive;
    }

    /**
     * Подсчитывает количество живых юнитов в армии (однократный проход).
     *
     * @param army армия для подсчёта
     * @return количество живых юнитов
     */
    private int countAlive(Army army) {
        int count = 0;
        for (Unit unit : army.getUnits()) {
            if (unit.isAlive()) {
                count++;
            }
        }
        return count;
    }
}