package pinball;

import java.util.ArrayList;
import java.util.List;

/** Внутри трубы шар едет по заданному пути. На выходе снова действует физика. */
final class Rail {
    private final List<int[]> points = new ArrayList<>();
    private final double speed;
    private int next;
    final boolean orbit;

    private Rail(double speed, boolean orbit) {
        this.speed = speed;
        this.orbit = orbit;
    }

    private void add(int... coords) {
        for (int i = 0; i < coords.length; i += 2) {
            points.add(new int[]{coords[i], coords[i+1]});
        }
    }

    static Rail launch(double power) {
        Rail rail = new Rail(340 + 205 * power, false);
        int lane = power < 0.34 ? 2 : power < 0.68 ? 1 : 0;
        int x = Field.laneCenter(lane);
        rail.add(309,72, 305,51, 294,35, 283,27, 268,23, x+15,23, x+6,26, x,35, x,51);
        return rail;
    }

    static Rail casino(int lane) {
        Rail rail = new Rail(325, false);
        int x = Field.laneCenter(lane);
        rail.add(27,99, 24,71, 28,52, 39,36, 55,27, 72,23, x-15,23, x-6,26, x,35, x,51);
        return rail;
    }

    static Rail orbit(double entrySpeed) {
        Rail rail = new Rail(Math.max(280, entrySpeed), true);
        rail.add(282,68, 278,51, 267,36, 252,27, 235,23, 69,23,
                 52,27, 37,38, 27,53, 22,69, 23,83);
        return rail;
    }

    boolean advance(Ball ball, double dt) {
        double remaining = speed * dt;
        while (next < points.size()) {
            int[] target = points.get(next);
            double dx = target[0] - ball.x, dy = target[1] - ball.y;
            double distance = Math.hypot(dx, dy);
            if (distance > remaining) {
                ball.x += dx / distance * remaining;
                ball.y += dy / distance * remaining;
                return false;
            }
            ball.x = target[0];
            ball.y = target[1];
            remaining -= distance;
            next++;
        }
        return true;
    }
}
