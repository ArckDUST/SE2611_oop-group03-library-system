package pinball;

import java.awt.*;
import java.util.HashMap;
import java.util.Map;

/** Небольшой набор инструментов для рисования в исходном разрешении игры. */
class Pixels {
    static final int INK=0x080924, NAVY=0x121545, BLUE=0x253779, LILAC=0x817df0,
        WHITE=0xfff9e8, ICE=0xbafaff, TEAL=0x20eedb, SEA=0x087694,
        RED=0xf63a62, PINK=0xff8c95, PURPLE=0x6b225f, GOLD=0xffbe32, SUN=0xffef82,
        ORANGE=0xf66b22, BROWN=0x8f3741;

    final Graphics2D g;
    Pixels(Graphics2D g) {
        this.g = g;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
    }

    void rect(int x, int y, int w, int h, int color) {
        g.setColor(new Color(color));
        g.fillRect(x, y, w, h);
    }

    void dot(int x, int y, int color) { rect(x, y, 1, 1, color); }

    void disk(int x, int y, int radius, int color) {
        g.setColor(new Color(color));
        g.fillOval(x-radius, y-radius, 2*radius+1, 2*radius+1);
    }

    void line(int x, int y, int x2, int y2, int thickness, int color) {
        g.setColor(new Color(color));
        g.setStroke(new BasicStroke(thickness, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(x, y, x2, y2);
    }

    void triangle(int x, int y, int x2, int y2, int x3, int y3, int color) {
        g.setColor(new Color(color));
        g.fillPolygon(new int[]{x,x2,x3}, new int[]{y,y2,y3}, 3);
    }

    void box(int x, int y, int w, int h, int edge, int fill) {
        rect(x+2,y,w-4,h,edge);
        rect(x,y+2,w,h-4,edge);
        rect(x+1,y+2,w-2,h-4,fill);
        rect(x+2,y+1,w-4,h-2,fill);
    }

    void sparkle(int x, int y, int size, int c) {
        rect(x-size, y, 2*size+1, 1, c);
        rect(x, y-size, 1, 2*size+1, c);
        dot(x,y,WHITE);
    }

    // Каждая цифра в паре шестнадцатеричных знаков задаёт часть строки глифа.
    // Например, 0E = 01110, то есть три закрашенных пикселя посередине.
    private static final Map<Character, int[]> FONT = new HashMap<>();
    static {
        String alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789+-.:/!?<>";
        String[] shapes = {
            "0E11111F111111","1E11111E11111E","0F10101010100F","1E11111111111E",
            "1F10101E10101F","1F10101E101010","0F10101711110F","1111111F111111",
            "0E04040404040E","0702020212120C","11121418141211","1010101010101F",
            "111B1515111111","11191513111111","0E11111111110E","1E11111E101010",
            "0E11111115120D","1E11111E141211","0F10100E01011E","1F040404040404",
            "1111111111110E","11111111110A04","1111111515150A","11110A040A1111",
            "11110A04040404","1F01020408101F",
            "0E11131519110E","040C040404040E","1E01010E10101F","1E01010E01011E",
            "02060A121F0202","1F10101E01011E","0E10101E11110E","1F010204080808",
            "0E11110E11110E","0E11110F01010E",
            "0004041F040400","0000001F000000","00000000000606","00060000000600",
            "01010204081010","04040404040004","0E110102040004","02040810080402","08040201020408"
        };
        for (int i = 0; i < shapes.length; i++) {
            int[] rows = new int[7];
            for (int j = 0; j < 7; j++) {
                rows[j] = Integer.parseInt(shapes[i].substring(j*2, j*2+2), 16);
            }
            FONT.put(alphabet.charAt(i), rows);
        }
    }

    void text(String s, int x, int y, int size, int color) {
        lettering(s, x, y, size, color, color, false);
    }

    void centered(String s, int x, int y, int size, int color) {
        text(s, x - (s.length()*6-1)*size/2, y, size, color);
    }

    void lettering(String s, int x, int y, int size, int top, int bottom, boolean italic) {
        g.setColor(new Color(top));
        for (char c : s.toCharArray()) {
            int[] rows = FONT.get(c);
            if (rows != null) {
                for (int row = 0; row < 7; row++) {
                    if (top != bottom && (row == 0 || row == 4)) {
                        g.setColor(new Color(row < 4 ? top : bottom));
                    }
                    int shift = italic ? 6-row : 0;
                    for (int bit = 0; bit < 5; bit++) {
                        if ((rows[row] & (16 >> bit)) != 0) {
                            g.fillRect(x+bit*size+shift, y+row*size, size, size);
                        }
                    }
                }
            }
            x += size * 6;
        }
    }

    void sprite(String[] rows, int x, int y, int scale, int... palette) {
        for (int j = 0; j < rows.length; j++) {
            for (int i = 0; i < rows[j].length(); i++) {
                char id = rows[j].charAt(i);
                if (id != '.') rect(x+i*scale, y+j*scale, scale, scale, palette[id-'0']);
            }
        }
    }
}
