import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.Program;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Симуляция боя")
class SimulateBattleImplTest {

    private SimulateBattleImpl simulatorWithNoopLogger() {
        SimulateBattleImpl simulator = new SimulateBattleImpl();
        try {
            Field field = SimulateBattleImpl.class.getDeclaredField("printBattleLog");
            field.setAccessible(true);
            field.set(simulator, (PrintBattleLog) (attacker, target) -> { });
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return simulator;
    }

    private Unit unit(String type, int attack) {
        return new Unit(
                type, type, 100, attack, 10, "melee",
                Map.of(), Map.of(), 0, 0
        );
    }

    private Army armyOf(Unit... units) {
        Army army = new Army();
        for (Unit u : units) {
            army.getUnits().add(u);
        }
        return army;
    }

    /** Программа, которая убивает первого живого юнита вражеской армии. */
    private Program programKillingFirstAlive(Army enemyArmy) {
        return new Program(null, new Army(), enemyArmy, null) {
            @Override
            public Unit attack() throws InterruptedException {
                for (Unit u : enemyArmy.getUnits()) {
                    if (u.isAlive()) {
                        u.setAlive(false);
                        return u;
                    }
                }
                return null;
            }
        };
    }

    @Test
    @DisplayName("Пустые армии — бой завершается сразу")
    void emptyArmiesFinishImmediately() throws InterruptedException {
        SimulateBattleImpl simulator = simulatorWithNoopLogger();
        assertDoesNotThrow(() -> simulator.simulate(new Army(), new Army()));
    }

    @Test
    @DisplayName("Null-армии не приводят к исключению")
    void nullArmiesDoNotThrow() throws InterruptedException {
        SimulateBattleImpl simulator = simulatorWithNoopLogger();
        assertDoesNotThrow(() -> simulator.simulate(null, null));
    }

    @Test
    @DisplayName("Одна армия пуста — бой завершается сразу")
    void oneArmyEmptyFinishesImmediately() throws InterruptedException {
        Unit p = unit("P", 10);
        Army player = armyOf(p);
        Army computer = new Army();

        p.setProgram(programKillingFirstAlive(computer));

        SimulateBattleImpl simulator = simulatorWithNoopLogger();
        assertDoesNotThrow(() -> simulator.simulate(player, computer));
    }

    @Test
    @DisplayName("Бой завершается, когда одна из армий уничтожена")
    void battleEndsWhenOneArmyDies() throws InterruptedException {
        Unit p = unit("P", 100);
        Unit c = unit("C", 10);

        Army player = armyOf(p);
        Army computer = armyOf(c);

        p.setProgram(programKillingFirstAlive(computer));
        c.setProgram(programKillingFirstAlive(player));

        SimulateBattleImpl simulator = simulatorWithNoopLogger();
        simulator.simulate(player, computer);

        assertFalse(c.isAlive());
    }

    @Test
    @DisplayName("Юнит с высокой атакой ходит раньше юнита с низкой атакой")
    void higherAttackActsFirst() throws InterruptedException {
        StringBuilder order = new StringBuilder();

        Unit fast = unit("Fast", 100);
        Unit slow = unit("Slow", 10);

        Army player = armyOf(fast);
        Army computer = armyOf(slow);

        fast.setProgram(new Program(null, new Army(), computer, null) {
            @Override
            public Unit attack() throws InterruptedException {
                order.append("F");
                slow.setAlive(false);
                return slow;
            }
        });
        slow.setProgram(new Program(null, new Army(), player, null) {
            @Override
            public Unit attack() throws InterruptedException {
                order.append("S");
                fast.setAlive(false);
                return fast;
            }
        });

        SimulateBattleImpl simulator = simulatorWithNoopLogger();
        simulator.simulate(player, computer);

        assertEquals("F", order.toString());
    }

    @Test
    @DisplayName("Бой с несколькими юнитами завершается, когда одна армия уничтожена")
    void multiUnitBattleTerminates() throws InterruptedException {
        Unit p1 = unit("P1", 50);
        Unit p2 = unit("P2", 30);
        Unit c1 = unit("C1", 40);
        Unit c2 = unit("C2", 20);

        Army player = armyOf(p1, p2);
        Army computer = armyOf(c1, c2);

        p1.setProgram(programKillingFirstAlive(computer));
        p2.setProgram(programKillingFirstAlive(computer));
        c1.setProgram(programKillingFirstAlive(player));
        c2.setProgram(programKillingFirstAlive(player));

        SimulateBattleImpl simulator = simulatorWithNoopLogger();
        simulator.simulate(player, computer);

        boolean playerAlive = p1.isAlive() || p2.isAlive();
        boolean computerAlive = c1.isAlive() || c2.isAlive();
        assertFalse(playerAlive && computerAlive);
    }

    @Test
    @DisplayName("Разное количество юнитов в армиях — бой корректно завершается")
    void differentArmySizesTerminate() throws InterruptedException {
        Unit p1 = unit("P1", 50);
        Unit p2 = unit("P2", 40);
        Unit p3 = unit("P3", 30);
        Unit c1 = unit("C1", 35);

        Army player = armyOf(p1, p2, p3);
        Army computer = armyOf(c1);

        p1.setProgram(programKillingFirstAlive(computer));
        p2.setProgram(programKillingFirstAlive(computer));
        p3.setProgram(programKillingFirstAlive(computer));
        c1.setProgram(programKillingFirstAlive(player));

        SimulateBattleImpl simulator = simulatorWithNoopLogger();
        simulator.simulate(player, computer);

        assertFalse(c1.isAlive());
    }
}