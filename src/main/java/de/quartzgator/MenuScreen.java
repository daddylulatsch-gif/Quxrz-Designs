package de.quartzgator;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

public class MenuScreen extends Screen {
    private static final int W = 320, H = 230;
    private int left, top;
    private int quartzClicks, ticks, swimStart = -1;
    private String typed = "";
    private String message = "";

    public MenuScreen() {
        super(Component.literal("QuartzGator"));
    }

    private static final String[] TABS = {"Items", "Welt", "Effekte", "Schild/Sky", "Farbe"};
    private static final String[] WEATHER = {"Server", "Klar", "Regen", "Schnee"};
    private int tab;

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
        Config c = Config.data;
        int x = left + 10, y = top + 54, x2 = left + 165;

        for (int i = 0; i < TABS.length; i++) {
            int index = i;
            addRenderableWidget(FlatWidget.button(left + 6 + i * 62, top + 30, 60,
                    (i == tab ? "> " : "") + TABS[i], () -> {
                        tab = index;
                        rebuildWidgets();
                    }));
        }

        switch (tab) {
            case 0 -> {
                slider(x, y, 0.1f, 2f, c.handScale, v -> "Hand (alle): " + pct(v), v -> c.handScale = v);
                slider(x, y + 22, 0.1f, 4f, c.dropScale, v -> "Drops (alle): " + pct(v), v -> c.dropScale = v);
                slider(x, y + 44, 0.1f, 2f, c.totemScale, v -> "Totem-Pop: " + pct(v), v -> c.totemScale = v);
                cycle(x, y + 66, "Drops flach: " + (c.flatDrops ? "An" : "Aus"), () -> c.flatDrops = !c.flatDrops);
                ItemStack held = minecraft.player == null ? ItemStack.EMPTY : minecraft.player.getMainHandItem();
                if (!held.isEmpty()) {
                    String id = Config.id(held);
                    perItem(x2, y, c.handPerItem, id, c.handScale, 2f, "Dieses (Hand): ");
                    perItem(x2, y + 22, c.dropPerItem, id, c.dropScale, 4f, "Dieses (Drop): ");
                    cycle(x2, y + 44, "Item zurücksetzen", () -> {
                        c.handPerItem.remove(id);
                        c.dropPerItem.remove(id);
                    });
                }
            }
            case 1 -> {
                cycle(x, y, c.time < 0 ? "Zeit: Server" : "Zeit: fest", () -> c.time = c.time < 0 ? 6000 : -1);
                if (c.time >= 0) slider(x, y + 22, 0, 23999, c.time, v -> "Uhrzeit: " + Math.round(v), v -> c.time = Math.round(v));
                cycle(x, y + 44, "Wetter: " + WEATHER[c.weather], () -> c.weather = (c.weather + 1) % 4);
                cycle(x2, y, "Fußstreifen: " + (c.stripes ? "An" : "Aus"), () -> c.stripes = !c.stripes);
                slider(x2, y + 22, 0.02f, 0.4f, c.stripeWidth, v -> "Stärke: " + pct(v), v -> c.stripeWidth = v);
                slider(x2, y + 44, 0, 255, c.stripeRed, v -> "Rot: " + Math.round(v), v -> c.stripeRed = Math.round(v));
                slider(x2, y + 66, 0, 255, c.stripeGreen, v -> "Grün: " + Math.round(v), v -> c.stripeGreen = Math.round(v));
                slider(x2, y + 88, 0, 255, c.stripeBlue, v -> "Blau: " + Math.round(v), v -> c.stripeBlue = Math.round(v));
            }
            case 2 -> {
                int n = Effects.NAMES.length;
                cycle(x, y, "Totem: " + Effects.NAMES[c.totemEffect], () -> c.totemEffect = (c.totemEffect + 1) % n);
                cycle(x, y + 22, "Kill: " + Effects.NAMES[c.killEffect], () -> c.killEffect = (c.killEffect + 1) % n);
                cycle(x, y + 44, "Mace-Kill: " + Effects.NAMES[c.maceEffect], () -> c.maceEffect = (c.maceEffect + 1) % n);
            }
            case 3 -> {
                slider(x, y, 0.25f, 1f, c.shieldAlpha, v -> "Schild deckend: " + pct(v), v -> c.shieldAlpha = v);
                addRenderableWidget(FlatWidget.button(x, y + 22, 145, "Schild bauen", () -> message = ShieldPack.build()));
                cycle(x2, y, "Sky: " + (c.sky.isEmpty() ? "Vanilla" : c.sky), () -> {
                    List<String> all = WorldVisuals.skies();
                    c.sky = all.get((all.indexOf(c.sky) + 1) % all.size());
                });
            }
            default -> {
                slider(x, y, 0, 255, c.red, v -> "UI Rot: " + Math.round(v), v -> c.red = Math.round(v));
                slider(x, y + 22, 0, 255, c.green, v -> "UI Grün: " + Math.round(v), v -> c.green = Math.round(v));
                slider(x, y + 44, 0, 255, c.blue, v -> "UI Blau: " + Math.round(v), v -> c.blue = Math.round(v));
                cycle(x, y + 66, "Standard-Grau", () -> c.red = c.green = c.blue = 128);
            }
        }
    }

    private void slider(int x, int y, float min, float max, float value,
                        Function<Float, String> label, Consumer<Float> onSlide) {
        addRenderableWidget(FlatWidget.slider(x, y, 145, min, max, value, label, onSlide));
    }

    private void cycle(int x, int y, String text, Runnable change) {
        addRenderableWidget(FlatWidget.button(x, y, 145, text, () -> {
            change.run();
            rebuildWidgets();
        }));
    }

    // PNG auf das Menü ziehen = hochladen (nur im Tab Schild/Sky)
    @Override
    public void onFilesDrop(List<Path> files) {
        if (tab != 3 || files.isEmpty()) return;
        Path file = files.getFirst();
        String name = file.getFileName().toString();
        if (!name.toLowerCase().endsWith(".png")) {
            message = "Bitte eine PNG-Datei.";
            return;
        }
        // Dateiname mit "sky" am Anfang = Himmel, sonst Schildbild
        boolean sky = name.toLowerCase().startsWith("sky");
        Path target = sky ? Config.skyFolder().resolve(name) : Config.folder().resolve("schild.png");
        try {
            Files.copy(file, target, StandardCopyOption.REPLACE_EXISTING);
            message = sky ? "Sky hinzugefügt." : "Schildbild gespeichert. Jetzt \"Schild bauen\".";
        } catch (IOException e) {
            message = "Fehler: " + e.getMessage();
        }
    }

    private void perItem(int x, int y, Map<String, Float> map, String id, float fallback, float max, String name) {
        addRenderableWidget(FlatWidget.slider(x, y, 145, 0.1f, max, map.getOrDefault(id, fallback),
                v -> name + pct(v), v -> map.put(id, v)));
    }

    private static String pct(float v) {
        return Math.round(v * 100) + "%";
    }

    @Override
    public void tick() {
        ticks++;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        g.fill(left - 2, top - 2, left + W + 2, top + H + 2, Config.data.color(1.0f));
        g.fill(left, top, left + W, top + H, Config.data.color(0.3f));
        PixelArt.draw(g, PixelArt.QUARTZ, left + 8, top + 8, 1);
        g.text(font, "QuartzGator", left + 30, top + 12, 0xFFFFFFFF, true);
        String hint = switch (tab) {
            case 0 -> "Item sperren: Inventar, Maus auf Slot, Taste K";
            case 3 -> "PNG hierher ziehen. Himmel: Name beginnt mit \"sky\"";
            default -> "";
        };
        g.text(font, hint, left + 10, top + H - 52, 0xFFDDDDDD, false);
        g.text(font, message, left + 10, top + H - 18, 0xFFFFE080, true);

        // Easter Egg: Alligator schwimmt durchs Menü
        int gx = left + W - 76;
        if (swimStart >= 0) {
            int moved = (ticks - swimStart) * 6;
            gx = left + W - 64 - moved;
            if (moved > W - 64) swimStart = -1;
        }
        PixelArt.draw(g, PixelArt.GATOR, gx, top + H - 26 + (ticks / 10 % 2), 2);
        super.extractRenderState(g, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        if (mx >= left + 8 && mx < left + 24 && my >= top + 8 && my < top + 24) {
            quartzClicks++;
            if (quartzClicks >= 7) message = "Quarz-Ader gefunden! +0 XP (rein kosmetisch)";
            return true;
        }
        if (mx >= left + W - 76 && my >= top + H - 26 && my < top + H) {
            message = "Blubb. Ich bin halb Alligator, halb Fisch.";
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if (key >= GLFW.GLFW_KEY_A && key <= GLFW.GLFW_KEY_Z) {
            typed += (char) key;
            if (typed.endsWith("GATOR")) {
                swimStart = ticks;
                message = "See you later, alligator!";
                typed = "";
            }
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        Config.save();
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
