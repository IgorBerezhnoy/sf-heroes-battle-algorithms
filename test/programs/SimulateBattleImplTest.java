package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Program;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SimulateBattleImplTest {

    private SimulateBattleImpl simulator;
    private List<String> battleLog;

    @BeforeEach
    void setUp() {
        battleLog = new ArrayList<>();

        simulator = new SimulateBattleImpl(
                (attacker, target) -> battleLog.add(attacker.getName())
        );
    }

    private Unit createUnit(String name, int health, int attack) {
        return new Unit(
                name,
                "Knight",
                health,
                attack,
                50,
                "Close combat",
                Map.of(),
                Map.of(),
                0,
                0
        );
    }

    private void assignAttack(Unit attacker, Unit target) {
        attacker.setProgram(new Program(attacker, null, null, null) {

            @Override
            public Unit attack() {
                if (target == null || !target.isAlive()) {
                    return null;
                }

                int health = target.getHealth() - attacker.getBaseAttack();

                target.setHealth(health);

                if (health <= 0) {
                    target.setAlive(false);
                }

                return target;
            }
        });
    }

    @Test
    void shouldFinishBattleWhenBothArmiesAreEmpty()
            throws InterruptedException {

        Army playerArmy = new Army();
        Army computerArmy = new Army();

        simulator.simulate(playerArmy, computerArmy);

        assertTrue(battleLog.isEmpty());
    }

    @Test
    void shouldKillEnemyBeforeItsTurn()
            throws InterruptedException {

        Unit player = createUnit("Player", 100, 50);
        Unit computer = createUnit("Computer", 30, 10);

        assignAttack(player, computer);
        assignAttack(computer, player);

        Army playerArmy = new Army(List.of(player));
        Army computerArmy = new Army(List.of(computer));

        simulator.simulate(playerArmy, computerArmy);

        assertTrue(player.isAlive());
        assertFalse(computer.isAlive());

        assertEquals(100, player.getHealth());
        assertEquals(List.of("Player"), battleLog);
    }

    @Test
    void shouldSimulateMultipleRounds()
            throws InterruptedException {
        Unit player = createUnit("Player", 100, 40);
        Unit computer = createUnit("Computer", 100, 20);

        assignAttack(player, computer);
        assignAttack(computer, player);

        Army playerArmy = new Army(List.of(player));
        Army computerArmy = new Army(List.of(computer));

        simulator.simulate(playerArmy, computerArmy);

        assertTrue(player.isAlive());
        assertFalse(computer.isAlive());

        assertEquals(60, player.getHealth());
        assertEquals(
                List.of(
                        "Player",
                        "Computer",
                        "Player",
                        "Computer",
                        "Player"
                ),
                battleLog
        );
    }
    @Test
    void shouldAttackInDescendingOrderOfBaseAttack()
            throws InterruptedException {

        Unit archer = createUnit("Archer", 100, 10);
        Unit knight = createUnit("Knight", 100, 50);
        Unit enemy = createUnit("Enemy", 40, 20);

        assignAttack(archer, enemy);
        assignAttack(knight, enemy);
        assignAttack(enemy, archer);

        Army playerArmy = new Army(List.of(archer, knight));
        Army computerArmy = new Army(List.of(enemy));

        simulator.simulate(playerArmy, computerArmy);

        assertFalse(enemy.isAlive());
        assertEquals(100, archer.getHealth());
        assertEquals(100, knight.getHealth());

        assertEquals(List.of("Knight"), battleLog);
    }

    @Test
    void shouldAlternateTurnsBetweenArmies()
            throws InterruptedException {

        Unit archer = createUnit("Archer", 100, 10);
        Unit knight = createUnit("Knight", 100, 50);
        Unit enemy = createUnit("Enemy", 60, 20);

        assignAttack(archer, enemy);
        assignAttack(knight, enemy);
        assignAttack(enemy, archer);

        Army playerArmy = new Army(List.of(archer, knight));
        Army computerArmy = new Army(List.of(enemy));

        simulator.simulate(playerArmy, computerArmy);

        assertEquals(List.of("Knight", "Enemy", "Archer"), battleLog);

        assertEquals(80, archer.getHealth());
        assertEquals(100, knight.getHealth());
        assertFalse(enemy.isAlive());
    }

    @FunctionalInterface
    private interface AttackAction {
        Unit attack() throws InterruptedException;
    }

    private void assignAction(Unit unit, AttackAction action) {
        unit.setProgram(new Program(unit, null, null, null) {
            @Override
            public Unit attack() throws InterruptedException {
                return action.attack();
            }
        });
    }

    @Test
    void shouldFinishBattleWhenOneArmyIsEmpty() throws InterruptedException {
        Unit onlyUnit = createUnit("Only unit", 100, 10);
        assignAction(onlyUnit, () -> fail("Боец совершил ход без противников"));
        Army army = new Army(List.of(onlyUnit));

        simulator.simulate(new Army(), army);
        simulator.simulate(army, new Army());

        assertTrue(battleLog.isEmpty());
    }

    @Test
    void shouldAllowRemainingUnitsToAttack() throws InterruptedException {
        Unit knight = createUnit("Knight", 100, 30);
        Unit archer = createUnit("Archer", 100, 20);
        Unit pikeman = createUnit("Pikeman", 100, 10);
        Unit enemy = createUnit("Enemy", 60, 5);
        for (Unit player : List.of(knight, archer, pikeman)) {
            assignAttack(player, enemy);
        }
        assignAttack(enemy, knight);

        simulator.simulate(new Army(List.of(knight, archer, pikeman)), new Army(List.of(enemy)));

        assertEquals(List.of("Knight", "Enemy", "Archer", "Pikeman"), battleLog);
        assertFalse(enemy.isAlive());
        assertEquals(95, knight.getHealth());
    }

    @Test
    void shouldSkipUnitKilledBeforeItsTurn() throws InterruptedException {
        Unit player = createUnit("Player", 10, 30);
        Unit fallen = createUnit("Fallen", 30, 20);
        Unit survivor = createUnit("Survivor", 100, 10);
        assignAttack(player, fallen);
        assignAction(fallen, () -> fail("Погибший боец совершил ход"));
        assignAttack(survivor, player);

        simulator.simulate(new Army(List.of(player)), new Army(List.of(fallen, survivor)));

        assertFalse(fallen.isAlive());
        assertFalse(player.isAlive());
        assertTrue(survivor.isAlive());
        assertEquals(List.of("Player", "Survivor"), battleLog);
    }

    @Test
    void shouldHandleUnitWithoutTarget() throws InterruptedException {
        Unit scout = createUnit("Scout", 100, 30);
        Unit knight = createUnit("Knight", 100, 20);
        Unit enemy = createUnit("Enemy", 20, 5);
        assignAttack(scout, null);
        assignAttack(knight, enemy);
        assignAttack(enemy, scout);

        simulator.simulate(new Army(List.of(scout, knight)), new Army(List.of(enemy)));

        assertEquals(List.of("Scout", "Enemy", "Knight"), battleLog);
        assertEquals(95, scout.getHealth());
        assertFalse(enemy.isAlive());
    }

    @Test
    void shouldStopBattleWhenNoProgressIsMade() {
        Unit player = createUnit("Player", 100, 20);
        Unit enemy = createUnit("Enemy", 100, 10);
        for (Unit unit : List.of(player, enemy)) {
            assignAction(unit, () -> {
                assertFalse(battleLog.contains(unit.getName()), "Начался второй пустой раунд");
                return null;
            });
        }

        assertTimeoutPreemptively(Duration.ofSeconds(2), () ->
                simulator.simulate(new Army(List.of(player)), new Army(List.of(enemy))));

        assertEquals(List.of("Player", "Enemy"), battleLog);
    }

    @Test
    void shouldHandleSimultaneousDeath() throws InterruptedException {
        Unit player = createUnit("Player", 100, 20);
        Unit enemy = createUnit("Enemy", 100, 10);
        assignAction(player, () -> {
            for (Unit unit : List.of(player, enemy)) {
                unit.setHealth(0);
                unit.setAlive(false);
            }
            return enemy;
        });
        assignAction(enemy, () -> fail("Погибшая цель совершила ход"));

        simulator.simulate(new Army(List.of(player)), new Army(List.of(enemy)));

        assertFalse(player.isAlive());
        assertFalse(enemy.isAlive());
        assertEquals(List.of("Player"), battleLog);
    }

    @Test
    void shouldLogEveryAttack() throws InterruptedException {
        Unit player = createUnit("Player", 100, 20);
        Unit enemy = createUnit("Enemy", 100, 10);
        assignAction(player, () -> {
            battleLog.add("Player attacks");
            return enemy;
        });
        assignAction(enemy, () -> {
            battleLog.add("Enemy attacks");
            return null;
        });
        simulator = new SimulateBattleImpl((attacker, target) -> {
            if (attacker == player) {
                assertSame(enemy, target);
            } else {
                assertSame(enemy, attacker);
                assertNull(target);
            }
            battleLog.add(attacker.getName() + " logged");
        });

        simulator.simulate(new Army(List.of(player)), new Army(List.of(enemy)));

        assertEquals(List.of("Player attacks", "Player logged", "Enemy attacks", "Enemy logged"), battleLog);
    }

    @Test
    void shouldHandleLargeArmies() {
        int armySize = 1000;
        List<Unit> players = new ArrayList<>();
        List<Unit> enemies = new ArrayList<>();
        List<String> expectedTurns = new ArrayList<>();
        for (int i = 0; i < armySize; i++) {
            int attack = armySize - i;
            Unit player = createUnit("Player " + i, armySize + 1, attack);
            Unit enemy = createUnit("Enemy " + i, 1, attack);
            assignAttack(player, enemy);
            assignAttack(enemy, player);
            players.add(player);
            enemies.add(enemy);

            expectedTurns.add(player.getName());
            if (i + 1 < armySize) {
                expectedTurns.add("Enemy " + (i + 1));
            }
        }

        assertTimeoutPreemptively(Duration.ofSeconds(5), () ->
                simulator.simulate(new Army(players), new Army(enemies)));

        assertTrue(players.stream().allMatch(Unit::isAlive));
        assertTrue(enemies.stream().noneMatch(Unit::isAlive));
        assertEquals(expectedTurns, battleLog);
    }

    @Test
    void shouldPropagateInterruptedException() {
        Unit player = createUnit("Player", 100, 20);
        Unit enemy = createUnit("Enemy", 100, 10);
        InterruptedException interruption = new InterruptedException("Attack interrupted");
        assignAction(player, () -> { throw interruption; });
        assignAttack(enemy, player);

        InterruptedException thrown = assertThrows(InterruptedException.class, () ->
                simulator.simulate(new Army(List.of(player)), new Army(List.of(enemy))));

        assertSame(interruption, thrown);
    }
}
