package de.macefx;

import net.minecraft.particle.ParticleTypes;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

/** Alle Effekte. Neuer Effekt = eine Zeile hier plus Name in den Sprachdateien. */
public enum Effect {
    OFF(null, null, null),
    FIRE(ParticleTypes.FLAME, ParticleTypes.LAVA, SoundEvents.ENTITY_BLAZE_SHOOT),
    LIGHTNING(ParticleTypes.ELECTRIC_SPARK, ParticleTypes.END_ROD, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER),
    FROST(ParticleTypes.SNOWFLAKE, ParticleTypes.POOF, SoundEvents.BLOCK_GLASS_BREAK),
    VOID(ParticleTypes.SCULK_SOUL, ParticleTypes.SOUL_FIRE_FLAME, SoundEvents.ENTITY_WARDEN_SONIC_BOOM),
    CHERRY(ParticleTypes.CHERRY_LEAVES, ParticleTypes.HEART, SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME),
    SHOCKWAVE(ParticleTypes.CLOUD, ParticleTypes.EXPLOSION, SoundEvents.ENTITY_ENDER_DRAGON_FLAP);

    public final SimpleParticleType ring;
    public final SimpleParticleType burst;
    public final SoundEvent sound;

    Effect(SimpleParticleType ring, SimpleParticleType burst, SoundEvent sound) {
        this.ring = ring;
        this.burst = burst;
        this.sound = sound;
    }

    public static Effect byIndex(int i) {
        return i >= 0 && i < values().length ? values()[i] : OFF;
    }

    public String translationKey() {
        return "macefx.effect." + name().toLowerCase(java.util.Locale.ROOT);
    }
}
