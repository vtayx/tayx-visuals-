package de.tayx.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvents;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public final class Effects {
    private static final Random RANDOM = new Random();
    // angegriffene Gegner und wie viele Ticks sie noch beobachtet werden
    private static final Map<LivingEntity, Integer> TARGETS = new HashMap<>();
    private static int age;

    public static void onHit(LivingEntity target) {
        if (target.isDead()) return;
        TARGETS.put(target, 100);
        playHitSound(MinecraftClient.getInstance());
        ParticleEffect particle = switch (Config.hitParticle) {
            case 1 -> ParticleTypes.CRIT;
            case 2 -> ParticleTypes.ENCHANTED_HIT;
            case 3 -> ParticleTypes.HEART;
            case 4 -> ParticleTypes.FLAME;
            default -> null;
        };
        if (particle != null) burst(target, particle, 10, 0.2);
    }

    public static void playHitSound(MinecraftClient client) {
        PositionedSoundInstance sound = switch (Config.sound) {
            case 1 -> PositionedSoundInstance.ui(SoundEvents.ENTITY_ARROW_HIT_PLAYER, 1.0f);
            case 2 -> PositionedSoundInstance.ui(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1.2f);
            case 3 -> PositionedSoundInstance.ui(SoundEvents.BLOCK_NOTE_BLOCK_PLING.value(), 1.6f);
            case 4 -> PositionedSoundInstance.ui(SoundEvents.BLOCK_NOTE_BLOCK_BELL.value(), 1.4f);
            default -> null;
        };
        if (sound != null) client.getSoundManager().play(sound);
    }

    public static void tick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null || client.world == null) {
            TARGETS.clear();
            return;
        }
        age++;
        var iterator = TARGETS.entrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            LivingEntity target = entry.getKey();
            if (target.getEntityWorld() != client.world) {
                iterator.remove();
            } else if (target.isDead()) {
                onKill(client, target);
                iterator.remove();
            } else if (target.isRemoved() || entry.getValue() <= 0) {
                iterator.remove();
            } else {
                entry.setValue(entry.getValue() - 1);
            }
        }
        cosmetics(client, player);
    }

    private static void onKill(MinecraftClient client, LivingEntity target) {
        switch (Config.kill) {
            case 1 -> {
                client.getSoundManager().play(PositionedSoundInstance.ui(SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, 1.0f));
                burst(target, ParticleTypes.END_ROD, 40, 0.25);
            }
            case 2 -> burst(target, ParticleTypes.TOTEM_OF_UNDYING, 80, 0.5);
            case 3 -> burst(target, ParticleTypes.SOUL, 40, 0.1);
            case 4 -> burst(target, ParticleTypes.FIREWORK, 60, 0.3);
            default -> { }
        }
    }

    private static void burst(LivingEntity target, ParticleEffect particle, int count, double speed) {
        if (Config.eco == 1) count = Math.max(1, count / 3);
        for (int i = 0; i < count; i++) {
            target.getEntityWorld().addParticleClient(particle,
                    target.getX(), target.getBodyY(0.5), target.getZ(),
                    (RANDOM.nextDouble() - 0.5) * speed * 2,
                    (RANDOM.nextDouble() - 0.5) * speed * 2,
                    (RANDOM.nextDouble() - 0.5) * speed * 2);
        }
    }

    private static void cosmetics(MinecraftClient client, ClientPlayerEntity player) {
        // in der Ego-Perspektive würden die Partikel die Sicht stören
        if (client.options.getPerspective().isFirstPerson() || player.isInvisible()) return;
        double top = player.getY() + player.getHeight();

        int slow = Config.eco == 1 ? 3 : 1;
        if (Config.hat == 1 && age % (2 * slow) == 0) {
            ring(client, player, ParticleTypes.END_ROD, 0.35, top + 0.3, 6);
        } else if (Config.hat == 2 && age % (3 * slow) == 0) {
            ring(client, player, ParticleTypes.FLAME, 0.55, top + 0.05, 14);
            ring(client, player, ParticleTypes.FLAME, 0.3, top + 0.2, 8);
            ring(client, player, ParticleTypes.FLAME, 0.05, top + 0.35, 1);
        }

        ParticleEffect trail = switch (Config.trail) {
            case 1 -> ParticleTypes.END_ROD;
            case 2 -> ParticleTypes.HEART;
            case 3 -> ParticleTypes.SOUL_FIRE_FLAME;
            default -> null;
        };
        if (trail != null && age % (4 * slow) == 0) {
            client.world.addParticleClient(trail, player.getX(), player.getY() + 0.2, player.getZ(), 0, 0, 0);
        }
    }

    private static void ring(MinecraftClient client, ClientPlayerEntity player, ParticleEffect particle,
                             double radius, double y, int points) {
        for (int i = 0; i < points; i++) {
            double angle = Math.PI * 2 * i / points + age * 0.1;
            client.world.addParticleClient(particle,
                    player.getX() + Math.cos(angle) * radius, y, player.getZ() + Math.sin(angle) * radius,
                    0, 0, 0);
        }
    }
}
