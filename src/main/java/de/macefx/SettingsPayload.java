package de.macefx;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Einstellungen, die der Client an den Server schickt. */
public record SettingsPayload(int effect, int intensity, boolean sound, boolean smashOnly) implements CustomPayload {
    public static final CustomPayload.Id<SettingsPayload> ID =
            new CustomPayload.Id<>(Identifier.of("macefx", "settings"));

    public static final PacketCodec<RegistryByteBuf, SettingsPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.VAR_INT, SettingsPayload::effect,
            PacketCodecs.VAR_INT, SettingsPayload::intensity,
            PacketCodecs.BOOLEAN, SettingsPayload::sound,
            PacketCodecs.BOOLEAN, SettingsPayload::smashOnly,
            SettingsPayload::new);

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}
