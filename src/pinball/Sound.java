package pinball;

import javax.sound.sampled.*;
import java.util.EnumMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Звуковые эффекты из прямоугольных и треугольных волн. Файлы не нужны. */
final class Sound {
    enum FX { LAUNCH, FLIP, TICK, LIGHT, BUMP, ORBIT, BONUS, DRAIN }
    static final int RATE = 22050;
    private final EnumMap<FX, Clip> clips = new EnumMap<>(FX.class);
    private ExecutorService audio;
    volatile boolean muted;
    volatile boolean available = true;

    void init() {
        // Открытие аудиоустройства иногда занимает время. Игра не должна его ждать.
        audio = Executors.newSingleThreadExecutor(task -> {
            Thread thread = new Thread(task, "Chiptune");
            thread.setDaemon(true);
            return thread;
        });
        audio.execute(() -> {
            try {
                AudioFormat format = new AudioFormat(RATE, 8, 1, true, false);
                for (FX fx : FX.values()) {
                    byte[] samples = synthesize(fx);
                    Clip clip = AudioSystem.getClip();
                    clip.open(format, samples, 0, samples.length);
                    clips.put(fx, clip);
                }
            } catch (Exception e) {
                available = false;
                System.err.println("Нет доступа к звуку: " + e.getMessage());
            }
        });
    }

    void play(FX fx) {
        if (muted || !available || audio == null) return;
        audio.execute(() -> {
            Clip clip = clips.get(fx);
            if (clip != null && !muted) {
                clip.stop();
                clip.setFramePosition(0);
                clip.start();
            }
        });
    }

    static byte[] synthesize(FX fx) {
        switch (fx) {
            case LAUNCH: return tune(34, 120, 180, 260, 390, 570, 830);
            case FLIP:   return tune(17, 185, 96, 56);
            case TICK:   return tune(12, 480, 220);
            case LIGHT:  return tune(58, 880, 1319);
            case BUMP:   return tune(28, 330, 220, 147);
            case ORBIT:  return tune(50, 392, 494, 587, 784, 988);
            case BONUS:  return tune(85, 523, 659, 784, 1047, 784, 1047, 1568);
            default:     return tune(105, 330, 277, 220, 165, 110, 82);
        }
    }

    private static byte[] tune(int millis, int... notes) {
        int length = RATE * millis / 1000;
        byte[] samples = new byte[length * notes.length];
        for (int n = 0; n < notes.length; n++) {
            for (int i = 0; i < length; i++) {
                double phase = (double) i * notes[n] / RATE;
                phase -= Math.floor(phase); // положение внутри одного периода от 0 до 1
                double pulse = phase < 0.35 ? 1 : -1;
                double triangle = 4 * Math.abs(phase - 0.5) - 1;
                double fade = Math.min(1, i / 35.0) * (1.0 - (double) i / length);
                samples[n * length + i] = (byte) ((pulse * 12 + triangle * 23) * fade);
            }
        }
        return samples;
    }
}
