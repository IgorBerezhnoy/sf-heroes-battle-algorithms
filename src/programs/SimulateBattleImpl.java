package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import com.battle.heroes.army.Unit;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Queue;

public class SimulateBattleImpl implements SimulateBattle {
    private PrintBattleLog printBattleLog;

    public SimulateBattleImpl() {
        this((attacker, target) -> {});
    }

    SimulateBattleImpl(PrintBattleLog printBattleLog) {
        this.printBattleLog = printBattleLog;
    }


    @Override
    public void simulate(
            Army playerArmy,
            Army computerArmy
    ) throws InterruptedException {

        while (true) {
            Queue<Unit> playerQueue = createTurnQueue(playerArmy);
            Queue<Unit> computerQueue = createTurnQueue(computerArmy);

            int playerAliveCount = playerQueue.size();
            int computerAliveCount = computerQueue.size();

            if (playerAliveCount == 0 || computerAliveCount == 0) {
                return;
            }

            long healthBefore = getTotalHealth(playerArmy)
                    + getTotalHealth(computerArmy);

            boolean hasProgress = false;
            boolean isPlayerTurn = true;

            while (!playerQueue.isEmpty() || !computerQueue.isEmpty()) {

                Queue<Unit> currentQueue = isPlayerTurn
                        ? playerQueue
                        : computerQueue;

                Unit attacker = getNextAliveUnit(currentQueue);

                if (attacker == null) {
                    isPlayerTurn = !isPlayerTurn;
                    continue;
                }

                int oldX = attacker.getxCoordinate();
                int oldY = attacker.getyCoordinate();

                Unit target = performAttack(attacker);

                if (oldX != attacker.getxCoordinate()
                        || oldY != attacker.getyCoordinate()) {
                    hasProgress = true;
                }

                if (target != null && target != attacker && !target.isAlive()) {
                    if (isPlayerTurn) {
                        computerAliveCount--;
                    } else {
                        playerAliveCount--;
                    }

                    hasProgress = true;
                }

                if (!attacker.isAlive()) {
                    if (isPlayerTurn) {
                        playerAliveCount--;
                    } else {
                        computerAliveCount--;
                    }

                    hasProgress = true;
                }

                if (playerAliveCount == 0 || computerAliveCount == 0) {
                    return;
                }

                isPlayerTurn = !isPlayerTurn;
            }

            long healthAfter = getTotalHealth(playerArmy)
                    + getTotalHealth(computerArmy);

            if (!hasProgress && healthBefore == healthAfter) {
                return;
            }
        }
    }

    private Queue<Unit> createTurnQueue(Army army) {
        List<Unit> aliveUnits = new ArrayList<>();

        for (Unit unit : army.getUnits()) {
            if (unit.isAlive()) {
                aliveUnits.add(unit);
            }
        }

        aliveUnits.sort(
                Comparator.comparingInt(Unit::getBaseAttack).reversed()
        );


        return new ArrayDeque<>(aliveUnits);
    }

    private Unit getNextAliveUnit(Queue<Unit> queue) {
        while (!queue.isEmpty()) {
            Unit unit = queue.poll();

            if (unit.isAlive()) {
                return unit;
            }

        }
        return null;
    }

    private Unit performAttack(Unit attacker)
            throws InterruptedException {

        Unit target = attacker.getProgram().attack();

        printBattleLog.printBattleLog(attacker, target);

        return target;
    }

    private long getTotalHealth(Army army) {
        long totalHealth = 0;

        for (Unit unit : army.getUnits()) {
            if (unit.isAlive()) {
                totalHealth += unit.getHealth();
            }
        }

        return totalHealth;
    }
}