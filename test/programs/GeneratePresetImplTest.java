package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;

import static org.junit.jupiter.api.Assertions.*;

class GeneratePresetImplTest {

    private final GeneratePresetImpl generator =
            new GeneratePresetImpl();

    private Unit createUnit(
            String type,
            int health,
            int attack,
            int cost
    ) {
        return new Unit(
                type,
                type,
                health,
                attack,
                cost,
                "Close combat",
                Map.of(),
                Map.of(),
                0,
                0
        );
    }

    private List<Unit> unitList;

    @BeforeEach
    void setUp() {
        unitList = List.of(
                createUnit("Knight", 30, 5, 50),
                createUnit("Swordsman", 20, 4, 40),
                createUnit("Pikeman", 15, 3, 30),
                createUnit("Archer", 10, 2, 20)
        );
    }

    @Test
    void shouldReturnEmptyArmyWhenUnitListIsEmpty() {
        Army army = generator.generate(List.of(), 1500);

        assertNotNull(army);
        assertTrue(army.getUnits().isEmpty());
        assertEquals(0, army.getPoints());
    }

    @Test
    void shouldReturnEmptyArmyWhenBudgetIsZero() {
        Army army = generator.generate(unitList, 0);

        assertNotNull(army);
        assertTrue(army.getUnits().isEmpty());
        assertEquals(0, army.getPoints());
    }

    @Test
    void shouldReturnEmptyArmyWhenBudgetIsInsufficient() {
        Army army = generator.generate(unitList, 19);

        assertNotNull(army);
        assertTrue(army.getUnits().isEmpty());
        assertEquals(0, army.getPoints());
    }

    @Test
    void shouldBuySingleUnitWhenBudgetMatchesCost() {
        Army army = generator.generate(unitList, 20);

        assertNotNull(army);
        assertEquals(20, army.getPoints());
        assertEquals(1, army.getUnits().size());
        assertEquals("Archer", army.getUnits().getFirst().getUnitType());
    }

    @Test
    void shouldNotExceedMaxUnitsPerType() {
        Unit knight = createUnit("Knight", 30, 5, 50);

        Army army = generator.generate(List.of(knight), 10000);

        assertEquals(11, army.getUnits().size());
        assertEquals(550, army.getPoints());
    }

    @Test
    void shouldPrioritizeHigherAttackEfficiency() {
        Unit knight = createUnit("Knight", 100, 10, 50);
        Unit archer = createUnit("Archer", 20, 20, 50);

        Army army = generator.generate(List.of(knight, archer), 50);

        assertEquals(1, army.getUnits().size());
        assertEquals("Archer", army.getUnits().getFirst().getUnitType());
    }

    @Test
    void shouldPrioritizeHealthWhenAttackEfficiencyIsEqual() {
        Unit knight = createUnit("Knight", 100, 10, 50);
        Unit archer = createUnit("Archer", 20, 10, 50);

        Army army = generator.generate(List.of(archer, knight), 50);

        assertEquals(1, army.getUnits().size());
        assertEquals("Knight", army.getUnits().getFirst().getUnitType());

    }

    @Test
    void shouldCalculateTotalArmyPointsCorrectly() {
        int maxPoints = 1499;
        Army army = generator.generate(unitList, maxPoints);

        int totalCost = army.getUnits().stream().mapToInt(Unit::getCost).sum();
        assertTrue(totalCost > 0);
        assertEquals(totalCost, army.getPoints());
        assertTrue(totalCost <= maxPoints);
    }

    @Test
    void shouldAssignUniqueCoordinates() {
        Army army = generator.generate(unitList, 2000);
        Set<List<Integer>> coordinates = new HashSet<>();

        assertFalse(army.getUnits().isEmpty());
        for (Unit unit : army.getUnits()) {
            int x = unit.getxCoordinate();
            int y = unit.getyCoordinate();
            assertTrue(x >= 0 && x <= 2, "X вне поля: " + x);
            assertTrue(y >= 0 && y <= 20, "Y вне поля: " + y);
            assertTrue(coordinates.add(List.of(x, y)), "Повтор координат: " + x + ", " + y);
        }
    }

    @Test
    void shouldGenerateUniqueUnitNames() {
        Army army = generator.generate(unitList, 1500);
        Set<String> names = new HashSet<>();

        assertFalse(army.getUnits().isEmpty());
        for (Unit unit : army.getUnits()) {
            String name = unit.getName();
            assertTrue(name.matches(unit.getUnitType() + " [1-9][0-9]*"), name);
            assertTrue(names.add(name), "Повтор имени: " + name);
        }
    }

    @Test
    void shouldCreateIndependentUnitInstances() {
        Unit template = createUnit("Knight", 30, 5, 50);
        template.setAttackBonuses(Map.of("Archer", 1.5));
        template.setDefenceBonuses(Map.of("Pikeman", 1.2));

        Army army = generator.generate(List.of(template), 100);
        assertEquals(2, army.getUnits().size());
        Unit first = army.getUnits().getFirst();
        Unit second = army.getUnits().getLast();
        assertNotSame(first, second);
        assertNotSame(template, first);
        assertNotSame(template, second);

        first.setHealth(1);
        first.getAttackBonuses().put("Archer", 2.0);
        first.getDefenceBonuses().put("Pikeman", 3.0);

        for (Unit unchanged : List.of(second, template)) {
            assertEquals(30, unchanged.getHealth());
            assertEquals(Map.of("Archer", 1.5), unchanged.getAttackBonuses());
            assertEquals(Map.of("Pikeman", 1.2), unchanged.getDefenceBonuses());
        }
        assertNotSame(template.getAttackBonuses(), second.getAttackBonuses());
        assertNotSame(template.getDefenceBonuses(), second.getDefenceBonuses());
    }

    @Test
    void shouldGenerateArmyWithRealGameParameters() {
        Army army = generator.generate(unitList, 1500);

        Map<String, Integer> counts = new HashMap<>();
        for (Unit unit : army.getUnits()) {
            counts.merge(unit.getUnitType(), 1, Integer::sum);
        }
        assertEquals(Map.of("Knight", 11, "Swordsman", 11, "Pikeman", 11, "Archer", 9), counts);
        assertEquals(42, army.getUnits().size());
        assertEquals(1500, army.getPoints());
    }

    @Test
    void shouldPrioritizeAttackToCostRatioOverRawAttack() {
        Unit knight = createUnit("Knight", 100, 10, 50);
        Unit archer = createUnit("Archer", 20, 8, 30);

        Army army = generator.generate(List.of(knight, archer), 50);

        assertEquals(1, army.getUnits().size());
        assertEquals("Archer", army.getUnits().getFirst().getUnitType());
    }

    @Test
    void shouldPrioritizeHealthToCostRatioOverRawHealth() {
        Unit knight = createUnit("Knight", 80, 10, 50);
        Unit archer = createUnit("Archer", 60, 6, 30);

        Army army = generator.generate(List.of(knight, archer), 50);

        assertEquals(1, army.getUnits().size());
        assertEquals("Archer", army.getUnits().getFirst().getUnitType());
    }
}
