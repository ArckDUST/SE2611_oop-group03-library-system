package pinball;

import java.util.ArrayList;
import java.util.List;

/** Карта стола. Художник и физика используют одни и те же координаты. */
final class Field {
    static final int[] DIVIDERS = {174, 201, 228, 255};
    static final int CENTER = 152, ORBIT_WALL = 269;
    static final int MOUTH_X = 41, MOUTH_Y = 133;
    static final int[][] STAR_SPOTS = {
        {68, 91}, {153, 95}, {232, 164}, {87, 179}, {106, 220},
        {152, 246}, {207, 214}, {244, 106}, {138, 205}, {178, 268}
    };

    static final class Wall {
        final int x1, y1, x2, y2, kick;

        Wall(int x1, int y1, int x2, int y2, int kick) {
            this.x1 = x1;
            this.y1 = y1;
            this.x2 = x2;
            this.y2 = y2;
            this.kick = kick;
        }
    }

    static final class Bumper {
        final int x, y, radius;
        double flash;

        Bumper(int x, int y, int radius) {
            this.x = x;
            this.y = y;
            this.radius = radius;
        }
    }

    final List<Wall> walls = new ArrayList<>();
    final Bumper[] bumpers = {
        new Bumper(110, 129, 13), new Bumper(203, 126, 13),
        new Bumper(158, 169, 13), new Bumper(43, 199, 7), new Bumper(261, 199, 7)
    };

    Field() {
        // Левая и правая стороны с открытым сливом внизу.
        path(106,301, 86,288, 16,267, 10,259, 10,68, 14,48, 27,29, 45,17,
             68,12, 236,12, 259,17, 277,29, 290,48, 294,68,
             294,259, 288,267, 218,288, 198,301);
        path(35,78, 35,68, 39,53, 50,41, 68,35, 141,35);
        path(269,139, 269,68, 265,53, 260,47);
        for (int x : DIVIDERS) path(x,61, x,86);
        for (int mirror : new int[]{1, -1}) {
            int a = CENTER - mirror * 98, b = CENTER - mirror * 48;
            path(a,222, a,257, b,277);
            walls.add(new Wall(b,277, a,222, 280));
        }
    }

    private void path(int... points) {
        for (int i = 0; i < points.length - 2; i += 2) {
            walls.add(new Wall(points[i], points[i+1], points[i+2], points[i+3], 0));
        }
    }

    static int laneCenter(int index) {
        return (DIVIDERS[index] + DIVIDERS[index + 1]) / 2;
    }
}
