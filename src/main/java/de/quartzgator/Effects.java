package de.quartzgator;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Rein clientseitige Partikel-Animationen. */
public class Effects {
    public static final String[] NAMES = {"Aus", "Spirale", "Schockwelle", "Fontäne", "Herzen", "Quarz-Regen"};

    private static final class Anim {
        final int type;
        final double x, y, z;
        int age;

        Anim(int type, double x, double y, double z) {
            this.type = type;
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }

    private record Target(LivingEntity entity, boolean mace, long time) {}

    private static final List<Anim> ACTIVE = new ArrayList<>();
    private static final Map<Integer, Target> ATTACKED = new HashMap<>();
    private static long now;

    public static void play(int type, LivingEntity e) {
        if (type > 0) ACTIVE.add(new Anim(type, e.getX(), e.getY(), e.getZ()));
    }

    static void register() {
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (level.isClientSide() && entity instanceof LivingEntity living) {
                ATTACKED.put(entity.getId(), new Target(living, player.getMainHandItem().is(Items.MACE), now));
            }
            return InteractionResult.PASS;
        });
        ClientTickEvents.END_CLIENT_TICK.register(Effects::tick);
    }

    private static void tick(Minecraft mc) {
        now++;
        if (mc.level == null) {
            ACTIVE.clear();
            ATTACKED.clear();
            return;
        }
        // Kill = ein Ziel, das du in den letzten 3 Sekunden geschlagen hast, stirbt
        ATTACKED.values().removeIf(t -> {
            if (now - t.time > 60) return true;
            if (!t.entity.isDeadOrDying()) return false;
            play(t.mace ? Config.data.maceEffect : Config.data.killEffect, t.entity);
            return true;
        });
        ACTIVE.removeIf(a -> {
            spawn(mc, a);
            return ++a.age > 20;
        });
    }

    private static void particle(Minecraft mc, SimpleParticleType type, double x, double y, double z,
                                 double vx, double vy, double vz) {
        mc.level.addParticle(type, x, y, z, vx, vy, vz);
    }

    private static void spawn(Minecraft mc, Anim a) {
        double angle = a.age * 0.6;
        switch (a.type) {
            case 1 -> {
                for (int i = 0; i < 2; i++) {
                    double w = angle + i * Math.PI;
                    particle(mc, ParticleTypes.END_ROD, a.x + Math.cos(w) * 0.8, a.y + a.age * 0.12,
                            a.z + Math.sin(w) * 0.8, 0, 0, 0);
                }
            }
            case 2 -> {
                if (a.age > 0) return;
                for (int i = 0; i < 48; i++) {
                    double w = i * Math.PI / 24;
                    particle(mc, ParticleTypes.SOUL_FIRE_FLAME, a.x, a.y + 0.2, a.z,
                            Math.cos(w) * 0.25, 0, Math.sin(w) * 0.25);
                }
            }
            case 3 -> {
                for (int i = 0; i < 4; i++) {
                    particle(mc, ParticleTypes.FIREWORK, a.x, a.y + 0.5, a.z,
                            Math.cos(angle + i) * 0.08, 0.35, Math.sin(angle + i) * 0.08);
                }
            }
            case 4 -> {
                if (a.age % 3 == 0) {
                    particle(mc, ParticleTypes.HEART, a.x + Math.cos(angle), a.y + 1 + a.age * 0.05,
                            a.z + Math.sin(angle), 0, 0, 0);
                }
            }
            case 5 -> {
                for (int i = 0; i < 6; i++) {
                    particle(mc, ParticleTypes.END_ROD, a.x + Math.random() * 3 - 1.5, a.y + 3,
                            a.z + Math.random() * 3 - 1.5, 0, -0.2, 0);
                }
            }
            default -> {}
        }
    }
}
