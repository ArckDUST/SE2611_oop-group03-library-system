package pinball;

import java.util.Random;
import static java.awt.event.KeyEvent.*;
import static pinball.Settings.*;

/** Запускается обычной кнопкой Run. Библиотеки для тестов не нужны. */
public final class GameTest {
    private static void check(boolean ok, String rule) {
        if (!ok) throw new AssertionError(rule);
    }

    private static void steps(Game game, int count) {
        for (int i=0; i<count; i++) game.update(STEP);
    }

    private static void lanes() {
        for (int lane=0; lane<3; lane++) {
            Game g = new Game(new Sound());
            g.charging = true;
            g.power = 1 - lane * 0.5;
            g.launch();
            for (int t=0; t<480 && g.score==0; t++) g.update(STEP);
            check(g.lights[lane] && g.score==(lane+1)*1000, "Сила запуска выбирает проход");
        }
        Game g = new Game(new Sound());
        g.light(0);
        g.light(0);
        g.light(1);
        g.light(2);
        check(g.score==6000 && g.multiplier==2, "Три разных огня дают X2");
        check(!g.lights[0] && !g.lights[1] && !g.lights[2], "Сброс огней");
        g.light(0);
        check(g.score==8000, "Новая серия с множителем");
    }

    private static Game spin(Casino.Result result) {
        Game g = new Game(new Sound());
        g.state = Game.State.PLAY;
        g.ball.place(43,141,-30,-140);
        g.update(STEP);
        check(g.state==Game.State.CASINO, "Вход в трубу");
        g.multiplier=4;
        g.casino.start(result,new Random(7));
        for (int i=0; i<800 && g.state==Game.State.CASINO; i++) g.update(STEP);
        return g;
    }

    private static void casino() {
        int total=0;
        for (Casino.Result outcome : Casino.Result.values()) {
            total += outcome.weight;
            Game g = spin(outcome);
            check(g.score==outcome.prize, "Приз без множителя: "+outcome);
            check(g.balls==3+outcome.prize/50000, "Дополнительные шары: "+outcome);
            if (outcome==Casino.Result.SKULLS) {
                steps(g,100);
                check(g.state==Game.State.LOST, "Без защиты выстрел уходит в слив");
                Game saved=spin(outcome);
                steps(saved,45);
                saved.leftHeld=true;
                steps(saved,28);
                check(saved.state==Game.State.PLAY && saved.ball.vy<0, "Выстрел можно отбить");
            } else {
                check(g.state==Game.State.RAIL, "Возврат по трубе");
                for (int i=0; i<420 && g.state==Game.State.RAIL; i++) g.update(STEP);
                check(g.ball.x>100 && g.ball.y<60, "Выход над проходами");
            }
        }
        check(total==1000,"Сумма вероятностей");
    }

    private static void orbitAndStar() {
        Game g = new Game(new Sound());
        g.state=Game.State.PLAY;
        g.ball.place(281,139,0,-350);
        g.update(STEP);
        check(g.state==Game.State.RAIL && g.rail.orbit,"Вход справа");
        for(int i=0;i<450 && g.state==Game.State.RAIL;i++) g.update(STEP);
        check(g.state==Game.State.PLAY && g.ball.x<30 && g.ball.vy>0,"Выход слева");
        g.starWait=0;
        g.update(STEP);
        check(g.starTime>0,"Появление звезды");
        g.ball.place(g.starX,g.starY,0,0);
        g.update(STEP);
        check(g.score==5000 && g.starTime<=0,"Бонус звезды");
        g.award(44999,true);
        check(g.balls==3,"До порога нет бонуса");
        g.award(1,true);
        check(g.balls==4,"Ровно на пороге даётся шар");
    }

    private static void controls() {
        GamePanel panel = new GamePanel(1);
        Game g = panel.game;
        panel.key(VK_SPACE,true);
        steps(g,60);
        panel.key(VK_SPACE,false);
        check(g.state==Game.State.RAIL,"Запуск пробелом");
        panel.key(VK_ESCAPE,true);
        double before=g.time;
        steps(g,240);
        check(g.time==before,"Пауза");
        panel.key(VK_ESCAPE,false);
        panel.key(VK_ESCAPE,true);
        panel.key(VK_M,true);
        check(!g.paused && g.sound.muted,"Возобновление и отключение звука");
        for (int i=0;i<3;i++) {
            g.state=Game.State.PLAY;
            g.multiplier=5;
            g.ball.place(Field.CENTER,338,0,120);
            steps(g,330);
            if (i<2) check(g.state==Game.State.READY && g.multiplier==1,"Новый шар");
        }
        check(g.state==Game.State.OVER && g.balls==0,"Конец партии");
        panel.key(VK_R,true);
        check(g.balls==3 && g.score==0 && g.state==Game.State.READY,"Новая партия");
    }

    private static void windowSize() {
        GamePanel panel = new GamePanel(2);
        check(panel.getPreferredSize().width == 2*WIDTH &&
                panel.getPreferredSize().height == 2*HEIGHT, "Стартовый размер окна");
        // Проверяем весь путь через Swing, включая масштабирование готового кадра.
        java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(
                1536,960,java.awt.image.BufferedImage.TYPE_INT_RGB);
        panel.setSize(1536,960);
        java.awt.Graphics2D graphics = image.createGraphics();
        panel.paint(graphics);
        graphics.dispose();
        int first=1536, last=0;
        for (int x=0; x<1536; x++) {
            if ((image.getRGB(x,480) & 0xffffff) != Pixels.INK) {
                first=Math.min(first,x);
                last=x;
            }
        }
        check(last-first>1450, "Игра должна занимать почти всю ширину экрана 16:10");
    }

    public static void main(String[] args) throws Exception {
        lanes();
        casino();
        orbitAndStar();
        javax.swing.SwingUtilities.invokeAndWait(() -> {
            controls();
            windowSize();
        });
        for (Sound.FX fx : Sound.FX.values()) {
            int peak=0;
            for (byte b : Sound.synthesize(fx)) peak=Math.max(peak, Math.abs(b));
            check(peak>0 && peak<127,"Амплитуда звука "+fx);
        }
        System.out.println("Lucky Orbit: OK");
    }
}
