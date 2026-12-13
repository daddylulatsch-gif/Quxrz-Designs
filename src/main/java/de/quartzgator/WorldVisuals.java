package de.quartzgator;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;
import java.util.stream.Stream;

/** Himmel, Fake-Wetter und Fußstreifen: nur eigene Geometrie, die Welt wird nicht verändert. */
public class WorldVisuals {
    private static final int COLS = 128, ROWS = 64;
    private static final String[] BUILT_IN = {"Sonnenuntergang", "Nacht", "Aurora", "Quarz"};
    private static final Deque<Vec3[]> TRAIL = new ArrayDeque<>();
    private static String loadedSky = "";
    private static int[] skyColors;

    static void register() {
        LevelRenderEvents.COLLECT_SUBMITS.register(WorldVisuals::render);
        ClientTickEvents.END_CLIENT_TICK.register(WorldVisuals::tick);
    }

    public static List<String> skies() {
        List<String> names = new ArrayList<>();
        names.add("");
        names.addAll(List.of(BUILT_IN));
        try (Stream<java.nio.file.Path> files = Files.list(Config.skyFolder())) {
            files.map(p -> p.getFileName().toString()).filter(n -> n.toLowerCase().endsWith(".png"))
                    .sorted().forEach(names::add);
        } catch (IOException e) {
            System.err.println("[QuartzGator] Sky-Ordner: " + e.getMessage());
        }
        return names;
    }

    private static int rgb(double r, double g, double b) {
        return 0xFF000000 | (int) Math.clamp(r, 0, 255) << 16 | (int) Math.clamp(g, 0, 255) << 8
                | (int) Math.clamp(b, 0, 255);
    }

    private static int[] buildSky(String name) {
        int[] out = new int[COLS * ROWS];
        BufferedImage image = null;
        if (name.toLowerCase().endsWith(".png")) {
            try {
                image = ImageIO.read(Config.skyFolder().resolve(name).toFile());
            } catch (IOException e) {
                System.err.println("[QuartzGator] Sky nicht lesbar: " + e.getMessage());
            }
            if (image == null) return null;
        }
        Random random = new Random(7);
        for (int row = 0; row < ROWS; row++) {
            double t = row / (double) (ROWS - 1); // 0 = oben, 1 = unten
            for (int col = 0; col < COLS; col++) {
                double a = col * Math.PI * 2 / COLS;
                int c;
                if (image != null) {
                    c = 0xFF000000 | image.getRGB(col * image.getWidth() / COLS, row * image.getHeight() / ROWS);
                } else {
                    boolean star = random.nextInt(90) == 0 && t < 0.5;
                    c = switch (name) {
                        case "Sonnenuntergang" -> rgb(40 + 300 * t, 30 + 160 * t, 110 - 40 * t);
                        case "Nacht" -> star ? 0xFFFFFFFF : rgb(8 + 20 * t, 10 + 25 * t, 30 + 50 * t);
                        case "Aurora" -> {
                            double wave = Math.max(0, 1 - Math.abs(t - 0.28 - 0.07 * Math.sin(a * 3)) * 7);
                            yield star ? 0xFFFFFFFF : rgb(5 + 40 * wave, 10 + 190 * wave, 35 + 80 * wave);
                        }
                        default -> {
                            double vein = Math.sin(a * 5 + t * 14) + Math.sin(a * 9 - t * 23);
                            yield vein > 1.4 ? rgb(230, 221, 211) : rgb(111 - 40 * t, 47 - 20 * t, 47 - 20 * t);
                        }
                    };
                }
                out[row * COLS + col] = c;
            }
        }
        return out;
    }

    private static void tick(Minecraft mc) {
        if (mc.player == null || !Config.data.stripes) {
            TRAIL.clear();
            return;
        }
        double yaw = Math.toRadians(mc.player.getYRot());
        double sx = Math.cos(yaw) * 0.15, sz = Math.sin(yaw) * 0.15;
        Vec3 pos = new Vec3(mc.player.getX(), mc.player.getY() + 0.03, mc.player.getZ());
        Vec3[] feet = {pos.add(sx, 0, sz), pos.add(-sx, 0, -sz)};
        Vec3[] last = TRAIL.peekLast();
        if (last != null && last[0].distanceToSqr(feet[0]) > 64) TRAIL.clear(); // Teleport
        TRAIL.addLast(feet);
        while (TRAIL.size() > 16) TRAIL.removeFirst();
    }

    private static void render(LevelRenderContext context) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Vec3 camera = context.levelState().cameraRenderState.pos;
        sky(context, mc);
        weather(context, mc, camera);
        stripes(context, camera);
    }

    /** Viereck von beiden Seiten sichtbar. */
    private static void quad(com.mojang.blaze3d.vertex.PoseStack.Pose pose, com.mojang.blaze3d.vertex.VertexConsumer buffer,
                             Vec3 a, Vec3 b, Vec3 c, Vec3 d, int color) {
        for (Vec3 v : new Vec3[]{a, b, c, d, d, c, b, a}) {
            buffer.addVertex(pose, (float) v.x, (float) v.y, (float) v.z).setColor(color);
        }
    }

    private static Vec3 sphere(double radius, int col, int row) {
        double a = col * Math.PI * 2 / COLS, p = row * Math.PI / ROWS;
        return new Vec3(Math.sin(p) * Math.cos(a) * radius, Math.cos(p) * radius, Math.sin(p) * Math.sin(a) * radius);
    }

    private static void sky(LevelRenderContext context, Minecraft mc) {
        String name = Config.data.sky;
        if (name.isEmpty() || mc.level.dimension() != Level.OVERWORLD) return;
        if (!name.equals(loadedSky)) {
            loadedSky = name;
            skyColors = buildSky(name);
        }
        if (skyColors == null) return;
        int[] colors = skyColors;
        // Weiter weg als das Gelände, damit Blöcke davor bleiben
        double radius = mc.options.renderDistance().get() * 16 * 1.8;
        context.submitNodeCollector().submitCustomGeometry(context.poseStack(), RenderTypes.debugFilledBox(), (pose, buffer) -> {
            for (int row = 0; row < ROWS; row++) {
                for (int col = 0; col < COLS; col++) {
                    quad(pose, buffer, sphere(radius, col, row), sphere(radius, col + 1, row),
                            sphere(radius, col + 1, row + 1), sphere(radius, col, row + 1), colors[row * COLS + col]);
                }
            }
        });
    }

    private static void weather(LevelRenderContext context, Minecraft mc, Vec3 camera) {
        int mode = Config.data.weather;
        if (mode < 2) return;
        boolean snow = mode == 3;
        double time = (System.currentTimeMillis() % 1_000_000) / 1000.0;
        context.submitNodeCollector().submitCustomGeometry(context.poseStack(), RenderTypes.debugFilledBox(), (pose, buffer) -> {
            Random random = new Random(11);
            int baseX = (int) Math.floor(camera.x), baseZ = (int) Math.floor(camera.z);
            for (int i = 0; i < 500; i++) {
                int x = baseX + random.nextInt(21) - 10, z = baseZ + random.nextInt(21) - 10;
                double fall = (random.nextDouble() * 16 + time * (snow ? 1.5 : 14)) % 16;
                double y = camera.y + 8 - fall;
                // Nichts unter Dächern zeichnen
                if (y < mc.level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, x, z)) continue;
                double w = snow ? 0.06 : 0.015, h = snow ? 0.06 : 0.6;
                Vec3 p = new Vec3(x + random.nextDouble() - camera.x, y - camera.y, z + random.nextDouble() - camera.z);
                quad(pose, buffer, p, p.add(w, 0, w), p.add(w, h, w), p.add(0, h, 0), snow ? 0xDDFFFFFF : 0x886688FF);
            }
        });
    }

    private static void stripes(LevelRenderContext context, Vec3 camera) {
        if (TRAIL.size() < 2) return;
        Config c = Config.data;
        List<Vec3[]> points = new ArrayList<>(TRAIL);
        context.submitNodeCollector().submitCustomGeometry(context.poseStack(), RenderTypes.debugFilledBox(), (pose, buffer) -> {
            for (int i = 1; i < points.size(); i++) {
                int alpha = 255 * i / points.size();
                int color = alpha << 24 | c.stripeRed << 16 | c.stripeGreen << 8 | c.stripeBlue;
                for (int foot = 0; foot < 2; foot++) {
                    Vec3 a = points.get(i - 1)[foot].subtract(camera), b = points.get(i)[foot].subtract(camera);
                    Vec3 dir = b.subtract(a);
                    if (dir.horizontalDistanceSqr() < 1.0E-6) continue;
                    Vec3 side = new Vec3(-dir.z, 0, dir.x).normalize().scale(c.stripeWidth / 2);
                    quad(pose, buffer, a.add(side), a.subtract(side), b.subtract(side), b.add(side), color);
                }
            }
        });
    }
}
