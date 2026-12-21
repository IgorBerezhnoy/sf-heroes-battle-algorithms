package programs;

import com.battle.heroes.army.Unit;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;

class SuitableForAttackUnitsFinderImplTest {

    private final SuitableForAttackUnitsFinderImpl finder =
            new SuitableForAttackUnitsFinderImpl();

    private Unit createUnit(int x, int y, boolean isAlive) {
        Unit unit = new Unit(
                "Knight " + x + "-" + y,
                "Knight",
                100,
                20,
                50,
                "melee",
                Map.of(),
                Map.of(),
                x,
                y
        );

        unit.setAlive(isAlive);

        return unit;
    }

    @Test
    void shouldReturnEmptyListWhenArmyIsEmpty() {
        List<List<Unit>> unitsByRow = List.of(
                List.of(),
                List.of(),
                List.of()
        );

        List<Unit> result = finder.getSuitableUnits(unitsByRow, true);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnSingleAliveUnit() {
        Unit unit = createUnit(0, 0, true);

        List<List<Unit>> unitsByRow = List.of(
                List.of(unit),
                List.of(),
                List.of()
        );

        List<Unit> result = finder.getSuitableUnits(unitsByRow, true);

        assertEquals(1, result.size());
        assertTrue(result.contains(unit));
    }

    @Test
    void shouldIgnoreDeadUnit() {
        Unit unit = createUnit(0, 0, false);

        List<List<Unit>> unitsByRow = List.of(
                List.of(unit),
                List.of(),
                List.of()
        );


        List<Unit> result = finder.getSuitableUnits(unitsByRow, true);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldExcludeUnitBlockedFromRight() {

        Unit unitA = createUnit(0, 0, true);
        Unit unitB = createUnit(1, 0, true);

        List<List<Unit>> unitsByRow = List.of(
                List.of(unitA),
                List.of(unitB),
                List.of()
        );


        List<Unit> result = finder.getSuitableUnits(unitsByRow, true);
        assertEquals(1, result.size());
        assertTrue(result.contains(unitB));
    }


    @Test
    void shouldExcludeUnitBlockedFromLeft() {
        Unit unitA = createUnit(1, 0, true);
        Unit unitB = createUnit(2, 0, true);

        List<List<Unit>> unitsByRow = List.of(
                List.of(unitA),
                List.of(unitB),
                List.of()
        );


        List<Unit> result = finder.getSuitableUnits(unitsByRow, false);
        assertEquals(1, result.size());
        assertTrue(result.contains(unitA));
    }

    @Test
    void shouldReturnBothUnitsWhenGapBetweenThem() {
        Unit unitA = createUnit(0, 0, true);
        Unit unitB = createUnit(2, 0, true);

        List<List<Unit>> unitsByRow = List.of(
                List.of(unitA),
                List.of(),
                List.of(unitB)
        );


        List<Unit> result = finder.getSuitableUnits(unitsByRow, true);
        assertEquals(2, result.size());
        assertTrue(result.contains(unitA));
        assertTrue(result.contains(unitB));
    }

    @Test
    void shouldIgnoreDeadBlockingUnit() {
        Unit unitA = createUnit(0, 0, true);
        Unit unitB = createUnit(1, 0, false);

        List<List<Unit>> unitsByRow = List.of(
                List.of(unitA),
                List.of(unitB),
                List.of()
        );


        List<Unit> result = finder.getSuitableUnits(unitsByRow, true);
        assertEquals(1, result.size());
        assertTrue(result.contains(unitA));
    }

    @Test
    void shouldNotBlockDiagonalUnits() {
        Unit unitA = createUnit(0, 0, true);
        Unit unitB = createUnit(1, 1, true);

        List<List<Unit>> unitsByRow = List.of(
                List.of(unitA),
                List.of(unitB),
                List.of()
        );


        List<Unit> result = finder.getSuitableUnits(unitsByRow, true);
        assertEquals(2, result.size());
        assertTrue(result.contains(unitA));
        assertTrue(result.contains(unitB));
    }

    @Test
    void shouldReturnEmptyListWhenAllUnitsAreDead() {
        Unit unitA = createUnit(0, 0, false);
        Unit unitB = createUnit(1, 0, false);
        Unit unitC = createUnit(2, 0, false);

        List<List<Unit>> unitsByRow = List.of(
                List.of(unitA),
                List.of(unitB),
                List.of(unitC)
        );


        List<Unit> result = finder.getSuitableUnits(unitsByRow, true);
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnSuitableUnitsForComplexFormation() {
        Unit a = createUnit(0, 0, true);
        Unit b = createUnit(1, 0, true);
        Unit c = createUnit(2, 0, true);
        Unit d = createUnit(0, 1, true);
        Unit e = createUnit(2, 1, true);
        Unit f = createUnit(0, 2, true);
        Unit g = createUnit(1, 2, true);
        Unit h = createUnit(1, 3, true);
        Unit i = createUnit(2, 3, true);
        Unit j = createUnit(0, 4, true);

        List<List<Unit>> unitsByRow = List.of(
                List.of(a, d, f, j),
                List.of(b, g, h),
                List.of(c, e, i)
        );

        List<Unit> result = finder.getSuitableUnits(unitsByRow, true);

        List<Unit> expected = List.of(c, d, e, g, i, j);

        assertEquals(expected.size(), result.size());
        assertTrue(result.containsAll(expected));
    }

}