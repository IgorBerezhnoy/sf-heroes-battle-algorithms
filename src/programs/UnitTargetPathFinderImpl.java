package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.List;
import java.util.ArrayDeque;
import java.util.Queue;
import java.util.ArrayList;
import java.util.Collections;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {
    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;

    private static final int[][] DIRECTIONS = {
            {0, -1},
            {0, 1},
            {-1, 0},
            {1, 0},
            {-1, -1},
            {1, -1},
            {-1, 1},
            {1, 1}
    };

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        Queue<Edge> queue = new ArrayDeque<>();

        boolean[][] visited = new boolean[WIDTH][HEIGHT];
        boolean[][] blocked = new boolean[WIDTH][HEIGHT];
        Edge[][] parent = new Edge[WIDTH][HEIGHT];

        for (Unit unit : existingUnitList) {
            if (!unit.isAlive()) continue;

            if (unit == attackUnit || unit == targetUnit) {
                continue;
            }

            int x = unit.getxCoordinate();
            int y = unit.getyCoordinate();

            blocked[x][y] = true;
        }

        int startX = attackUnit.getxCoordinate();
        int startY = attackUnit.getyCoordinate();

        int targetX = targetUnit.getxCoordinate();
        int targetY = targetUnit.getyCoordinate();

        queue.offer(new Edge(startX, startY));
        visited[startX][startY] = true;


        while (!queue.isEmpty() && !visited[targetX][targetY]) {
            Edge current = queue.poll();

            int x = current.getX();
            int y = current.getY();

            for (int[] direction : DIRECTIONS) {
                int nextX = x + direction[0];
                int nextY = y + direction[1];

                if (!isCellAvailable(nextX, nextY, blocked, visited)) {
                    continue;
                }

                visited[nextX][nextY] = true;
                parent[nextX][nextY] = current;

                queue.offer(new Edge(nextX, nextY));
            }
        }

        if (!visited[targetX][targetY]) {
            return new ArrayList<>();
        }

        return restorePath(parent, targetX, targetY);
    }

    private List<Edge> restorePath(
            Edge[][] parent,
            int targetX,
            int targetY
    ) {
        List<Edge> path = new ArrayList<>();

        Edge current = new Edge(targetX, targetY);

        while (current != null) {
            path.add(current);
            current = parent[current.getX()][current.getY()];
        }

        Collections.reverse(path);

        return path;
    }

    private boolean isCellAvailable(
            int x,
            int y,
            boolean[][] blocked,
            boolean[][] visited
    ) {
        return x >= 0 && x < WIDTH
                && y >= 0 && y < HEIGHT
                && !blocked[x][y]
                && !visited[x][y];
    }
}
