package de.quartzgator;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

/** Baut aus config/quartzgator/schild.png ein Resource Pack. Der Holzrahmen bleibt stehen. */
public class ShieldPack {
    private static final int SCALE = 8;

    public static String build() {
        Path source = Config.folder().resolve("schild.png");
        if (!Files.exists(source)) return "Zieh zuerst ein PNG auf dieses Menü.";
        try {
            BufferedImage picture = ImageIO.read(source.toFile());
            if (picture == null) return "Bild nicht lesbar.";
            Path pack = Minecraft.getInstance().getResourcePackDirectory().resolve("QuartzGator-Schild");
            Path out = pack.resolve("assets/minecraft/textures/entity/shield");
            Files.createDirectories(out);
            Files.writeString(pack.resolve("pack.mcmeta"),
                    "{\"pack\":{\"description\":\"QuartzGator Schild\",\"min_format\":88,\"max_format\":999}}");
            int written = 0;
            for (String name : new String[]{"shield_base_nopattern.png", "shield_base.png"}) {
                Optional<Resource> vanilla = Minecraft.getInstance().getResourceManager()
                        .getResource(Identifier.withDefaultNamespace("textures/entity/shield/" + name));
                if (vanilla.isEmpty()) continue;
                BufferedImage base;
                try (InputStream in = vanilla.get().open()) {
                    base = ImageIO.read(in);
                }
                ImageIO.write(compose(base, picture), "png", out.resolve(name).toFile());
                written++;
            }
            return written == 0 ? "Schild-Textur nicht gefunden."
                    : "Fertig! Pack \"QuartzGator-Schild\" aktivieren (oder F3+T).";
        } catch (IOException e) {
            return "Fehler: " + e.getMessage();
        }
    }

    private static BufferedImage compose(BufferedImage base, BufferedImage picture) {
        int size = 64 * SCALE;
        BufferedImage result = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = result.createGraphics();
        g.drawImage(base, 0, 0, size, size, null);
        // Vorderseite der Platte: (1,1) bis (13,23), 1 Pixel Rahmen bleibt
        int x = 2 * SCALE, y = 2 * SCALE, w = 10 * SCALE, h = 20 * SCALE;
        g.drawImage(picture, x, y, w, h, null);
        g.dispose();
        // Transparenz als Lochraster
        int[] order = {0, 8, 2, 10, 12, 4, 14, 6, 3, 11, 1, 9, 15, 7, 13, 5};
        for (int px = x; px < x + w; px++) {
            for (int py = y; py < y + h; py++) {
                if (order[(px % 4) + (py % 4) * 4] >= Config.data.shieldAlpha * 16) result.setRGB(px, py, 0);
            }
        }
        return result;
    }
}
