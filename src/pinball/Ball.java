package pinball;

public final class Ball {
    static final int RADIUS = 4;
    double x, y;
    double vx, vy;

    void place(double x, double y, double vx, double vy) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
    }

    void move(double dt) {
        vy += Settings.GRAVITY * dt;
        // Небольшая потеря скорости при качении.
        vx *= 1 - 0.09 * dt;
        vy *= 1 - 0.09 * dt;
        limitSpeed();
        x += vx * dt;
        y += vy * dt;
    }

    void limitSpeed() {
        double speed = Math.hypot(vx, vy);
        if (speed > Settings.MAX_SPEED) {
            vx *= Settings.MAX_SPEED / speed;
            vy *= Settings.MAX_SPEED / speed;
        }
    }
}
