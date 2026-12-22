package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class UnitTargetPathFinderImplTest {

    private final UnitTargetPathFinderImpl finder =
            new UnitTargetPathFinderImpl();

    private Unit createUnit(int x, int y) {
        return new Unit(
                "Knight " + x + "-" + y,
                "Knight",
                100,
                20,
                50,
                "Close combat",
                Map.of(),
                Map.of(),
                x,
                y
        );
    }

    private void assertEdge(Edge edge, int x, int y) {
        assertEquals(x, edge.getX());
        assertEquals(y, edge.getY());
    }

    @Test
    void shouldReturnSingleCellWhenStartEqualsTarget() {
        Unit unit = createUnit(5, 5);

        List<Edge> path = finder.getTargetPath(
                unit,
                unit,
                List.of(unit)
        );

        assertEquals(1, path.size());
        assertEdge(path.getFirst(), 5, 5);
    }

    @Test
    void shouldFindPathToAdjacentUnit() {
        Unit attacker = createUnit(0, 0);
        Unit target = createUnit(1, 0);

        List<Edge> path = finder.getTargetPath(
                attacker,
                target,
                List.of(attacker, target)
        );

        assertEquals(2, path.size());
        assertEdge(path.getFirst(), 0, 0);
        assertEdge(path.getLast(), 1, 0);
    }

    @Test
    void shouldFindShortestHorizontalPath() {
        Unit attacker = createUnit(0, 0);
        Unit target = createUnit(4, 0);

        List<Edge> path = finder.getTargetPath(
                attacker,
                target,
                List.of(attacker, target)
        );


        assertEquals(5, path.size());
        assertEdge(path.getFirst(), 0, 0);
        assertEdge(path.getLast(), 4, 0);
    }

    @Test
    void shouldFindShortestDiagonalPath() {
        Unit attacker = createUnit(0, 0);
        Unit target = createUnit(2, 2);

        List<Edge> path = finder.getTargetPath(
                attacker,
                target,
                List.of(attacker, target)
        );

        assertEquals(3, path.size());

        assertEdge(path.getFirst(), 0, 0);
        assertEdge(path.get(1), 1, 1);
        assertEdge(path.getLast(), 2, 2);
    }

    private void assertValidPath(List<Edge> path, Unit attacker, Unit target, List<Unit> units) {
        assertFalse(path.isEmpty());
        assertEdge(path.getFirst(), attacker.getxCoordinate(), attacker.getyCoordinate());
        assertEdge(path.getLast(), target.getxCoordinate(), target.getyCoordinate());

        boolean[][] visited = new boolean[27][21];
        Edge previous = null;
        for (Edge cell : path) {
            int x = cell.getX();
            int y = cell.getY();
            assertTrue(x >= 0 && x < 27 && y >= 0 && y < 21, "За границей поля: " + x + ", " + y);
            assertFalse(visited[x][y], "Повтор клетки: " + x + ", " + y);
            visited[x][y] = true;

            if (previous != null) {
                int dx = Math.abs(x - previous.getX());
                int dy = Math.abs(y - previous.getY());
                assertEquals(1, Math.max(dx, dy), "Недопустимый шаг в " + x + ", " + y);
            }
            previous = cell;
        }

        for (Unit unit : units) {
            if (unit.isAlive() && unit != attacker && unit != target) {
                assertFalse(visited[unit.getxCoordinate()][unit.getyCoordinate()], unit.getName());
            }
        }
    }

    private void surround(Unit center, List<Unit> units) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (dx != 0 || dy != 0) {
                    units.add(createUnit(center.getxCoordinate() + dx, center.getyCoordinate() + dy));
                }
            }
        }
    }

    @Test
    void shouldFindShortestVerticalPath() {
        Unit attacker = createUnit(0, 0);
        Unit target = createUnit(0, 5);
        List<Unit> units = List.of(attacker, target);

        List<Edge> path = finder.getTargetPath(attacker, target, units);

        assertEquals(6, path.size());
        assertValidPath(path, attacker, target, units);
    }

    @Test
    void shouldAvoidSingleObstacle() {
        Unit attacker = createUnit(0, 0);
        Unit target = createUnit(2, 2);
        List<Unit> units = List.of(attacker, target, createUnit(1, 1));

        List<Edge> path = finder.getTargetPath(attacker, target, units);

        assertEquals(4, path.size());
        assertValidPath(path, attacker, target, units);
    }

    @Test
    void shouldAvoidMultipleObstacles() {
        Unit attacker = createUnit(0, 0);
        Unit target = createUnit(4, 0);
        List<Unit> units = List.of(
                attacker, target,
                createUnit(2, 0),
                createUnit(2, 1),
                createUnit(2, 2)
        );

        List<Edge> path = finder.getTargetPath(attacker, target, units);

        assertEquals(7, path.size());
        assertValidPath(path, attacker, target, units);
    }

    @Test
    void shouldReturnEmptyPathWhenTargetIsSurrounded() {
        Unit attacker = createUnit(1, 1);
        Unit target = createUnit(5, 5);
        List<Unit> units = new ArrayList<>(List.of(attacker, target));
        surround(target, units);

        List<Edge> path = finder.getTargetPath(attacker, target, units);

        assertTrue(path.isEmpty());
    }

    @Test
    void shouldReturnEmptyPathWhenAttackerIsSurrounded() {
        Unit attacker = createUnit(1, 1);
        Unit target = createUnit(5, 5);
        List<Unit> units = new ArrayList<>(List.of(attacker, target));
        surround(attacker, units);

        List<Edge> path = finder.getTargetPath(attacker, target, units);

        assertTrue(path.isEmpty());
    }

    @Test
    void shouldIgnoreDeadUnits() {
        Unit attacker = createUnit(0, 0);
        Unit target = createUnit(2, 2);
        Unit deadUnit = createUnit(1, 1);
        deadUnit.setAlive(false);
        List<Unit> units = List.of(attacker, target, deadUnit);

        List<Edge> path = finder.getTargetPath(attacker, target, units);

        assertEquals(3, path.size());
        assertValidPath(path, attacker, target, units);
        assertEdge(path.get(1), 1, 1);
    }

    @Test
    void shouldFindPathBetweenOppositeCorners() {
        Unit attacker = createUnit(0, 0);
        Unit target = createUnit(26, 20);
        List<Unit> units = List.of(attacker, target);

        List<Edge> path = finder.getTargetPath(attacker, target, units);

        assertEquals(27, path.size());
        assertValidPath(path, attacker, target, units);
    }

    @Test
    void shouldReturnValidPathWithoutRepeatedCells() {
        Unit attacker = createUnit(0, 0);
        Unit target = createUnit(8, 2);
        List<Unit> units = List.of(
                attacker, target,
                createUnit(2, 0),
                createUnit(2, 1),
                createUnit(2, 2),
                createUnit(2, 3),
                createUnit(5, 2),
                createUnit(5, 3),
                createUnit(5, 4),
                createUnit(5, 5)
        );

        List<Edge> path = finder.getTargetPath(attacker, target, units);

        assertValidPath(path, attacker, target, units);
    }
}
