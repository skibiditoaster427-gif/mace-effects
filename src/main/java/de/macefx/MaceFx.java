package de.macefx;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class MaceFx implements ModInitializer {
    private static final Map<UUID, SettingsPayload> SETTINGS = new HashMap<>();

    private static final List<Wave> WAVES = new ArrayList<>();

    /** Eine laufende Schockwelle, die pro Tick ein Stueck groesser wird. */
    private static final class Wave {
        final ServerWorld world;
        final double x, y, z, maxRadius;
        double radius = 0.5;

        Wave(ServerWorld world, double x, double y, double z, double maxRadius) {
            this.world = world;
            this.x = x;
            this.y = y;
            this.z = z;
            this.maxRadius = maxRadius;
        }

        /** @return true, wenn die Welle fertig ist */
        boolean tick() {
            int points = (int) (radius * 10) + 8;
            for (int i = 0; i < points; i++) {
                double a = Math.PI * 2 * i / points;
                double dx = Math.cos(a), dz = Math.sin(a);
                // count = 0: dx/dz gelten als Flugrichtung, also nach aussen
                world.spawnParticles(ParticleTypes.CLOUD, x + dx * radius, y + 0.2, z + dz * radius,
                        0, dx, 0.02, dz, 0.15);
            }
            radius += 0.7;
            return radius > maxRadius;
        }
    }

    @Override
    public void onInitialize() {
        ServerTickEvents.END_SERVER_TICK.register(server -> WAVES.removeIf(Wave::tick));
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> WAVES.clear());
        PayloadTypeRegistry.playC2S().register(SettingsPayload.ID, SettingsPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(SettingsPayload.ID,
                (payload, context) -> SETTINGS.put(context.player().getUuid(), payload));
        ServerPlayConnectionEvents.DISCONNECT.register(
                (handler, server) -> SETTINGS.remove(handler.player.getUuid()));

        // AFTER_DAMAGE feuert nicht beim toedlichen Treffer, daher zusaetzlich AFTER_DEATH.
        ServerLivingEntityEvents.AFTER_DAMAGE.register(
                (entity, source, base, taken, blocked) -> {
                    if (!blocked) onHit(entity, source);
                });
        ServerLivingEntityEvents.AFTER_DEATH.register(MaceFx::onHit);
    }

    private static void onHit(LivingEntity target, DamageSource source) {
        if (!(source.getSource() instanceof ServerPlayerEntity player)) return;
        if (!player.getMainHandStack().isOf(Items.MACE)) return;
        if (!(target.getEntityWorld() instanceof ServerWorld world)) return;

        SettingsPayload s = SETTINGS.get(player.getUuid());
        if (s == null) return;
        Effect effect = Effect.byIndex(s.effect());
        if (effect == Effect.OFF) return;

        double fall = player.fallDistance;
        boolean smash = fall > 1.5;
        if (s.smashOnly() && !smash) return;

        int level = Math.max(1, Math.min(3, s.intensity()));
        double radius = 1.0 + level * 0.5 + Math.min(fall, 20) * 0.1;
        double x = target.getX(), y = target.getY(), z = target.getZ();

        if (effect == Effect.SHOCKWAVE) {
            WAVES.add(new Wave(world, x, y, z, radius * 2.5));
        }

        // Ring am Boden (die Schockwelle bringt ihren eigenen mit)
        int points = effect == Effect.SHOCKWAVE ? 0 : 16 * level;
        for (int i = 0; i < points; i++) {
            double a = Math.PI * 2 * i / points;
            world.spawnParticles(effect.ring, x + Math.cos(a) * radius, y + 0.2, z + Math.sin(a) * radius,
                    2, 0.05, 0.1, 0.05, 0.02);
        }
        // Explosion am Ziel
        world.spawnParticles(effect.burst, x, y + 1, z, effect == Effect.SHOCKWAVE ? level : 12 * level, 0.4, 0.5, 0.4, 0.08);

        if (effect == Effect.LIGHTNING && smash) {
            LightningEntity bolt = EntityType.LIGHTNING_BOLT.create(world, SpawnReason.TRIGGERED);
            if (bolt != null) {
                bolt.refreshPositionAfterTeleport(x, y, z);
                bolt.setCosmetic(true); // kein Schaden, kein Feuer
                world.spawnEntity(bolt);
            }
        }
        if (s.sound()) {
            world.playSound(null, x, y, z, effect.sound, SoundCategory.PLAYERS, 0.4f + 0.2f * level, 1.0f);
        }
    }
}
