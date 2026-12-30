package id.wni100;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Server -> client: keadaan tantangan. */
public record Status(int mode, int hari, int utang, int menang, boolean gagal) implements CustomPacketPayload {
    public static final Type<Status> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Wni100.ID, "status"));

    public static final StreamCodec<RegistryFriendlyByteBuf, Status> CODEC = StreamCodec.of(
            (buf, s) -> {
                buf.writeVarInt(s.mode());
                buf.writeVarInt(s.hari());
                buf.writeVarInt(s.utang());
                buf.writeVarInt(s.menang());
                buf.writeBoolean(s.gagal());
            },
            buf -> new Status(buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readBoolean()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
