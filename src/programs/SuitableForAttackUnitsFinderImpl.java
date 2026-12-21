package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SuitableForAttackUnitsFinderImpl
        implements SuitableForAttackUnitsFinder {

    @Override
    public List<Unit> getSuitableUnits(
            List<List<Unit>> unitsByRow,
            boolean isLeftArmyTarget
    ) {
        List<Unit> result = new ArrayList<>();
        Set<String> occupied = new HashSet<>();

        int direction = isLeftArmyTarget ? 1 : -1;

        for (List<Unit> row : unitsByRow) {
            for (Unit unit : row) {
                if (!unit.isAlive()) continue;

                String key = unit.getxCoordinate() + "," + unit.getyCoordinate();

                occupied.add(key);
            }
        }

        for (List<Unit> row : unitsByRow) {
            for (Unit unit : row) {
                if (!unit.isAlive()) continue;

                int neighborX = unit.getxCoordinate() + direction;
                int neighborY = unit.getyCoordinate();

                String neighborKey = neighborX + "," + neighborY;

                if (!occupied.contains(neighborKey)) {
                    result.add(unit);
                }
            }
        }

        return result;
    }
}