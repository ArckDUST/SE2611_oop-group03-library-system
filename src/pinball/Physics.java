package pinball;

/** Шар сталкивается с окружностями и отрезками с круглыми концами. */
final class Physics {
    private Physics() {}

    // Находим ближайшую точку отрезка. t = 0 соответствует началу, t = 1 концу.
    static double projection(Ball b, double x, double y, double dx, double dy) {
        double t = ((b.x - x) * dx + (b.y - y) * dy) / (dx * dx + dy * dy);
        return Math.max(0, Math.min(1, t));
    }

    static double wall(Ball b, Field.Wall w) {
        double dx = w.x2 - w.x1, dy = w.y2 - w.y1;
        double t = projection(b, w.x1, w.y1, dx, dy);
        return bounce(b, w.x1 + t * dx, w.y1 + t * dy, 2, 0, 0, 0.72, w.kick);
    }

    // Возвращаем скорость сближения, чтобы отличить сильный удар от качения.
    static double bounce(Ball b, double x, double y, double radius,
                         double surfaceVx, double surfaceVy, double elasticity, double kick) {
        double dx = b.x - x, dy = b.y - y;
        double gap = radius + Ball.RADIUS;
        double squared = dx * dx + dy * dy;
        if (squared >= gap * gap) return 0;
        double distance = Math.sqrt(squared);

        // Нормаль — единичная стрелка от препятствия к центру шара.
        double nx = distance == 0 ? 0 : dx / distance;
        double ny = distance == 0 ? -1 : dy / distance;
        b.x = x + nx * gap;
        b.y = y + ny * gap;

        // Отражаем только ту часть скорости, которая направлена к препятствию.
        double approach = (surfaceVx - b.vx) * nx + (surfaceVy - b.vy) * ny;
        if (approach <= 0) return 0;
        double rebound = approach * elasticity;
        if (approach > 6) rebound = Math.max(rebound, kick);
        b.vx += (approach + rebound) * nx;
        b.vy += (approach + rebound) * ny;
        b.limitSpeed();
        return approach;
    }
}
