package pinball;

import java.awt.*;
import java.awt.image.BufferedImage;
import static pinball.Settings.*;

final class Renderer extends Sprites {
    private final BufferedImage background;
    private final Game game;
    private final BufferedImage screen;

    Renderer(Game game) {
        this(game, new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB));
    }

    private Renderer(Game game, BufferedImage screen) {
        super(screen.createGraphics());
        this.game = game;
        this.screen = screen;
        background = Backdrop.create(game.field);
        // Координаты физики начинаются у левого края стола.
        g.translate(PANEL, 0);
    }

    BufferedImage frame() {
        g.drawImage(background,-PANEL,0,null);
        for (Field.Bumper bumper : game.field.bumpers) bumper(bumper);
        for (int i=0; i<3; i++) {
            int x = Field.laneCenter(i);
            boolean on = game.lights[i] || game.lightShow > 0;
            disk(x,74,4,on ? ORANGE : SEA);
            disk(x,74,3,on ? GOLD : BLUE);
            dot(x-1,73,on ? WHITE : LILAC);
            if (on) sparkle(x,74,2,SUN);
        }

        for (int i=0; i<8; i++) {
            int x=17+6*i, y=92;
            int color = ((int)(game.time*5)+i)%3 == 0 ? WHITE : ORANGE;
            dot(x,y,color);
            dot(x,120,color);
        }
        spring();
        flipper(game.left);
        flipper(game.right);
        if (game.starTime > 0 && (game.starTime > 2 || (int)(game.time*8)%2 == 0)) {
            disk(game.starX,game.starY,8,ORANGE);
            icon(Casino.Icon.STAR,game.starX,game.starY,1);
            sparkle(game.starX+6,game.starY-6,2,WHITE);
        }
        if (game.state == Game.State.READY || game.state == Game.State.PLAY ||
            game.state == Game.State.RAIL) {
            int x=(int)Math.round(game.ball.x), y=(int)Math.round(game.ball.y);
            if (game.state==Game.State.PLAY && Math.hypot(game.ball.vx,game.ball.vy)>300) {
                // Короткий след помогает заметить быстрый шар.
                int dx=(int)Math.round(game.ball.vx*0.01);
                int dy=(int)Math.round(game.ball.vy*0.01);
                disk(x-2*dx,y-2*dy,1,SEA);
                disk(x-dx,y-dy,2,TEAL);
            }
            disk(x+1,y+2,4,INK);
            marble(x,y);
        }
        // Панель счёта использует свои локальные координаты.
        g.translate(TABLE,0);
        panel();
        g.translate(-TABLE,0);
        if (game.state == Game.State.CASINO) slots();
        if (game.paused) banner("PAUSED","ESC TO RESUME");
        else if (game.state == Game.State.LOST) banner("BALL LOST",game.balls+" LEFT");
        else if (game.state == Game.State.OVER) banner("GAME OVER","R TO RETRY");
        return screen;
    }

    private void bumper(Field.Bumper b) {
        int x=b.x, y=b.y, r=b.radius;
        boolean flash=b.flash>0;
        disk(x,y+2,r+2,INK);
        disk(x,y,r+1,flash ? WHITE : PURPLE);
        disk(x,y-1,r,flash ? SUN : ORANGE);
        disk(x,y-2,r-2,flash ? WHITE : SUN);
        disk(x,y-1,r-3,flash ? GOLD : BROWN);
        disk(x,y-2,r-4,flash ? SUN : RED);
        if (r>10) {
            icon(Casino.Icon.STAR,x,y-2,1);
            rect(x-4,y-r+1,7,1,WHITE);
        } else sparkle(x,y-2,2,WHITE);
    }

    private void flipper(Flipper f) {
        int x=f.x, y=Flipper.Y, tx=(int)Math.round(f.tipX()), ty=(int)Math.round(f.tipY());
        line(x,y+1,tx,ty+1,12,INK);
        line(x,y,tx,ty,10,0x503f9e);
        line(x,y-1,tx,ty-1,8,ICE);
        line(x,y,tx,ty,5,SEA);
        line(x,y-1,tx,ty-1,3,TEAL);
        disk(x,y,6,INK);
        disk(x,y,5,GOLD);
        disk(x,y,3,BROWN);
        disk(x,y-1,2,SUN);
    }

    private void spring() {
        int top = LAUNCH_Y+5+(int)(game.power*17);
        for (int i=0;i<6;i++) {
            int y=top+(340-top)*i/6;
            line(LAUNCH_X-4,y+2,LAUNCH_X+4,y,2,LILAC);
        }
        rect(LAUNCH_X-7,top,15,4,RED);
        rect(LAUNCH_X-7,top,15,1,SUN);
        rect(LAUNCH_X-7,340,15,4,RED);
        if (game.state == Game.State.READY) {
            for (int i=0;i<10;i++) {
                rect(LAUNCH_X-4,288-i*6,9,4,game.power*10>i ? (i<7 ? TEAL : GOLD) : BLUE);
            }
        }
    }

    private void panel() {
        String score = Long.toString(game.score);
        while (score.length()<8) score = "0"+score;
        centered(score,59,105,score.length()>8 ? 1 : 2,WHITE);
        marble(20,151);
        text(""+game.balls,28,144,game.balls<100 ? 2 : 1,game.saveFlash>0 ? GOLD : WHITE);
        centered("X"+game.multiplier,84,144,game.multiplier<100 ? 2 : 1,TEAL);
        int progress=(int)(100*(game.score%EXTRA_BALL)/EXTRA_BALL);
        rect(9,181,100,4,BLUE);
        rect(9,181,progress,4,GOLD);

        String label, hint;
        if (game.paused) {
            label="PAUSED"; hint="ESC TO RESUME";
        } else if (game.state == Game.State.READY) {
            label=game.charging ? "RELEASE SPACE" : "HOLD SPACE";
            hint=game.charging ? "POWER "+(int)(100*game.power) : "TO LAUNCH";
        } else if (game.state == Game.State.OVER) {
            label="GAME OVER"; hint="PRESS R";
        } else if (game.saveFlash>0) {
            label="EXTRA BALL!"; hint="KEEP GOING";
        } else if (game.state == Game.State.CASINO) {
            label="LUCKY SPIN"; hint="NO MULTIPLIER";
        } else if (game.messageTime>0) {
            label=game.message; hint="NICE SHOT!";
        } else if (game.starTime>0) {
            label="GET THE STAR"; hint="5000 X"+game.multiplier;
        } else {
            label="LIGHT 3 LANES"; hint="FOR MULTI";
        }
        centered(label,59,198,1,GOLD);
        centered(hint,59,209,1,ICE);
        String audio=!game.sound.available ? "NO AUDIO" : game.sound.muted ? "MUTED" : "SOUND ON";
        centered(audio,59,335,1,game.sound.muted ? PINK : TEAL);
    }

    private void dim() {
        g.setColor(new Color(3,4,31,175));
        g.fillRect(0,0,TABLE,HEIGHT);
    }

    private void banner(String title, String hint) {
        dim();
        g.translate(TABLE/2-118,0);
        box(37,144,162,61,GOLD,PURPLE);
        box(40,147,156,55,RED,INK);
        centered(title,118,157,2,WHITE);
        centered(hint,118,183,1,GOLD);
        g.translate(118-TABLE/2,0);
    }

    private void slots() {
        dim();
        g.translate(TABLE/2-118,0);
        Casino c = game.casino;
        boolean done = c.stopped()==3;
        boolean skulls = done && c.result==Casino.Result.SKULLS;
        int edge = skulls ? RED : GOLD;
        box(21,106,194,136,edge,BROWN);
        box(24,109,188,130,ORANGE,RED);
        box(29,114,178,120,GOLD,PURPLE);
        for (int i=0; i<23; i++) {
            int color=((int)(c.time*8)+i)%3==0 ? WHITE : GOLD;
            disk(30+i*8,110,1,color);
            disk(30+i*8,237,1,color);
        }
        centered("LUCKY SPIN",118,122,2,SUN);
        for (int i=0;i<3;i++) {
            int x=64+54*i;
            box(x-25,143,50,51,INK,0xb2a7d6);
            rect(x-23,149,46,39,WHITE);
            if (i<c.stopped()) {
                icon(c.reels[i],x,168,3);
            } else {
                g.setClip(x-23,145,46,47);
                int offset=(int)(c.time*420)+i*81;
                Casino.Icon[] icons=Casino.Icon.values();
                for (int j=-1;j<=1;j++) {
                    int index=(offset/42-j+icons.length)%icons.length;
                    icon(icons[index],x,168+offset%42+42*j,3);
                }
                g.setClip(null);
            }
        }
        String result="GOOD LUCK";
        if (skulls) result="GO TO HELL!";
        else if (done) result=c.result.prize>0 ? "+"+c.result.prize : "NO WIN";
        centered(result,118,201,2,skulls ? PINK : WHITE);
        centered(skulls ? "LEFT FLIPPER NOW!" : "ORBIT CASINO",118,221,1,SUN);
        g.translate(118-TABLE/2,0);
    }
}
