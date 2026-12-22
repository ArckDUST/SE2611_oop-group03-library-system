package pinball;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Random;

import static pinball.Settings.*;

/** Неподвижные детали рисуем один раз, а затем копируем как фон каждого кадра. */
final class Backdrop extends Sprites {
    private final Random random = new Random(777);

    static BufferedImage create(Field field) {
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        Backdrop art = new Backdrop(g);
        art.paytable();
        g.translate(PANEL,0);
        art.space();
        art.tracks(field);
        art.casino();
        g.translate(TABLE,0);
        art.panel();
        g.dispose();
        return image;
    }

    private Backdrop(Graphics2D g) { super(g); }

    private void space() {
        rect(0,0,TABLE,HEIGHT,INK);
        box(3,3,315,346,BLUE,NAVY);
        g.setClip(5,5,312,342);
        for (int j = 0; j < 60; j++) {
            int x = random.nextInt(288)+10;
            int y = 145 + (int)(x*0.32) + random.nextInt(44);
            disk(x,y,8+random.nextInt(18),0x211956);
        }
        for (int i = 0; i < 630; i++) {
            int x = 9 + random.nextInt(282), y = 10 + random.nextInt(299);
            dot(x,y,i%5==0 ? 0x978bd9 : 0x413882);
        }
        for (int i = 0; i < 24; i++) {
            sparkle(20+random.nextInt(250),42+random.nextInt(230),1,0x766ed3);
        }
        planet(152,223,24);
        sparkle(123,209,3,TEAL);
        sparkle(181,233,2,PINK);
        sparkle(137,245,1,SUN);
        sparkle(113,226,1,WHITE);
        // Закат над горными вершинами.
        int[] sky = {0x291b64,0x39206c,0x572573,0x902669,0xc63468,RED,ORANGE};
        for (int i = 0; i < sky.length; i++) rect(5,274+i*6,291,6,sky[i]);
        for (int x = 5; x < 278; x += 16) {
            int h = 4+random.nextInt(20);
            triangle(x-5,316,x+12,316-h,x+29,316,0x53216c);
            triangle(x+12,316-h,x+11,316,x+29,316,PURPLE);
        }
        for (int x = 5; x < 292; x += 6) {
            int h = 5+random.nextInt(14);
            rect(x,320-h,6, h, NAVY);
            rect(x+1,322-h,1,2,LILAC);
        }
        rect(5,318,292,30,INK);
        for (int x = -60; x <= 364; x += 24) {
            line(152+(x-152)/2,318,x,347,1,0x462061);
        }
        for (int y : new int[]{318,321,326,334,346}) rect(5,y,292,1,0x5c246d);
        for (int y : new int[]{326,334}) {
            line(147,y,152,y+3,2,PINK);
            line(152,y+3,157,y,2,PINK);
        }
        g.setClip(null);
    }

    private void tracks(Field field) {
        // Рельсы состоят из тени, корпуса и яркой кромки.
        rect(300,68,18,277,INK);
        for (int i = 0; i < 9; i++) {
            int y = 91 + i*22;
            line(305,y+4,309,y,2,BLUE);
            line(309,y,313,y+4,2,BLUE);
        }
        int[] launch = {318,345,318,69,314,49,303,30,283,16,263,12,236,12};
        for (int pass = 0; pass < 4; pass++) {
            int thick = new int[]{9,7,5,1}[pass];
            int color = new int[]{INK,0x414097,SEA,ICE}[pass];
            for (Field.Wall w : field.walls) {
                int c = color;
                if (w.kick != 0 && pass == 2) c = RED;
                line(w.x1,w.y1,w.x2,w.y2,thick,c);
            }
            for (int i=0; i<launch.length-2; i+=2) {
                line(launch[i],launch[i+1],launch[i+2],launch[i+3],thick,color);
            }
        }
        // Односторонняя створка на пересечении канала запуска и верхней дуги.
        line(260,18,276,28,9,NAVY);
        line(260,18,276,28,1,GOLD);
        disk(260,18,2,ORANGE);
        disk(276,28,2,ORANGE);
        rect(293,261,6,85,SEA);
        rect(294,262,1,83,ICE);
        for (int m : new int[]{-1,1}) {
            int x = 152 + m * 98;
            triangle(x,222,x,257,152+m*48,277,PURPLE);
            triangle(x-m*3,234,x-m*3,256,152+m*58,269,RED);
            triangle(x-m*5,243,x-m*5,255,152+m*68,263,GOLD);
            line(x,222,152+m*48,277,2,PINK);
            for (int y : new int[]{222,257,277}) {
                int xx = y == 277 ? 152+m*48 : x;
                disk(xx,y,4,INK);
                disk(xx,y,3,RED);
                disk(xx,y,1,SUN);
            }
            // Огни вдоль бортов.
            for (int y = 91; y <= 254; y += 14) {
                int xx = 152 + m*142;
                rect(xx-2,y-2,5,5,BLUE);
                rect(xx-1,y-1,3,3,TEAL);
                dot(xx,y-1,WHITE);
            }
            for (int i=0; i<5; i++) {
                int xx = 152 + m*(125-14*i), yy = 282+5*i;
                line(xx,yy,xx+2*m,yy+4,2,GOLD);
            }
        }
        for (int i = 0; i < 3; i++) {
            int x = Field.laneCenter(i);
            centered((i+1)+"K",x,46,1,SUN);
            box(x-5,62,11,24,BLUE,INK);
        }
        for (int y : new int[]{90,105,120}) {
            line(277,y+4,281,y,2,TEAL);
            line(281,y,285,y+4,2,TEAL);
        }
        for (int x : new int[]{81,97,113}) {
            line(x+4,19,x,23,2,TEAL);
            line(x,23,x+4,27,2,TEAL);
        }
        for (int i=0;i<3;i++) {
            int x=61+i*8, y=161+i*14;
            line(x-3,y+6,x,y,2,ORANGE);
            line(x,y,x+6,y+3,2,GOLD);
        }
        for (int i=0;i<4;i++) {
            int x=147+i*25;
            disk(x,23,2,SEA);
            dot(x,23,ICE);
        }
    }

    private void casino() {
        line(23,88,41,133,25,INK);
        line(23,88,41,133,20,0x7c2458);
        line(20,88,37,133,11,RED);
        line(18,88,35,133,2,PINK);
        box(12,92,53,31,INK,BROWN);
        box(13,91,51,30,GOLD,RED);
        box(16,94,45,24,SUN,PURPLE);
        centered("CASINO",38,97,1,SUN);
        centered("7 7 7",38,108,1,WHITE);
        for (int x=17;x<63;x+=6) {
            dot(x,92,WHITE);
            dot(x,120,WHITE);
        }
        disk(41,133,14,INK);
        disk(41,133,13,ORANGE);
        disk(41,132,12,SUN);
        disk(41,133,10,BROWN);
        disk(41,135,9,INK);
        line(36,129,40,128,1,RED);
    }

    private void title(String s, int x, int y, int a, int b, int shadow) {
        for (int dy=-2;dy<=4;dy++) {
            for (int dx=-2;dx<=2;dx++) lettering(s,x+dx,y+dy,3,INK,INK,true);
        }
        for (int dx=0;dx<=1;dx++) {
            lettering(s,x+dx,y+2,3,shadow,shadow,true);
            lettering(s,x+dx,y-1,3,WHITE,WHITE,true);
            lettering(s,x+dx,y,3,a,b,true);
        }
    }

    private void paytable() {
        rect(0,0,PANEL,HEIGHT,INK);
        box(3,3,114,346,BLUE,NAVY);
        for (int i=0; i<90; i++) dot(7+random.nextInt(106),8+random.nextInt(62),LILAC);
        box(10,13,100,46,ORANGE,RED);
        box(14,17,92,38,GOLD,PURPLE);
        for (int i=0; i<12; i++) {
            dot(16+8*i,15,WHITE);
            dot(16+8*i,56,WHITE);
        }
        centered("CASINO",60,23,2,SUN);
        centered("P A Y O U T S",60,43,1,WHITE);
        box(8,69,104,188,BLUE,INK);
        Casino.Icon[] symbols = {Casino.Icon.SEVEN, Casino.Icon.GEM, Casino.Icon.STAR,
                Casino.Icon.BELL, Casino.Icon.LEMON, Casino.Icon.CHERRY, Casino.Icon.CHERRY};
        Casino.Result[] prizes = {Casino.Result.JACKPOT, Casino.Result.GEMS, Casino.Result.STARS,
                Casino.Result.BELLS, Casino.Result.LEMONS, Casino.Result.CHERRIES, Casino.Result.PAIR};
        for (int i=0; i<symbols.length; i++) {
            int y = 84 + 22*i;
            for (int j=0; j<3; j++) {
                Casino.Icon icon = i==6 && j==2 ? Casino.Icon.LEMON : symbols[i];
                icon(icon,20+14*j,y,1);
            }
            String points = Integer.toString(prizes[i].prize);
            text(points,105-6*points.length(),y-3,1,i==0 ? GOLD : WHITE);
            rect(14,y+11,92,1,BLUE);
        }
        for (int i=0; i<3; i++) icon(Casino.Icon.SKULL,20+14*i,239,1);
        text("DANGER",69,236,1,PINK);
        centered("NO MULTIPLIER",60,265,1,LILAC);
        box(8,285,104,55,SEA,INK);
        centered("STAR BONUS",60,294,1,ICE);
        icon(Casino.Icon.STAR,28,319,2);
        text(Integer.toString(STAR_POINTS),49,312,2,GOLD);
    }

    private void panel() {
        rect(0,0,120,HEIGHT,INK);
        box(1,3,116,346,BLUE,NAVY);
        for (int i=0; i<80; i++) dot(5+random.nextInt(108),6+random.nextInt(83),LILAC);
        planet(62,37,27);
        title("LUCKY",11,26,SUN,GOLD,ORANGE);
        title("ORBIT",13,52,ICE,TEAL,SEA);
        sparkle(15,18,3,WHITE);
        sparkle(102,16,2,TEAL);
        sparkle(9,66,2,GOLD);
        sparkle(106,75,3,WHITE);

        box(6,86,106,91,BLUE,INK);
        centered("S C O R E",59,93,1,GOLD);
        rect(12,124,94,1,BLUE);
        centered("BALLS",33,132,1,ICE);
        centered("MULTI",84,132,1,ICE);
        rect(58,130,1,29,BLUE);
        centered("EXTRA AT 50K",59,165,1,LILAC);
        box(6,192,106,29,SEA,INK);
        centered("CONTROLS",59,235,1,GOLD);
        guide(250,"< >","FLIP");
        guide(266,"SPACE","LAUNCH");
        guide(282,"ESC","PAUSE");
        guide(298,"M","SOUND");
        guide(314,"R","RETRY");
    }

    private void guide(int y, String key, String label) {
        box(11,y,38,13,BLUE,0x242563);
        centered(key,30,y+3,1,ICE);
        text(label,58,y+3,1,WHITE);
    }
}
