package pinball;

import java.awt.Graphics2D;

class Sprites extends Pixels {
    Sprites(Graphics2D g) { super(g); }

    // Каждая строка — ряд пикселей. Точка оставляет фон прозрачным.
    private static final String[] STAR = {
        ".....0.....","....030....","....030....","00003330000",
        "03233333230",".023333320.","..0333330..","..0322230..",
        ".032202230.",".0200.0020.",".00.....00."
    };
    private static final String[] SKULL = {
        "...00000...","..0333330..",".033333330.","03333333330",
        "03000300030","03000300030","02333233320",".022000220.",
        "..0333330..","..0303030..","..0000000.."
    };
    private static final String[] GEM = {
        "...........","..0000000..",".032333230.","03222322230",
        "00000000000",".012232210.","..0123210..","...01210...",
        "....010....",".....0.....","..........."
    };
    private static final String[] CHERRY = {
        "......0000.",".....02220.","....010000.","...01..01..",
        "...01..010.",".0000..01..","0311100000.","02111031110",
        "01111021110",".000.011110","......0000."
    };
    private static final String[] LEMON = {
        "...........",".......000.","....000220.","...0333220.","..032222210",
        ".0322222210",".022222210.","012222210..","01111110...","0000000....","..........."
    };
    private static final String[] BELL = {
        "....000....","...02320...","..0332220..",".032222210.",".032222210.",
        ".032222210.",".022222210.","02111111120","00000000000","....010....","....000...."
    };

    void icon(Casino.Icon symbol, int x, int y, int s) {
        int a = x - 11*s/2, b = y - 11*s/2;
        switch (symbol) {
            case GEM: sprite(GEM,a,b,s, INK,BLUE,TEAL,WHITE); break;
            case LEMON: sprite(LEMON,a,b,s, INK,ORANGE,GOLD,WHITE); break;
            case BELL: sprite(BELL,a,b,s, INK,ORANGE,GOLD,WHITE); break;
            case CHERRY: sprite(CHERRY,a,b,s, INK,RED,0x74db59,WHITE); break;
            case SKULL: sprite(SKULL,a,b,s, INK,NAVY,0x9998c5,WHITE); break;
            case STAR: sprite(STAR,a,b,s, INK,ORANGE,GOLD,SUN); break;
            case SEVEN:
                centered("7",x+1,y-7*s/2+2,s,BROWN);
                centered("7",x,y-7*s/2,s,RED);
                break;
        }
    }

    void marble(int x, int y) {
        sprite(new String[]{"...000...","..03320..",".0344320.","034443210",
            "033332110","022221110",".0111120.","..02220..","...000..."},
            x-4, y-4, 1, INK,0x505abc,0x89bdfa,ICE,WHITE);
    }

    void planet(int x, int y, int r) {
        // Полосатая планета и наклонные кольца, дальняя половина скрыта за диском.
        ring(x, y, r, -1);
        disk(x,y,r+1,INK);
        disk(x,y,r,PURPLE);
        disk(x-2,y-2,r-2,RED);
        disk(x-4,y-4,r-5,ORANGE);
        for (int j = -r+1; j < r; j++) {
            int span = (int) Math.sqrt(r*r - j*j);
            if (j < -r/2) rect(x-span+1,y+j,2*span-2,1,j < -r*0.76 ? SUN : GOLD);
            if (j == -r/3 || j == -r/3+3) rect(x-span+2,y+j,span+2,1,GOLD);
            if (j == r/2) rect(x-span+3,y+j,span,1,0xdd3455);
        }
        ring(x,y,r,1);
        sparkle(x-r/2,y-r/2,2,WHITE);
    }

    private void ring(int x, int y, int r, int side) {
        for (int i = -2*r; i <= 2*r; i++) {
            double height = Math.sqrt(4*r*r - i*i) * 0.18;
            int j = (int) Math.round(-0.36*i + height*side);
            rect(x+i,y+j-2,1,5,PURPLE);
            rect(x+i,y+j-1,1,3,side > 0 ? GOLD : ORANGE);
            dot(x+i,y+j-1,SUN);
        }
    }
}
