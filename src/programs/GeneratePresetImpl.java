package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class GeneratePresetImpl implements GeneratePreset {
    private static final int MAX_UNITS_PER_TYPE = 11;
    private static final int FIELD_HEIGHT = 21;
    private static final int FRONT_COLUMN = 2;

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        List<Unit> sortedUnits = new ArrayList<>(unitList);
        sortedUnits.removeIf(unit -> unit.getCost() <= 0);

        sortedUnits.sort(this::compareEfficiency);

        List<Unit> armyUnits = new ArrayList<>();
        int remainingPoints = maxPoints;

        for (Unit template : sortedUnits) {
            if (remainingPoints == 0) break;
            int cost = template.getCost();

            int affordableCount = remainingPoints / cost;
            int count = Math.min(MAX_UNITS_PER_TYPE, affordableCount);

            for (int i = 0; i < count; i++) {
                Unit unit = createUnit(template, i + 1);
                armyUnits.add(unit);
            }

            remainingPoints -= count * cost;
        }

        placeUnits(armyUnits);

        Army army = new Army(armyUnits);

        army.setPoints(maxPoints - remainingPoints);

        return army;
    }

    private Unit createUnit(Unit template, int number) {
        String name = template.getUnitType() + " " + number;

        return new Unit(
                name,
                template.getUnitType(),
                template.getHealth(),
                template.getBaseAttack(),
                template.getCost(),
                template.getAttackType(),
                new HashMap<>(template.getAttackBonuses()),
                new HashMap<>(template.getDefenceBonuses()),
                0,
                0
        );
    }

    private void placeUnits(List<Unit> units) {
        for (int i = 0; i < units.size(); i++) {
            Unit unit = units.get(i);

            int x = FRONT_COLUMN - i / FIELD_HEIGHT;
            int y = i % FIELD_HEIGHT;

            unit.setxCoordinate(x);
            unit.setyCoordinate(y);
        }
    }

    private int compareEfficiency(Unit a, Unit b) {
        double attackA = (double) a.getBaseAttack() / a.getCost();
        double attackB = (double) b.getBaseAttack() / b.getCost();

        int attackCompare = Double.compare(attackB, attackA);

        if (attackCompare != 0) {
            return attackCompare;
        }

        double healthA = (double) a.getHealth() / a.getCost();
        double healthB = (double) b.getHealth() / b.getCost();

        return Double.compare(healthB, healthA);
    }
}