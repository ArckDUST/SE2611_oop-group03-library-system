package pinball;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import static pinball.Settings.*;

@SuppressWarnings("serial") // Панель используется только на экране, сохранять её в файл не нужно.
final class GamePanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final Sound sound = new Sound();
    final Game game = new Game(sound);
    private final Renderer renderer = new Renderer(game);
    private long lastTime;
    private double accumulator;
    private final boolean[] pressed = new boolean[256];

    GamePanel(double scale) {
        // JPanel наследует флаги ImageObserver.WIDTH и HEIGHT со значениями 1 и 2.
        // Размеры нашего кадра всегда берём явно из Settings.
        setPreferredSize(new Dimension((int)(Settings.WIDTH*scale), (int)(Settings.HEIGHT*scale)));
        setBackground(new Color(Pixels.INK));
        setFocusable(true);
        addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) { key(e.getKeyCode(), true); }
            @Override public void keyReleased(KeyEvent e) { key(e.getKeyCode(), false); }
        });
        addFocusListener(new FocusAdapter() {
            @Override public void focusLost(FocusEvent e) {
                java.util.Arrays.fill(pressed,false);
                if (!game.paused && game.state != Game.State.READY) game.pause();
                game.releaseControls();
            }
        });
    }

    void start() {
        sound.init();
        requestFocusInWindow();
        lastTime = System.nanoTime();
        new Timer(16, e -> tick()).start();
    }

    private void tick() {
        long now = System.nanoTime();
        // Ограничиваем догоняющие шаги после перемещения окна или остановки отладчиком.
        accumulator += Math.min((now-lastTime)/1_000_000_000.0, 0.08);
        lastTime = now;
        while (accumulator >= STEP) {
            game.update(STEP);
            accumulator -= STEP;
        }
        repaint();
    }

    void key(int code, boolean down) {
        if (code<0 || code>=pressed.length || pressed[code]==down) return;
        pressed[code]=down;
        if (code==KeyEvent.VK_M && down) sound.muted=!sound.muted;
        if (code==KeyEvent.VK_ESCAPE && down) game.pause();
        if (game.paused) return;
        if (code==KeyEvent.VK_R && down && game.state==Game.State.OVER) game.restart();
        if (code==KeyEvent.VK_SPACE && game.state==Game.State.READY) {
            if (down) game.charging=true;
            else game.launch();
        }
        if (code==KeyEvent.VK_LEFT || code==KeyEvent.VK_RIGHT) {
            if (code==KeyEvent.VK_LEFT) game.leftHeld=down;
            else game.rightHeld=down;
            if (down) sound.play(Sound.FX.FLIP);
        }
    }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D)graphics;
        // В узком окне скрываем только справку слева. Стол и счёт всегда видны.
        int skip = getWidth() * 2 < getHeight() * 3 ? PANEL : 0;
        int contentWidth = Settings.WIDTH - skip;
        double scale = Math.min((double)getWidth()/contentWidth, (double)getHeight()/Settings.HEIGHT);
        int w=(int)Math.round(scale*contentWidth), h=(int)Math.round(scale*Settings.HEIGHT);
        int x=(getWidth()-w)/2, y=(getHeight()-h)/2;
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                           RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.drawImage(renderer.frame(),x,y,x+w,y+h,skip,0,Settings.WIDTH,Settings.HEIGHT,null);
    }
}
