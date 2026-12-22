package pinball;

import java.util.Random;

/** Сначала выбираем исход с заданным шансом, потом показываем его на барабанах. */
final class Casino {
    enum Icon { CHERRY, LEMON, BELL, STAR, GEM, SEVEN, SKULL }

    enum Result {
        MISS(0, 420), PAIR(1_000, 240), CHERRIES(5_000, 120),
        LEMONS(10_000, 60), BELLS(25_000, 30), STARS(50_000, 15),
        GEMS(100_000, 10), JACKPOT(200_000, 5), SKULLS(0, 100);

        final int prize, weight; // вес в тысячных долях
        Result(int prize, int weight) {
            this.prize = prize;
            this.weight = weight;
        }
    }

    static final double DURATION = 3.15;
    final Icon[] reels = new Icon[3];
    Result result;
    double time;

    void spin(Random random) {
        int ticket = random.nextInt(1000);
        for (Result outcome : Result.values()) {
            ticket -= outcome.weight;
            if (ticket < 0) {
                start(outcome, random);
                return;
            }
        }
        throw new IllegalStateException("Сумма весов должна равняться 1000");
    }

    void start(Result outcome, Random random) {
        result = outcome;
        time = 0;
        switch (outcome) {
            case MISS:
                // Три разных символа в случайном порядке.
                Icon[] choices = Icon.values();
                for (int i = 0; i < 3; i++) {
                    int pick = i + random.nextInt(choices.length - i);
                    reels[i] = choices[pick];
                    choices[pick] = choices[i];
                }
                break;
            case PAIR:
                reels[0] = reels[1] = Icon.CHERRY;
                reels[2] = Icon.LEMON;
                break;
            case CHERRIES: triple(Icon.CHERRY); break;
            case LEMONS: triple(Icon.LEMON); break;
            case BELLS: triple(Icon.BELL); break;
            case STARS: triple(Icon.STAR); break;
            case GEMS: triple(Icon.GEM); break;
            case JACKPOT: triple(Icon.SEVEN); break;
            case SKULLS: triple(Icon.SKULL); break;
        }
    }

    private void triple(Icon icon) {
        reels[0] = reels[1] = reels[2] = icon;
    }

    int stopped() {
        if (time < 0.85) return 0;
        if (time < 1.35) return 1;
        if (time < 1.85) return 2;
        return 3;
    }
}
