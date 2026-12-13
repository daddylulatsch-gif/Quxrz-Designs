package de.quartzgator;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("quartzgator.json");
    public static Config data = new Config();

    public float handScale = 1f;
    public float dropScale = 1f;
    public float totemScale = 1f;
    public Map<String, Float> handPerItem = new HashMap<>();
    public Map<String, Float> dropPerItem = new HashMap<>();
    public Set<Integer> lockedSlots = new HashSet<>();
    public boolean flatDrops = false;
    public int time = -1;          // -1 = Serverzeit
    public int weather = 0;        // 0 Server, 1 klar, 2 Regen, 3 Schnee
    public boolean stripes = false;
    public int stripeRed = 255, stripeGreen = 255, stripeBlue = 255;
    public float stripeWidth = 0.08f;
    public int totemEffect = 0, killEffect = 0, maceEffect = 0;
    public float shieldAlpha = 1f;
    public String sky = "";        // leer = Vanilla
    public int red = 128, green = 128, blue = 128; // Standard: Grau

    public static Path folder() {
        return FabricLoader.getInstance().getConfigDir().resolve("quartzgator");
    }

    public static Path skyFolder() {
        return folder().resolve("skys");
    }

    public static String id(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }

    public float hand(ItemStack stack) {
        return handPerItem.getOrDefault(id(stack), handScale);
    }

    public float drop(ItemStack stack) {
        return dropPerItem.getOrDefault(id(stack), dropScale);
    }

    /** UI-Farbe, aufgehellt (factor > 1) oder abgedunkelt (factor < 1). */
    public int color(float factor) {
        int r = Math.min(255, (int) (red * factor));
        int g = Math.min(255, (int) (green * factor));
        int b = Math.min(255, (int) (blue * factor));
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    public static void load() {
        try {
            Files.createDirectories(skyFolder());
            if (Files.exists(FILE)) {
                Config loaded = GSON.fromJson(Files.readString(FILE), Config.class);
                if (loaded != null) data = loaded;
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("[QuartzGator] Config nicht lesbar: " + e.getMessage());
        }
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(data));
        } catch (IOException e) {
            System.err.println("[QuartzGator] Config nicht gespeichert: " + e.getMessage());
        }
    }
}
