package pinball;

/** Все расстояния в пикселях поля, время в секундах, углы в радианах. */
public final class Settings {
    private Settings() {}

    public static final int TABLE = 324, PANEL = 120, HEIGHT = 352;
    public static final int WIDTH = TABLE + 2 * PANEL;
    public static final double STEP = 1.0 / 240; // четыре шага физики за кадр при 60 FPS
    public static final double GRAVITY = 350;
    public static final double MAX_SPEED = 690;
    public static final int START_BALLS = 3;
    public static final int EXTRA_BALL = 50_000;
    public static final int STAR_POINTS = 5_000;
    public static final int STAR_WAIT_MIN = 17;
    public static final int STAR_WAIT_RANGE = 18;
    public static final double STAR_LIFETIME = 9;
    public static final int LAUNCH_X = 309, LAUNCH_Y = 302;
}
