package de.quartzgator;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public class PixelArt {
    // Quarzerz: n/d = Netherrack, q/w = Quarz
    static final String[] QUARTZ = {
        "nndnnnndnnnndnnn", "nqqnndnnnnwqnndn", "dqwqnnnndnqqqnnn", "nnqqndnnnnnqnndn",
        "nnnnnnnqqnnnnnnn", "ndnndnqwqqndnnnd", "nnnnnnnqqnnnnqnn", "dnnwnnnnnndnqwqn",
        "nnqqqndnnnnnnqqn", "ndnqwnnnndnnnnnn", "nnnnnndnnqqndnnn", "dnndnnnnqwqnnnwn",
        "nnnnnqqnnqnnnqqq", "nqnnqwqndnnndnqn", "qwqnnqnnnnnnnnnn", "nqndnnnnndnndnnd"};
    // Alligator (schaut nach links) mit Fischschwanz; g/G = gruen, f = Flosse
    static final String[] GATOR = {
        "......ee........................",
        ".....gwkg.......G..G..G.......ff",
        "....ggggggG..G.GGGGGGGGG.....fff",
        "gggggggggggggggggggggggggg..fff.",
        "gkggggggggggggggggggggggggggff..",
        "gtgtgtgtgggggllllllllggggggfff..",
        "ggggggggggggllllllllggg.....fff.",
        ".......gg.........gg.........fff",
        "......ggg........ggg..........ff"};

    public static void draw(GuiGraphicsExtractor g, String[] art, int x, int y, int px) {
        for (int row = 0; row < art.length; row++) {
            for (int col = 0; col < art[row].length(); col++) {
                int color = switch (art[row].charAt(col)) {
                    case 'n' -> 0xFF6F2F2F;
                    case 'd' -> 0xFF4E1F22;
                    case 'q' -> 0xFFE6DDD3;
                    case 'w' -> 0xFFFFFFFF;
                    case 'g', 'e' -> 0xFF4F8A3A;
                    case 'G' -> 0xFF2F5E28;
                    case 'l' -> 0xFFC9CF8A;
                    case 'k' -> 0xFF101010;
                    case 't' -> 0xFFF4F4E8;
                    case 'f' -> 0xFF3FA7C4;
                    default -> 0;
                };
                if (color != 0) g.fill(x + col * px, y + row * px, x + (col + 1) * px, y + (row + 1) * px, color);
            }
        }
    }
}
