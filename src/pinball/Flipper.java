package pinball;

final class Flipper {
    static final double REST = Math.toRadians(26);
    static final double RAISED = Math.toRadians(-32);
    static final int LENGTH = 39, Y = 301;
    final int x, side; // +1 у левого флиппера, -1 у правого
    double angle = REST;
    double angularSpeed;

    Flipper(int x, int side) {
        this.x = x;
        this.side = side;
    }

    double tipX() { return x + side * LENGTH * Math.cos(angle); }
    double tipY() { return Y + LENGTH * Math.sin(angle); }

    void update(boolean held, double dt) {
        double old = angle;
        if (held) angle = Math.max(RAISED, angle - 10.8 * dt);
        else angle = Math.min(REST, angle + 7 * dt);
        angularSpeed = side * (angle - old) / dt;
    }

    double hit(Ball b) {
        double dx = tipX() - x, dy = tipY() - Y;
        double t = Physics.projection(b, x, Y, dx, dy);
        // Чем дальше от оси, тем быстрее движется точка удара.
        double vx = -angularSpeed * t * dy;
        double vy = angularSpeed * t * dx;
        return Physics.bounce(b, x + t * dx, Y + t * dy, 4, vx, vy, 0.63, 0);
    }
}
