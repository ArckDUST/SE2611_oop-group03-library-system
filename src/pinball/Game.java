package pinball;

import java.util.Random;

import static pinball.Settings.*;

final class Game {
    enum State { READY, RAIL, PLAY, CASINO, LOST, OVER }

    final Field field = new Field();
    final Ball ball = new Ball();
    final Flipper left = new Flipper(106, 1), right = new Flipper(198, -1);
    final Casino casino = new Casino();
    final boolean[] lights = new boolean[3];
    final Sound sound;
    private final Random random = new Random();

    State state;
    Rail rail;
    long score;
    int balls, multiplier;
    boolean paused, leftHeld, rightHeld, charging;
    double power, time, lightShow, starWait, starTime, saveFlash;
    int starX, starY;
    String message = "";
    double messageTime;
    private double lostTime, wallCooldown, tubeCooldown, stuckTime;
    private int lastLane = -1;

    Game(Sound sound) {
        this.sound = sound;
        restart();
    }

    void restart() {
        score = 0;
        balls = START_BALLS;
        time = saveFlash = 0;
        paused = false;
        prepareBall();
    }

    private void prepareBall() {
        state = State.READY;
        ball.place(LAUNCH_X, LAUNCH_Y, 0, 0);
        multiplier = 1;
        clearLights();
        lastLane = -1;
        stuckTime = starTime = lightShow = messageTime = tubeCooldown = 0;
        scheduleStar();
        releaseControls();
        left.angle = right.angle = Flipper.REST;
    }

    void releaseControls() {
        leftHeld = rightHeld = charging = false;
        power = 0;
        if (state == State.READY) ball.y = LAUNCH_Y;
    }

    void pause() {
        if (state != State.OVER) paused = !paused;
        releaseControls();
    }

    void launch() {
        if (paused || !charging || state != State.READY) return;
        charging = false;
        rail = Rail.launch(power);
        state = State.RAIL;
        sound.play(Sound.FX.LAUNCH);
    }

    // Вызывается через равные интервалы времени независимо от частоты отрисовки.
    void update(double dt) {
        if (paused || state == State.OVER) return;
        time += dt;
        messageTime -= dt;
        saveFlash -= dt;
        lightShow -= dt;
        for (Field.Bumper bumper : field.bumpers) bumper.flash -= dt;
        left.update(leftHeld, dt);
        right.update(rightHeld, dt);

        switch (state) {
            case READY:
                if (charging) power = Math.min(1, power + dt / 1.15);
                ball.y = LAUNCH_Y + 17 * power;
                break;
            case RAIL:
                if (rail.advance(ball, dt)) {
                    state = State.PLAY;
                    if (rail.orbit) {
                        ball.vx = 115 + random.nextDouble() * 32;
                        ball.vy = 147;
                    } else {
                        ball.vx = random.nextDouble() * 30 - 15;
                        ball.vy = 110;
                    }
                }
                break;
            case PLAY: play(dt); break;
            case CASINO: spin(dt); break;
            case LOST:
                lostTime -= dt;
                if (lostTime <= 0) prepareBall();
                break;
            default: break;
        }
    }

    private void play(double dt) {
        wallCooldown -= dt;
        tubeCooldown -= dt;
        updateStar(dt);
        double oldY = ball.y;
        ball.move(dt);

        if (ball.x > Field.ORBIT_WALL && ball.y <= 138 && ball.vy < 0 && oldY > 138) {
            rail = Rail.orbit(Math.hypot(ball.vx, ball.vy));
            state = State.RAIL;
            sound.play(Sound.FX.ORBIT);
            return;
        }
        if (tubeCooldown <= 0 && ball.vy < 0 &&
            Math.hypot(ball.x - Field.MOUTH_X, ball.y - Field.MOUTH_Y) < 13) {
            ball.place(Field.MOUTH_X, Field.MOUTH_Y, 0, 0);
            casino.spin(random);
            state = State.CASINO;
            sound.play(Sound.FX.ORBIT);
            return;
        }

        collide();
        // Проход засчитывается в обе стороны при пересечении середины.
        if ((oldY < 74) != (ball.y < 74)) {
            for (int i = 0; i < 3; i++) {
                if (Math.abs(ball.x - Field.laneCenter(i)) < 12) light(i);
            }
        }
        if (ball.y < 55 || ball.y > 92) lastLane = -1;

        // Мягкий толчок, если шар уравновесился ровно на вершине стойки.
        boolean trappedOnPurpose = ball.y >= 277 && (ball.x < Field.CENTER ? leftHeld : rightHeld);
        if (Math.hypot(ball.vx, ball.vy) < 9 && !trappedOnPurpose) {
            stuckTime += dt;
            if (stuckTime > 1.25) {
                ball.vx = ball.x < Field.CENTER ? 85 : -85;
                ball.vy = -115;
                stuckTime = 0;
            }
        } else stuckTime = 0;

        // Невидимая V-образная граница под флипперами. Не даём шару
        // вылететь за край окна, если он скользнул под лопаткой вбок.
        if (ball.y > 337 - Math.abs(ball.x - Field.CENTER) * 0.445) {
            balls--;
            state = balls > 0 ? State.LOST : State.OVER;
            lostTime = 1.3;
            releaseControls();
            sound.play(Sound.FX.DRAIN);
        }
    }

    private void collide() {
        for (Field.Wall w : field.walls) {
            double impact = Physics.wall(ball, w);
            if (impact > 30 && w.kick > 0) {
                award(150, true);
                sound.play(Sound.FX.BUMP);
            } else if (impact > 90 && wallCooldown <= 0) {
                sound.play(Sound.FX.TICK);
                wallCooldown = 0.09;
            }
        }
        for (Field.Bumper b : field.bumpers) {
            double hit = Physics.bounce(ball, b.x, b.y, b.radius, 0, 0, 0.92, 302);
            if (hit > 6 && b.flash <= 0) {
                b.flash = 0.13;
                award(b.radius > 10 ? 500 : 250, true);
                sound.play(Sound.FX.BUMP);
            }
        }
        left.hit(ball);
        right.hit(ball);
    }

    void light(int index) {
        if (lights[index] || lastLane == index) return;
        lastLane = index;
        lights[index] = true;
        int amount = (index + 1) * 1000;
        show("+" + amount * multiplier);
        award(amount, true);
        sound.play(Sound.FX.LIGHT);
        if (lights[0] && lights[1] && lights[2]) {
            multiplier++;
            clearLights();
            lightShow = 0.65;
            show("BONUS X" + multiplier);
            sound.play(Sound.FX.BONUS);
        }
    }

    private void clearLights() {
        for (int i = 0; i < lights.length; i++) lights[i] = false;
    }

    void award(int points, boolean useMultiplier) {
        long before = score / EXTRA_BALL;
        score += (long) points * (useMultiplier ? multiplier : 1);
        // Джекпот может пересечь сразу четыре порога.
        int extra = (int) (score / EXTRA_BALL - before);
        if (extra > 0) {
            balls += extra;
            saveFlash = 2;
            sound.play(Sound.FX.BONUS);
        }
    }

    private void show(String text) {
        message = text;
        messageTime = 1.05;
    }

    private void scheduleStar() {
        starWait = STAR_WAIT_MIN + random.nextDouble() * STAR_WAIT_RANGE;
    }

    private void updateStar(double dt) {
        if (starTime <= 0) {
            starWait -= dt;
            if (starWait <= 0) {
                int[] spot = Field.STAR_SPOTS[random.nextInt(Field.STAR_SPOTS.length)];
                starX = spot[0];
                starY = spot[1];
                starTime = STAR_LIFETIME;
                sound.play(Sound.FX.LIGHT);
            }
            return;
        }
        starTime -= dt;
        if (Math.hypot(ball.x - starX, ball.y - starY) < 12) {
            award(STAR_POINTS, true);
            show("+" + STAR_POINTS * multiplier);
            starTime = 0;
            sound.play(Sound.FX.BONUS);
        }
        if (starTime <= 0) scheduleStar();
    }

    private void spin(double dt) {
        int stopped = casino.stopped();
        int tick = (int) (casino.time * 12);
        casino.time += dt;
        if (casino.stopped() != stopped) {
            sound.play(Sound.FX.LIGHT);
            if (casino.stopped() == 3) {
                award(casino.result.prize, false);
                if (casino.result == Casino.Result.SKULLS) sound.play(Sound.FX.DRAIN);
                else if (casino.result.prize > 0) sound.play(Sound.FX.BONUS);
            }
        } else if (stopped < 3 && (int) (casino.time * 12) != tick) {
            sound.play(Sound.FX.TICK);
        }
        if (casino.time < Casino.DURATION) return;
        if (casino.result == Casino.Result.SKULLS) {
            // За ~0.3 с шар пройдёт между опущенными флипперами.
            ball.place(Field.MOUTH_X, Field.MOUTH_Y, 355, 544);
            state = State.PLAY;
            tubeCooldown = 0.2;
            sound.play(Sound.FX.LAUNCH);
        } else {
            rail = Rail.casino(random.nextInt(3));
            state = State.RAIL;
            sound.play(Sound.FX.ORBIT);
        }
    }
}
